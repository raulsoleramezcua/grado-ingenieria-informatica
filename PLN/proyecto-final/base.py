import os
import re
import sys
import logging
import pandas as pd
import spacy
import nltk
from nltk.corpus import stopwords
from nltk.stem.snowball import SnowballStemmer
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.svm import LinearSVC
from sklearn.naive_bayes import ComplementNB
from sklearn.ensemble import RandomForestClassifier, VotingClassifier
from sklearn.pipeline import Pipeline, make_pipeline
from sklearn.metrics import classification_report, f1_score
from sklearn.model_selection import train_test_split, GridSearchCV

# -------------------------------------------------------------------
# 1. Configuración Inicial y Carga de Modelos Lingüísticos
# -------------------------------------------------------------------
# Se requiere instalar spacy y el modelo: python -m spacy download es_core_news_md
try:
    nlp = spacy.load("es_core_news_md")
except OSError:
    raise OSError(
        "Modelo de spaCy no encontrado. Ejecute: python -m spacy download es_core_news_md")

# Configuración de Stopwords con NLTK
try:
    stop_words_nltk = set(stopwords.words('spanish'))
except LookupError:
    nltk.download('stopwords')
    stop_words_nltk = set(stopwords.words('spanish'))

# Configuración de Stemmer Snowball
stemmer = SnowballStemmer('spanish')

# Ajuste de stopwords crítico para análisis de sentimiento:
# Removemos palabras de negación de la lista de stopwords para que no se filtren
palabras_clave_sentimiento = {'no', 'nunca', 'jamás',
                              'nada', 'ningún', 'ninguna', 'poco', 'mucho'}
stop_words_nltk = stop_words_nltk - palabras_clave_sentimiento

# -------------------------------------------------------------------
# 2. Funciones de Preprocesamiento
# -------------------------------------------------------------------


def limpiar_ruido_social(texto):
    """Elimina ruido estructural específico de publicaciones de X."""
    if not isinstance(texto, str):
        return ""
    texto = re.sub(r"http\S+|www\S+|https\S+", "",
                   texto, flags=re.MULTILINE)  # URLs
    # Menciones
    texto = re.sub(r"@\w+", "", texto)
    # Hashtags (se mantiene el texto)
    texto = re.sub(r"#(\w+)", r"\1", texto)
    # Letras repetidas (ej. holaaaa -> holaa)
    texto = re.sub(r"(.)\1{2,}", r"\1\1", texto)
    return texto


def tokenizador_snowball(documento):
    """Tokeniza, aplica stemming (Snowball) y filtra palabras vacías (NLTK) y puntuación."""
    doc_limpio = limpiar_ruido_social(documento)
    # Tokenización simple por palabras (para stemming no necesitamos la potencia de spaCy)
    # Aunque podemos seguir usando spaCy para tokenizar y luego stemmizar cada token
    tokens = nlp(doc_limpio)

    tokens_procesados = [
        stemmer.stem(token.text.lower()) for token in tokens
        if not token.is_punct and token.text.lower() not in stop_words_nltk and token.text.strip()
    ]
    return tokens_procesados

# -------------------------------------------------------------------
# Configuración de Logging
# -------------------------------------------------------------------
logging.basicConfig(
    level=logging.INFO,
    format='%(message)s',
    handlers=[
        logging.FileHandler("ejecucion.log", mode='w', encoding='utf-8'),
        logging.StreamHandler(sys.stdout)
    ]
)

