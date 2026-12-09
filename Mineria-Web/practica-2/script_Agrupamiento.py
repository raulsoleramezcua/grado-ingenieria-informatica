import numpy as np
import pandas as pd
import time
from sklearn.cluster import KMeans
from sklearn.mixture import GaussianMixture
from sklearn.feature_extraction.text import CountVectorizer, TfidfVectorizer
from sklearn.naive_bayes import MultinomialNB
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import OrdinalEncoder
from sklearn.model_selection import StratifiedKFold
from sklearn.metrics import adjusted_rand_score, silhouette_score, homogeneity_score, completeness_score
from sklearn.manifold import TSNE
import matplotlib.pyplot as plt

dataset = 'news_reducido.csv'

# --- 1. CARGA Y LIMPIEZA DE DATOS ---
print("Cargando y limpiando datos...")
data = pd.read_csv(dataset)
data.dropna(subset=['text'], inplace=True)

X = data['text'].astype(str).to_numpy()

enc = OrdinalEncoder()
y = enc.fit_transform(np.reshape(data['category'], (-1,1))).reshape(-1)

skf = StratifiedKFold(n_splits=5, shuffle=True, random_state=42)

# --- 2. PIPELINES PARA K-MEANS ---
semilla_kmeans = 57

kmeans_binario = Pipeline([
    ('vect', CountVectorizer(binary=True, stop_words='english', max_features=5000)),
    ('clf', KMeans(n_clusters=4, random_state=semilla_kmeans, n_init=10))
])

kmeans_frecuencia = Pipeline([
    ('vect', CountVectorizer(binary=False, stop_words='english', max_features=5000)),
    ('clf', KMeans(n_clusters=4, random_state=semilla_kmeans, n_init=10))
])

kmeans_tfidf = Pipeline([
    ('vect_tfidf', TfidfVectorizer(stop_words='english', max_features=5000)),
    ('clf', KMeans(n_clusters=4, random_state=semilla_kmeans, n_init=10))
])


print(f"\n--- EVALUANDO K-MEANS (Semilla: {semilla_kmeans}) ---")

ari_binario_lista = []
ari_frecuencia_lista = []
ari_tfidf_lista = []

for i, (tra, tst) in enumerate(skf.split(X, y)):
    print(f"Entrenando Fold {i+1}...")
    
    kmeans_binario.fit(X[tra])
    kmeans_frecuencia.fit(X[tra])
    kmeans_tfidf.fit(X[tra])
    
    labels_bin = kmeans_binario.predict(X[tst])
    labels_frec = kmeans_frecuencia.predict(X[tst])
    labels_tfidf = kmeans_tfidf.predict(X[tst])
    
    ari_bin = adjusted_rand_score(y[tst], labels_bin)
    ari_frec = adjusted_rand_score(y[tst], labels_frec)
    ari_tfidf = adjusted_rand_score(y[tst], labels_tfidf)
    
    ari_binario_lista.append(ari_bin)
    ari_frecuencia_lista.append(ari_frec)
    ari_tfidf_lista.append(ari_tfidf)

    print(f"  ARI Binario:    {ari_bin:.4f}")
    print(f"  ARI Frecuencia: {ari_frec:.4f}")
    print(f"  ARI TF-IDF:     {ari_tfidf:.4f}")

print(f"\nRESULTADOS MEDIOS CLUSTERING:")
print(f"Media ARI Binario:    {np.mean(ari_binario_lista):.4f}")
print(f"Media ARI Frecuencia: {np.mean(ari_frecuencia_lista):.4f}")
print(f"Media ARI TF-IDF:     {np.mean(ari_tfidf_lista):.4f}")

mejor_pipeline = kmeans_tfidf
mejor_pipeline.fit(X)
mejores_etiquetas = mejor_pipeline.predict(X)

df_resultados = pd.DataFrame({
    'Texto': X,
    'Categoria_Real': y,
    'Cluster_Asignado': mejores_etiquetas
})
df_resultados.to_csv('mejores_clusters.csv', index=False, encoding='utf-8')
print("Archivo 'mejores_clusters.csv' guardado")


X_tfidf_final = mejor_pipeline.named_steps['vect_tfidf'].transform(X)


sil_score = silhouette_score(X_tfidf_final, mejores_etiquetas, sample_size=3000, random_state=42)
homog = homogeneity_score(y, mejores_etiquetas)
compl = completeness_score(y, mejores_etiquetas)
ari_global = adjusted_rand_score(y, mejores_etiquetas)

print(f"Coeficiente de Silhouette (Interna): {sil_score:.4f}")
print(f"ARI Global (Externa): {ari_global:.4f}")
print(f"Homogeneidad (Externa): {homog:.4f}")
print(f"Completitud (Externa): {compl:.4f}")


X_tfidf_densa = X_tfidf_final.toarray()

tsne = TSNE(n_components=2, random_state=42, init='random')
X_2d = tsne.fit_transform(X_tfidf_densa)

plt.figure(figsize=(10, 8))
scatter = plt.scatter(X_2d[:, 0], X_2d[:, 1], c=mejores_etiquetas, cmap='viridis', alpha=0.6)
plt.title('Visualización de Clústeres (TF-IDF Limpio - Max 5000)')
plt.colorbar(scatter, label='Número de Clúster')
plt.xlabel('Dimensión 1 (t-SNE)')
plt.ylabel('Dimensión 2 (t-SNE)')

plt.savefig('grafico_clusters_tsne.png')
print("Gráfico guardado!")

inicio_gmm = time.time()
gmm = GaussianMixture(n_components=4, random_state=42)
gmm_labels = gmm.fit_predict(X_tfidf_densa) # Usa la matriz densa
fin_gmm = time.time()

ari_gmm = adjusted_rand_score(y, gmm_labels)
tiempo_gmm = fin_gmm - inicio_gmm

print(f"ARI obtenido con GMM: {ari_gmm:.4f}")
print(f"Tiempo de ejecución GMM: {tiempo_gmm:.2f} segundos")

plt.show()