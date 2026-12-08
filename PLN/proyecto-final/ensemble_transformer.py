import pandas as pd
import numpy as np
import torch
from torch.nn.functional import softmax
from scipy.stats import mode
from transformers import AutoTokenizer, AutoModelForSequenceClassification
from datasets import Dataset
import os
import sys
import gc

# -------------------------------------------------------------------
# 1. Configuración de Modelos y Dispositivo
# -------------------------------------------------------------------
RUTAS_MODELOS = [
    './modelo_beto_finetuned',
    './modelo_roberta_bne_finetuned',
    './modelo_robertuito_finetuned',
    './modelo_xlm_twitter_finetuned'
]

MAX_LENGTH = 128
label2id = {'P': 0, 'N': 1, 'NEU': 2, 'NONE': 3}
id2label = {0: 'P', 1: 'N', 2: 'NEU', 3: 'NONE'}

device = torch.device("cuda" if torch.cuda.is_available() else "cpu")

# -------------------------------------------------------------------
# 2. Funciones de Carga e Inferencia Individual
# -------------------------------------------------------------------
def obtener_probabilidades_modelo(ruta_modelo, dataset_textos):
    """
    Carga un modelo específico, procesa los textos y devuelve 
    una matriz numpy con las probabilidades (Softmax).
    """
    if not os.path.exists(ruta_modelo):
        print(f"ERROR: No se encontró el modelo en {ruta_modelo}. Ejecuta primero train_all_models.py")
        sys.exit(1)

    print(f"\n>>> Procesando con modelo: {ruta_modelo}")
    tokenizer = AutoTokenizer.from_pretrained(ruta_modelo)
    model = AutoModelForSequenceClassification.from_pretrained(ruta_modelo)
    model.to(device)
    model.eval()

    def tokenizar(batch):
        return tokenizer(batch['TEXT'], padding='max_length', truncation=True, max_length=MAX_LENGTH)
    
    dataset_tokenizado = dataset_textos.map(tokenizar, batched=True)
    dataset_tokenizado.set_format(type='torch', columns=['input_ids', 'attention_mask'])
    
    dataloader = torch.utils.data.DataLoader(dataset_tokenizado, batch_size=32)
    
    todas_las_probabilidades = []
    
    with torch.no_grad():
        for batch in dataloader:
            input_ids = batch['input_ids'].to(device)
            attention_mask = batch['attention_mask'].to(device)
            
            outputs = model(input_ids=input_ids, attention_mask=attention_mask)
            logits = outputs.logits
            probs = softmax(logits, dim=-1)
            todas_las_probabilidades.append(probs.cpu().numpy())
            
    # Liberar memoria del modelo antes de salir
    del model
    del tokenizer
    gc.collect()
    if torch.cuda.is_available():
        torch.cuda.empty_cache()

    return np.vstack(todas_las_probabilidades)

# -------------------------------------------------------------------
# 3. Lógica de Ensamblado (Voting)
# -------------------------------------------------------------------
def ejecutar_ensamblado():
    print("1. Cargando conjunto de Test...")
    # Ajustado a la ruta de tu proyecto
    df_test = pd.read_csv('data/test.csv')
    dataset_test = Dataset.from_pandas(df_test[['ID', 'TEXT']])
    
    matrices_probabilidades = []
    
    for ruta in RUTAS_MODELOS:
        probs = obtener_probabilidades_modelo(ruta, dataset_test)
        matrices_probabilidades.append(probs)
        
    tensor_probs = np.array(matrices_probabilidades)
    
    # Asegurar que existe carpeta submissions
    if not os.path.exists('submissions'):
        os.makedirs('submissions')

    print("\n2. Computando Soft Voting...")
    # Promedio de probabilidades
    probs_soft = np.mean(tensor_probs, axis=0)
    predicciones_soft_idx = np.argmax(probs_soft, axis=1)
    predicciones_soft = [id2label[idx] for idx in predicciones_soft_idx]
    
    print("3. Computando Hard Voting...")
    # Votación por mayoría (moda)
    predicciones_individuales_idx = np.argmax(tensor_probs, axis=-1)
    # scipy.stats.mode devuelve (valores, cuentas)
    moda_resultado = mode(predicciones_individuales_idx, axis=0, keepdims=True).mode[0]
    predicciones_hard = [id2label[idx] for idx in moda_resultado]
    
    # -------------------------------------------------------------------
    # 4. Generación de Archivos de Envío (Submissions)
    # -------------------------------------------------------------------
    df_soft = pd.DataFrame({'ID': df_test['ID'], 'TARGET': predicciones_soft})
    df_soft.to_csv('submissions/submission_transformer_soft_voting.csv', index=False)
    
    df_hard = pd.DataFrame({'ID': df_test['ID'], 'TARGET': predicciones_hard})
    df_hard.to_csv('submissions/submission_transformer_hard_voting.csv', index=False)
    
    print("\n4. Proceso finalizado. Archivos generados en carpeta 'submissions/':")
    print("  - submission_transformer_soft_voting.csv")
    print("  - submission_transformer_hard_voting.csv")

if __name__ == "__main__":
    ejecutar_ensamblado()
