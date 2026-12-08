import os
import sys
import logging
import pandas as pd
import numpy as np
import torch
from sklearn.model_selection import train_test_split
from sklearn.metrics import f1_score, classification_report
from transformers import AutoTokenizer, AutoModelForSequenceClassification
from transformers import TrainingArguments, Trainer, EarlyStoppingCallback
from datasets import Dataset

# -------------------------------------------------------------------
# Configuración de Logging
# -------------------------------------------------------------------
logging.basicConfig(
    level=logging.INFO,
    format='%(message)s',
    handlers=[
        logging.FileHandler("ejecucion_transformer.log", mode='w', encoding='utf-8'),
        logging.StreamHandler(sys.stdout)
    ]
)

# -------------------------------------------------------------------
# 1. Configuración y Mapeo de Etiquetas
# -------------------------------------------------------------------
'''
Bases
RoBERTa-BNE: IsGarrido/roberta-base-bne
BETO: dccuchile/bert-base-spanish-wwm-cased
RoBERTuito: pysentimiento/robertuito-base-uncased
Beto multilingual uncased: google-bert/bert-base-multilingual-uncased
XLM-RoBERTa-Large-Twitter: sdadas/xlm-roberta-large-twitter
'''
MODEL_NAME = "pysentimiento/robertuito-base-cased"
MAX_LENGTH = 512 

# Diccionarios de conversión para las 4 clases (P, N, NEU, NONE)
label2id = {'P': 0, 'N': 1, 'NEU': 2, 'NONE': 3}
id2label = {0: 'P', 1: 'N', 2: 'NEU', 3: 'NONE'}

def preparar_datos():
    """Carga los conjuntos de datos y formatea las etiquetas."""
    ruta_train = 'data/train.csv'
    ruta_test = 'data/test.csv'
    
    columna_texto = 'TEXT'
    columna_etiqueta = 'TARGET'
    columna_id = 'ID'

    try:
        df_train = pd.read_csv(ruta_train)
        df_test = pd.read_csv(ruta_test)
        logging.info(f"Datos cargados correctamente: {len(df_train)} filas de entrenamiento.")
    except FileNotFoundError:
        logging.info("Archivos no encontrados en la carpeta 'data/'. Generando datos simulados...")
        df_train = pd.DataFrame({
            'ID': range(100),
            'TEXT': ["Excelente servicio"] * 25 + ["Pésima atención"] * 25 + 
                     ["Hoy es lunes"] * 25 + ["Sin comentarios"] * 25,
            'TARGET': ['P']*25 + ['N']*25 + ['NEU']*25 + ['NONE']*25
        })
        df_test = pd.DataFrame({'ID': range(101, 111), 'TEXT': ["Maravilloso"] * 5 + ["Desastroso"] * 5})

    # Mapeo de variables categóricas a enteros
    df_train['label'] = df_train[columna_etiqueta].map(label2id)
    
    # División estratificada para validación local
    df_train_split, df_val_split = train_test_split(
        df_train, test_size=0.2, random_state=42, stratify=df_train['label']
    )
    
    return df_train_split, df_val_split, df_test, columna_texto, columna_id

# -------------------------------------------------------------------
# 2. Flujo Principal
# -------------------------------------------------------------------
def main():
    logging.info(f"1. Cargando tokenizador del modelo: {MODEL_NAME}")
    tokenizer = AutoTokenizer.from_pretrained(MODEL_NAME)
    
    df_train, df_val, df_test, columna_texto, columna_id = preparar_datos()
    
    # Conversión de DataFrames de Pandas a objetos Dataset de Hugging Face
    dataset_train = Dataset.from_pandas(df_train)
    dataset_val = Dataset.from_pandas(df_val)
    dataset_test = Dataset.from_pandas(df_test)
    
    def tokenizar_batch(batch):
        """Aplica tokenización con padding y truncamiento dinámico."""
        return tokenizer(
            batch[columna_texto], 
            padding='max_length', 
            truncation=True, 
            max_length=MAX_LENGTH
        )
    
    logging.info("2. Procesando y tokenizando los textos...")
    tokenized_train = dataset_train.map(tokenizar_batch, batched=True)
    tokenized_val = dataset_val.map(tokenizar_batch, batched=True)
    tokenized_test = dataset_test.map(tokenizar_batch, batched=True)
    
    # -------------------------------------------------------------------
    # 3. Inicialización del Modelo y Métricas
    # -------------------------------------------------------------------
    logging.info("3. Descargando e inicializando la arquitectura Transformer...")
    model = AutoModelForSequenceClassification.from_pretrained(
        MODEL_NAME, 
        num_labels=4,
        id2label=id2label,
        label2id=label2id,
        ignore_mismatched_sizes=True
    )
    
    def compute_metrics(eval_pred):
        """Calcula la métrica macro-F1 exigida en las especificaciones."""
        logits, labels = eval_pred
        predictions = np.argmax(logits, axis=-1)
        macro_f1 = f1_score(labels, predictions, average='macro')
        return {"macro_f1": macro_f1}
    
    # -------------------------------------------------------------------
    # 4. Configuración del Entrenamiento (Fine-Tuning)
    # -------------------------------------------------------------------
    training_args = TrainingArguments(
        output_dir='./resultados_transformer',
        eval_strategy="epoch",            # Evaluar al final de cada epoch
        save_strategy="epoch",
        learning_rate=2e-5,                  # Tasa de aprendizaje conservadora
        per_device_train_batch_size=8,       # Reducido para mayor compatibilidad de VRAM
        per_device_eval_batch_size=16,
        num_train_epochs=100,                  # 3 epochs suelen bastar para evitar overfitting
        weight_decay=0.01,                   # Regularización L2
        load_best_model_at_end=True,         # Retener los pesos con mejor desempeño en validación
        metric_for_best_model="macro_f1",    # Métrica de optimización
        fp16=torch.cuda.is_available(),      # Precisión mixta si hay GPU
        logging_dir='./logs',
        logging_steps=50,
        push_to_hub=False,
    )
    
    trainer = Trainer(
        model=model,
        args=training_args,
        train_dataset=tokenized_train,
        eval_dataset=tokenized_val,
        compute_metrics=compute_metrics,
        callbacks=[EarlyStoppingCallback(early_stopping_patience=5)] # Detener si no mejora en 2 épocas
    )
    
    # -------------------------------------------------------------------
    # 5. Ejecución del Entrenamiento y Predicción
    # -------------------------------------------------------------------
    logging.info("\n4. Iniciando fase de ajuste fino (Fine-Tuning)...")
    trainer.train()
    
    logging.info("\n5. Evaluando el modelo óptimo sobre el conjunto de validación local...")
    eval_results = trainer.evaluate()
    logging.info(f"Resultados de Evaluación: {eval_results}")
    
    logging.info("\n6. Generando predicciones sobre el conjunto de Test para Kaggle...")
    test_predictions = trainer.predict(tokenized_test)
    test_preds_argmax = np.argmax(test_predictions.predictions, axis=-1)
    
    # Mapeo inverso de los enteros a las etiquetas en formato texto
    predicciones_finales = [id2label[pred] for pred in test_preds_argmax]
    
    # Construcción del archivo de salida
    df_submission = pd.DataFrame({
        'ID': df_test[columna_id], 
        'TARGET': predicciones_finales
    })
    
    nombre_archivo_salida = 'submission_transformer.csv'
    df_submission.to_csv(nombre_archivo_salida, index=False)
    logging.info(f"\nProceso finalizado. Archivo '{nombre_archivo_salida}' generado exitosamente.")

if __name__ == "__main__":
    main()