# -------------------------------------------------------------------
def main():
    logging.info("1. Cargando conjuntos de datos...")
    # Rutas actualizadas a la carpeta data
    ruta_train = 'data/train.csv'
    ruta_test = 'data/test.csv'
    
    try:
        # Se asume que el CSV tiene columnas como 'Id', 'Tweet' (texto) y 'Sentiment' (etiqueta)
        df_train = pd.read_csv(ruta_train)
        df_test = pd.read_csv(ruta_test)
    except FileNotFoundError:
        logging.info("Archivos de datos no encontrados. Se crearán datos simulados para validación del código.")
        # Generación de datos simulados para evitar fallos si no se encuentran los CSV
        df_train = pd.DataFrame({
            'ID': range(100),
            'TEXT': ["Esto es maravilloso :)"] * 25 + ["Odio este servicio, es pésimo"] * 25 + 
                     ["Hoy es martes"] * 25 + ["No tengo opinión alguna"] * 25,
            'TARGET': ['P']*25 + ['N']*25 + ['NEU']*25 + ['NONE']*25
        })
        df_test = pd.DataFrame({'ID': range(101, 111), 'TEXT': ["Me encanta"] * 5 + ["Horrible"] * 5})
    
    # Ajuste de los nombres de las columnas según los archivos CSV reales
    columna_texto = 'TEXT' 
    columna_etiqueta = 'TARGET'
    columna_id = 'ID'
    
    X = df_train[columna_texto]
    y = df_train[columna_etiqueta]
    
    # División para validación local (80% entrenamiento, 20% validación)
    X_train, X_val, y_train, y_val = train_test_split(X, y, test_size=0.2, random_state=42, stratify=y)
    
    logging.info("2. Definiendo vectorizador y modelos...")
    vectorizador_tfidf = TfidfVectorizer(
        tokenizer=tokenizador_snowball,
        ngram_range=(1, 2),
        max_df=0.90,
        min_df=2
    )
    
    # Diccionario con los modelos a evaluar
    modelos = {
        "SVM Lineal": LinearSVC(random_state=42, max_iter=2000),
        "Naive Bayes (Complement)": ComplementNB(),
        "Random Forest": RandomForestClassifier(random_state=42)
    }
    
    # -------------------------------------------------------------------
    # 3. Búsqueda de Hiperparámetros y Entrenamiento
    # -------------------------------------------------------------------
    logging.info("\n3. Iniciando optimización de modelos (GridSearch)...")
    
    # Definición de mallas de parámetros para cada modelo
    param_grids = {
        "SVM Lineal": {
            'clasificador__C': [0.1, 1, 10],
            'clasificador__class_weight': ['balanced', None]
        },
        "Naive Bayes (Complement)": {
            'clasificador__alpha': [0.1, 0.5, 1.0, 2.0]
        },
        "Random Forest": {
            'clasificador__n_estimators': [100, 200],
            'clasificador__max_depth': [None, 20]
        }
    }
    
    mejores_estimadores = {}
    
    for nombre_modelo, clasificador in modelos.items():
        logging.info(f"--- Optimizando: {nombre_modelo} ---")
        
        pipeline = Pipeline([
            ('vectorizador', vectorizador_tfidf),
            ('clasificador', clasificador)
        ])
        
        # GridSearch con validación cruzada (3-fold para no tardar demasiado)
        grid_search = GridSearchCV(
            pipeline, 
            param_grids[nombre_modelo], 
            cv=3, 
            scoring='f1_macro', 
            n_jobs=1,
            verbose=0
        )
        
        grid_search.fit(X_train, y_train)
        
        mejores_estimadores[nombre_modelo] = grid_search.best_estimator_
        logging.info(f"Mejor configuración: {grid_search.best_params_}")
        
        # Evaluación local
        predicciones_val = grid_search.predict(X_val)
        f1_macro = f1_score(y_val, predicciones_val, average='macro')
        logging.info(f"Macro-F1 Score en validación: {f1_macro:.4f}")
        logging.info(classification_report(y_val, predicciones_val))

    # -------------------------------------------------------------------
    # 4. Ensamble de Modelos (Voting Classifier)
    # -------------------------------------------------------------------
    logging.info("\n4. Creando Ensamble (Voting Classifier) con los mejores modelos...")
    
    ensamble = VotingClassifier(
        estimators=[
            ('svm', mejores_estimadores["SVM Lineal"].named_steps['clasificador']),
            ('nb', mejores_estimadores["Naive Bayes (Complement)"].named_steps['clasificador']),
            ('rf', mejores_estimadores["Random Forest"].named_steps['clasificador'])
        ],
        voting='hard'
    )
    
    pipeline_ensamble = Pipeline([
        ('vectorizador', vectorizador_tfidf),
        ('ensamble', ensamble)
    ])
    
    logging.info("Entrenando Ensamble con el 80% de los datos...")
    pipeline_ensamble.fit(X_train, y_train)
    
    predicciones_ensamble = pipeline_ensamble.predict(X_val)
    f1_ensamble = f1_score(y_val, predicciones_ensamble, average='macro')
    logging.info(f"Macro-F1 del Ensamble en validación: {f1_ensamble:.4f}")
    logging.info(classification_report(y_val, predicciones_ensamble))

    # -------------------------------------------------------------------
    # 5. Generación de Submissions
    # -------------------------------------------------------------------
    logging.info("\n5. Generando archivos de submission...")
    carpeta_output = 'submissions'
    if not os.path.exists(carpeta_output):
        os.makedirs(carpeta_output)
    
    X_test = df_test[columna_texto]
    
    # Añadimos el ensamble a la lista de modelos para generar su submission
    modelos_finales = {**mejores_estimadores, "Ensamble_Voting": pipeline_ensamble}
    
    for nombre, estimator in modelos_finales.items():
        logging.info(f"--- Procesando submission para: {nombre} ---")
        
        # Re-entrenar con el 100% de los datos
        estimator.fit(X, y)
        
        predicciones = estimator.predict(X_test)
        
        nombre_archivo = f"submission_{nombre.lower().replace(' ', '_')}.csv"
        ruta_archivo = os.path.join(carpeta_output, nombre_archivo)
        
        df_submission = pd.DataFrame({
            'ID': df_test[columna_id], 
            'TARGET': predicciones
        })
        df_submission.to_csv(ruta_archivo, index=False)
        logging.info(f"Archivo guardado: {ruta_archivo}")

    logging.info("\nProceso finalizado. El ensamble y los modelos optimizados están listos.")

if __name__ == "__main__":
    main()
