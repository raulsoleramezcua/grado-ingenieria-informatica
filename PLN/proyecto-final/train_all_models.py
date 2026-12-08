import os
import sys
import logging
import pandas as pd
import torch
import gc
from sklearn.model_selection import train_test_split
from sklearn.metrics import f1_score
from transformers import AutoTokenizer, AutoModelForSequenceClassification
from transformers import TrainingArguments, Trainer, EarlyStoppingCallback
from datasets import Dataset

# Configuración de Logging
logging.basicConfig(level=logging.INFO, format='%(message)s')

# Configuración Global
MAX_LENGTH = 128
label2id = {'P': 0, 'N': 1, 'NEU': 2, 'NONE': 3}
id2label = {0: 'P', 1: 'N', 2: 'NEU', 3: 'NONE'}

MODELS_TO_TRAIN = {
    "BETO": "dccuchile/bert-base-spanish-wwm-cased",
    "RoBERTa_BNE": "IsGarrido/roberta-base-bne",
    "RoBERTuito": "pysentimiento/robertuito-base-cased",
    "XLM_Twitter": "sdadas/xlm-roberta-large-twitter"
}

def preparar_datos():
    if not os.path.exists('data/train.csv'):
        logging.error("No se encontró data/train.csv")
        return None, None
    df_train = pd.read_csv('data/train.csv')
    df_train['label'] = df_train['TARGET'].map(label2id)
    train_split, val_split = train_test_split(
        df_train, test_size=0.2, random_state=42, stratify=df_train['label']
    )
    return train_split, val_split

def train_model(model_name, model_path, output_dir, train_df, val_df):
    logging.info(f"\n>>> Entrenando modelo: {model_name} ({model_path})")
    tokenizer = AutoTokenizer.from_pretrained(model_path)
    
    ds_train = Dataset.from_pandas(train_df)
    ds_val = Dataset.from_pandas(val_df)
    
    def tokenize_fn(batch):
        return tokenizer(batch['TEXT'], padding='max_length', truncation=True, max_length=MAX_LENGTH)
    
    tokenized_train = ds_train.map(tokenize_fn, batched=True)
    tokenized_val = ds_val.map(tokenize_fn, batched=True)
    
    model = AutoModelForSequenceClassification.from_pretrained(
        model_path, num_labels=4, id2label=id2label, label2id=label2id,
        ignore_mismatched_sizes=True
    )
    
    # Ajuste de batch size para modelos Large
    batch_size = 4 if "large" in model_path.lower() else 16
    
    args = TrainingArguments(
        output_dir=f"./tmp_{model_name}",
        eval_strategy="epoch",
        save_strategy="epoch",
        learning_rate=2e-5,
        per_device_train_batch_size=batch_size,
        per_device_eval_batch_size=batch_size * 2,
        gradient_accumulation_steps=4 if "large" in model_path.lower() else 1,
        num_train_epochs=100,
        weight_decay=0.01,
        load_best_model_at_end=True,
        metric_for_best_model="macro_f1",
        fp16=torch.cuda.is_available(),
        logging_steps=100,
        report_to="none"
    )
    
    def compute_metrics(eval_pred):
        logits, labels = eval_pred
        preds = logits.argmax(-1)
        return {"macro_f1": f1_score(labels, preds, average='macro')}
    
    trainer = Trainer(
        model=model,
        args=args,
        train_dataset=tokenized_train,
        eval_dataset=tokenized_val,
        compute_metrics=compute_metrics,
        callbacks=[EarlyStoppingCallback(early_stopping_patience=5)]
    )
    
    trainer.train()
    
    # Guardar el modelo y el tokenizador final en la carpeta definitiva
    logging.info(f"Guardando modelo en: {output_dir}")
    trainer.save_model(output_dir)
    tokenizer.save_pretrained(output_dir)

    # Limpieza exhaustiva de VRAM para el cambio de modelo
    logging.info(f"Liberando memoria VRAM tras entrenar {model_name}...")
    del trainer
    del model
    del tokenizer
    del tokenized_train
    del tokenized_val
    gc.collect()
    if torch.cuda.is_available():
        torch.cuda.empty_cache()
        torch.cuda.synchronize()

if __name__ == "__main__":
    train_df, val_df = preparar_datos()
    if train_df is not None:
        for name, path in MODELS_TO_TRAIN.items():
            save_path = f"./modelo_{name.lower()}_finetuned"
            if not os.path.exists(save_path):
                train_model(name, path, save_path, train_df, val_df)
            else:
                logging.info(f"El modelo {name} ya existe en {save_path}, saltando...")
