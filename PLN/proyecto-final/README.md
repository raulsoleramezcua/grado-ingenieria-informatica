# Pipeline de Análisis de Sentimiento con Transformers y Stacking

Este proyecto implementa una solución avanzada de Clasificación de Sentimientos en español para la competición de Kaggle. La arquitectura se basa en un sistema de **Stacking de modelos Transformer**, diseñado para maximizar el rendimiento (Macro-F1 Score) manteniendo una gestión eficiente de la memoria de vídeo (VRAM).

## 🚀 Arquitectura del Proyecto

El sistema se divide en tres fases principales:

### 1. Fine-Tuning de Modelos Base (`train_all_models.py`)
Entrenamiento supervisado de las arquitecturas líderes para el español:
*   **BETO**: BERT pre-entrenado en español (WWM).
*   **RoBERTa-BNE**: Basado en datos de la Biblioteca Nacional de España.
*   **RoBERTuito**: Especializado en lenguaje coloquial y redes sociales.
*   **XLM-RoBERTa-Large-Twitter**: Modelo multilingüe a gran escala para Twitter.

### 2. Extracción de Predicciones OOF (`extract_oof_features.py`)
Para evitar el sesgo en el metamodelo, se implementa un esquema de **Validación Cruzada Estratificada (Stratified K-Fold)** de 5 pliegues:
*   **OOF (Out-Of-Fold)**: Generación de probabilidades para cada muestra de entrenamiento cuando esta actúa como validación.
*   **Test-Inference**: Cada fold predice sobre el conjunto de test; el promedio de estas predicciones constituye la entrada para el metamodelo.

### 3. Metamodelo de Stacking (`train_stacking_metamodel.py`)
Un clasificador de segundo nivel (Regresión Logística multinomial) que aprende a combinar de forma óptima las probabilidades de los modelos base. Este metamodelo genera el archivo `submission_stacking_final.csv`.

## 💾 Optimización de Memoria (VRAM)

Debido a la profundidad de los modelos y la iteración por folds, se ha implementado una gestión de memoria crítica:
*   **Limpieza Explícita**: Uso de `gc.collect()` y `torch.cuda.empty_cache()` tras el entrenamiento de cada fold/modelo.
*   **Sincronización**: Uso de `torch.cuda.synchronize()` para asegurar la liberación total de recursos antes del siguiente ciclo.
*   **Batch Size Dinámico**: Ajuste automático del tamaño de lote según la arquitectura (e.g., batch de 4 para modelos *Large*).

## 📋 Instrucciones de Uso

### Requisitos
```bash
pip install torch transformers datasets pandas numpy scikit-learn sentencepiece
```

### Ejecución del Pipeline
1.  **Entrenamiento Individual (Opcional)**:
    ```bash
    python train_all_models.py
    ```
2.  **Generación de Matrices para Stacking**:
    Configura los modelos en `extract_oof_features.py` y ejecuta:
    ```bash
    python extract_oof_features.py
    ```
3.  **Entrenamiento del Metamodelo y Final Inferencia**:
    ```bash
    python train_stacking_metamodel.py
    ```

## 📊 Resultados Esperados
El sistema está diseñado para superar el rendimiento de cualquier modelo individual mediante la combinación de fortalezas: RoBERTuito captura mejor los modismos, mientras que RoBERTa-BNE y XLM aportan una comprensión semántica más formal y profunda.

---
**Curso:** Procesamiento de Lenguaje Natural (PLN)
