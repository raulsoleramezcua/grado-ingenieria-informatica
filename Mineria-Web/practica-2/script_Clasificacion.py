import pandas as pd
import numpy as np
import time
from sklearn.feature_extraction.text import CountVectorizer, TfidfVectorizer
from sklearn.preprocessing import OrdinalEncoder
from sklearn.model_selection import GridSearchCV, cross_val_score
from sklearn.neighbors import KNeighborsClassifier
from sklearn.naive_bayes import MultinomialNB, GaussianNB
from sklearn.pipeline import Pipeline
from sklearn.base import TransformerMixin

# ==========================================
# 1. CARGA Y PREPARACIÓN DE DATOS
# ==========================================
print("Cargando datos...")
data = pd.read_csv('news_reducido.csv')
data.dropna(subset=['text'], inplace=True) #Eliminar textos vacíos

X_raw = data['text'].astype(str)
enc = OrdinalEncoder()
y = enc.fit_transform(data[['category']]).flatten()

#Definimos las 3 representaciones exigidas limitando a 5000 características
vectorizadores = {
    'Binaria': CountVectorizer(binary=True, stop_words='english', max_features=5000),
    'Frecuencia': CountVectorizer(binary=False, stop_words='english', max_features=5000),
    'TF-IDF': TfidfVectorizer(stop_words='english', max_features=5000)
}

# ==========================================
# 2. CLASIFICACIÓN CON K-NN
# ==========================================
print("\n" + "="*40)
print(" EVALUACIÓN K-NEAREST NEIGHBORS (K-NN)")
print("="*40)


parametros_knn = {
    'knn__n_neighbors': [3, 5, 7],         # Número de vecinos
    'knn__weights': ['uniform', 'distance'], # Peso de los vecinos
    'knn__p': [1, 2]                       # 1: Manhattan, 2: Euclídea
}

for nombre_rep, vect in vectorizadores.items():
    pipeline_knn = Pipeline([
        ('vect', vect),
        ('knn', KNeighborsClassifier())
    ])
    
    grid_knn = GridSearchCV(pipeline_knn, parametros_knn, cv=5, scoring='accuracy', n_jobs=-1)
    
    inicio = time.time()
    grid_knn.fit(X_raw, y)
    fin = time.time()
    
    print(f"\n--- Representación: {nombre_rep} ---")
    print(f"Mejores hiperparámetros: {grid_knn.best_params_}")
    print(f"Mejor Accuracy (Precisión): {grid_knn.best_score_:.4f}")
    print(f"Tiempo de búsqueda y evaluación: {fin - inicio:.2f} segundos")


# ==========================================
# 3. CLASIFICACIÓN CON NAÏVE BAYES
# ==========================================
print("\n" + "="*40)
print(" EVALUACIÓN NAÏVE BAYES")
print("="*40)

# Clase auxiliar para convertir matrices dispersas a densas (Requisito de GaussianNB)
class DenseTransformer(TransformerMixin):
    def fit(self, X, y=None, **fit_params):
        return self
    def transform(self, X, y=None, **fit_params):
        return X.toarray()

for nombre_rep, vect in vectorizadores.items():
    print(f"\n--- Representación: {nombre_rep} ---")
    
    #A. Multinomial Naïve Bayes
    pipe_mnb = Pipeline([
        ('vect', vect),
        ('mnb', MultinomialNB())
    ])
    inicio = time.time()
    scores_mnb = cross_val_score(pipe_mnb, X_raw, y, cv=5, scoring='accuracy', n_jobs=-1)
    fin = time.time()
    print(f"MultinomialNB -> Accuracy Media: {scores_mnb.mean():.4f} (Tiempo: {fin-inicio:.2f}s)")
    
    #B. Gaussian Naïve Bayes
    pipe_gnb = Pipeline([
        ('vect', vect),
        ('to_dense', DenseTransformer()),
        ('gnb', GaussianNB())
    ])
    inicio = time.time()
    scores_gnb = cross_val_score(pipe_gnb, X_raw, y, cv=5, scoring='accuracy', n_jobs=-1)
    fin = time.time()
    print(f"GaussianNB    -> Accuracy Media: {scores_gnb.mean():.4f} (Tiempo: {fin-inicio:.2f}s)")