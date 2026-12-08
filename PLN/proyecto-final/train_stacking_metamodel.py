import numpy as np
import pandas as pd
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import f1_score, classification_report
import os

# 1. Configuración
MODELOS = ["BETO", "RoBERTa_BNE", "RoBERTuito", "XLM_Twitter"] # Los ALIAS usados en el script anterior
label2id = {'P': 0, 'N': 1, 'NEU': 2, 'NONE': 3}
id2label = {0: 'P', 1: 'N', 2: 'NEU', 3: 'NONE'}

def entrenar_stacking():
    print("=== Iniciando Entrenamiento del Metamodelo (Stacking) ===")
    
    # 2. Cargar etiquetas reales del entrenamiento
    df_train = pd.read_csv('data/train.csv')
    y_train = df_train['TARGET'].map(label2id).values
    
    # 3. Cargar y concatenar matrices OOF (Features de entrenamiento)
    X_train_meta = []
    for m in MODELOS:
        path = f'matrices_stacking/oof_{m}.npy'
        if os.path.exists(path):
            X_train_meta.append(np.load(path))
        else:
            print(f"ERROR: No se encuentra {path}")
            return

    X_train_meta = np.hstack(X_train_meta) # Concatenación horizontal
    
    # 4. Entrenar Metamodelo (Regresión Logística)
    # En versiones modernas de sklearn, multi_class se gestiona automáticamente
    meta_model = LogisticRegression(max_iter=1000)
    meta_model.fit(X_train_meta, y_train)
    
    # Evaluar sobre los mismos datos OOF (estimación de performance)
    train_preds = meta_model.predict(X_train_meta)
    print("\nReporte de Clasificación del Metamodelo (OOF):")
    print(classification_report(y_train, train_preds, target_names=label2id.keys()))
    print(f"Macro-F1 Score: {f1_score(y_train, train_preds, average='macro'):.4f}")

    # 5. Cargar y concatenar matrices de Test (Features de inferencia)
    X_test_meta = []
    for m in MODELOS:
        X_test_meta.append(np.load(f'matrices_stacking/test_{m}.npy'))
    
    X_test_meta = np.hstack(X_test_meta)
    
    # 6. Predicción Final
    print("\nGenerando predicciones finales para Test...")
    final_preds_idx = meta_model.predict(X_test_meta)
    final_labels = [id2label[idx] for idx in final_preds_idx]
    
    # 7. Crear archivo de Submission
    df_test = pd.read_csv('data/test.csv')
    submission = pd.DataFrame({
        'ID': df_test['ID'],
        'TARGET': final_labels
    })
    
    os.makedirs('submissions', exist_ok=True)
    submission.to_csv('submissions/submission_stacking_final.csv', index=False)
    print("\n¡Hecho! Archivo guardado en: submissions/submission_stacking_final.csv")

if __name__ == "__main__":
    entrenar_stacking()
