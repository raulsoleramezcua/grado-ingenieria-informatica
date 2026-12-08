import gc
import os
import torch
import numpy as np
import pandas as pd
from sklearn.model_selection import StratifiedKFold
from transformers import AutoTokenizer, AutoModelForSequenceClassification
from transformers import TrainingArguments, Trainer, EarlyStoppingCallback
from datasets import Dataset
from sklearn.metrics import f1_score

# -------------------------------------------------------------------
# 1. Configuración Global
# -------------------------------------------------------------------
MODELS_TO_PROCESS = [
    {"name": "BETO", "path": "dccuchile/bert-base-spanish-wwm-cased"},
    {"name": "RoBERTa_BNE", "path": "PlanTL-GOB-ES/roberta-base-bne"},
    {"name": "RoBERTuito", "path": "pysentimiento/robertuito-base-cased"},
    {"name": "XLM_Twitter", "path": "sdadas/xlm-roberta-large-twitter"} # Descomentar para incluir
]

N_FOLDS = 5
MAX_LENGTH = 128
label2id = {'P': 0, 'N': 1, 'NEU': 2, 'NONE': 3}
id2label = {0: 'P', 1: 'N', 2: 'NEU', 3: 'NONE'}

# -------------------------------------------------------------------
# 2. Funciones de Apoyo
# -------------------------------------------------------------------
def preparar_datos():
    if not os.path.exists('data/train.csv') or not os.path.exists('data/test.csv'):
        # Intentar buscar en raíz si no está en data/
        path_train = 'train.csv' if os.path.exists('train.csv') else 'data/train.csv'
        path_test = 'test.csv' if os.path.exists('test.csv') else 'data/test.csv'
        if not os.path.exists(path_train):
            print(f"ERROR: No se encontró el archivo de entrenamiento.")
            return None, None
    else:
        path_train, path_test = 'data/train.csv', 'data/test.csv'

    df_train = pd.read_csv(path_train)
    df_test = pd.read_csv(path_test)
    df_train['label'] = df_train['TARGET'].map(label2id)
    return df_train, df_test

def tokenizar_dataframe(df, tokenizer):
    dataset = Dataset.from_pandas(df)
    def tokenizar_batch(batch):
        return tokenizer(batch['TEXT'], padding='max_length', truncation=True, max_length=MAX_LENGTH)
    return dataset.map(tokenizar_batch, batched=True)

def compute_metrics(eval_pred):
    logits, labels = eval_pred
    preds = logits.argmax(-1)
    return {"macro_f1": f1_score(labels, preds, average='macro')}

# -------------------------------------------------------------------
# 3. Proceso Principal
# -------------------------------------------------------------------
def ejecutar_extraccion():
    df_train, df_test = preparar_datos()
    if df_train is None: return

    os.makedirs('matrices_stacking', exist_ok=True)

    for config in MODELS_TO_PROCESS:
        name = config['name']
        path = config['path']
        
        oof_path = f'matrices_stacking/oof_{name}.npy'
        test_path = f'matrices_stacking/test_{name}.npy'
        
        if os.path.exists(oof_path) and os.path.exists(test_path):
            print(f"\n[SKIP] Las matrices para {name} ya existen. Saltando...")
            continue

        print(f"\n" + "="*50)
        print(f" PROCESANDO MODELO: {name} ({path})")
        print("="*50)

        tokenizer = AutoTokenizer.from_pretrained(path)
        tokenized_test = tokenizar_dataframe(df_test, tokenizer)
        
        oof_probs = np.zeros((len(df_train), len(label2id)))
        test_probs = np.zeros((len(df_test), len(label2id)))
        
        skf = StratifiedKFold(n_splits=N_FOLDS, shuffle=True, random_state=42)
        
        for fold, (train_idx, val_idx) in enumerate(skf.split(df_train, df_train['label'])):
            print(f"\n--- Fold {fold + 1}/{N_FOLDS} ---")
            
            fold_train_df = df_train.iloc[train_idx]
            fold_val_df = df_train.iloc[val_idx]
            
            t_train = tokenizar_dataframe(fold_train_df, tokenizer)
            t_val = tokenizar_dataframe(fold_val_df, tokenizer)
            
            model = AutoModelForSequenceClassification.from_pretrained(
                path, num_labels=4, id2label=id2label, label2id=label2id,
                ignore_mismatched_sizes=True
            )
            
            batch_size = 4 if "large" in path.lower() else 16
            
            args = TrainingArguments(
                output_dir=f'./tmp_{name}_fold{fold}',
                num_train_epochs=100,
                per_device_train_batch_size=batch_size,
                per_device_eval_batch_size=batch_size * 2,
                gradient_accumulation_steps=4 if "large" in path.lower() else 1,
                learning_rate=2e-5,
                weight_decay=0.01,
                fp16=torch.cuda.is_available(),
                eval_strategy="epoch",
                save_strategy="epoch",
                load_best_model_at_end=True,
                metric_for_best_model="macro_f1",
                save_total_limit=1,
                logging_steps=100,
                report_to="none"
            )
            
            trainer = Trainer(
                model=model,
                args=args,
                train_dataset=t_train,
                eval_dataset=t_val,
                compute_metrics=compute_metrics,
                callbacks=[EarlyStoppingCallback(early_stopping_patience=5)]
            )
            
            trainer.train()
            
            # OOF Preds
            print(f"Extrayendo OOF para Fold {fold+1}...")
            val_preds = trainer.predict(t_val)
            oof_probs[val_idx] = torch.nn.functional.softmax(torch.tensor(val_preds.predictions), dim=-1).numpy()
            
            # Test Preds
            print(f"Extrayendo Test para Fold {fold+1}...")
            t_preds = trainer.predict(tokenized_test)
            test_probs += torch.nn.functional.softmax(torch.tensor(t_preds.predictions), dim=-1).numpy() / N_FOLDS
            
            # Limpieza VRAM
            del model, trainer, t_train, t_val
            gc.collect()
            if torch.cuda.is_available():
                torch.cuda.empty_cache()
                torch.cuda.synchronize()

        # Guardar resultados del modelo actual
        np.save(oof_path, oof_probs)
        np.save(test_path, test_probs)
        print(f"\n[OK] Matrices guardadas para {name}")

if __name__ == "__main__":
    ejecutar_extraccion()
