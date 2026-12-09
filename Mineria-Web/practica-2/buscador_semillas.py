import numpy as np
import pandas as pd
from sklearn.cluster import KMeans
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.preprocessing import OrdinalEncoder
from sklearn.model_selection import StratifiedKFold
from sklearn.metrics import adjusted_rand_score

data = pd.read_csv('news_reducido.csv')

data.dropna(subset=['text'], inplace=True) 
X = data['text'].astype(str).to_numpy()

enc = OrdinalEncoder()
y = enc.fit_transform(np.reshape(data['category'], (-1,1))).reshape(-1)

tfidf = TfidfVectorizer(max_features=5000, stop_words='english')
X_tfidf = tfidf.fit_transform(X)

skf = StratifiedKFold(n_splits=5, shuffle=True, random_state=42)

mejor_ari_medio = -1
mejor_semilla = -1

print("\nIniciando torneo de semillas...")
for s in range(101):
    ari_folds = []
    
    for tra, tst in skf.split(X, y):
        kmeans = KMeans(n_clusters=4, random_state=s, n_init=10)
        kmeans.fit(X_tfidf[tra])
        etiquetas = kmeans.predict(X_tfidf[tst])
        
        ari_actual = adjusted_rand_score(y[tst], etiquetas)
        ari_folds.append(ari_actual)
        
    ari_medio = np.mean(ari_folds)
    
    if ari_medio > mejor_ari_medio:
        mejor_ari_medio = ari_medio
        mejor_semilla = s
        print(f"Mejor semilla encontrada || Semilla {s:>2}  ARI Medio: {mejor_ari_medio:.4f}")

print("-" * 40)
print(f"MEJOR SEMILLA: {mejor_semilla}")
print(f"Con un ARI Medio de: {mejor_ari_medio:.4f}")
print("-" * 40)