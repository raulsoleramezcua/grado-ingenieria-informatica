import os
import csv
import time
from github import Github
from itertools import combinations

#Configuración
TOKEN = os.environ.get("GITHUB_TOKEN", "TU_TOKEN_DE_GITHUB")
NODO_LIMITE = 600        #Nodos totales que explorará el algoritmo
REPO_SEMILLA = "pallets/flask" #repositorio de partida

#Cadenas para evitar que el algoritmo recoja los menos bots posibles
PALABRAS_BOT = ['[bot]', '-bot', 'dependabot', 'greenkeeper', 'renovate']

#Esta función compara el nombre de usuario y mira si el nombre contiene algunas de las palabras para identificar que es un bot
def es_bot(nombre):
    nombre = nombre.lower()
    for palabra in PALABRAS_BOT:
        if palabra in nombre:
            return True
    return False

#Esta función es para intentar de alguna manera que si la compañía está escrita con las mismas letras pero varían en alguna mayúscula o minúscula que el programa detecte que es la misma compañia
def limpiar_empresa(empresa):
    if not empresa:
        return "Unknown"
    return empresa.replace("@", "").strip().upper()


g = Github(TOKEN) #Nos conectamos a github


nodos_encontrados = {} #Aquí almacenaremos los nodos
aristas_encontradas = {} #Aquí almacenaremos las aristas
cola_repos = [REPO_SEMILLA] #Esta es la cola donde guardaremos los repositorios a explorar,al ser búsqueda en anchura será una cola FIFO
repos_visitados = set() #Los repositorios visitados se guardan en un set para que al comprobar si el repositorio a explorar ya ha sido visitado sea lo más rápido posible

print(f"--- INICIANDO CRAWLER (Objetivo: {NODO_LIMITE} nodos) ---")

#Preparamos archivo de nodos e insertamos las columnas que vamos a rellenar
archivo_nodos = open('nodes.csv', 'w', newline='', encoding='utf-8')
writer_nodos = csv.writer(archivo_nodos)
writer_nodos.writerow(['Id', 'Label', 'Followers', 'Company', 'Public_Repos']) 

try:
    #Mientras que hayamos encontrado menos nodos que el límite y aún haya repositorios por explorar en la cola
    while len(nodos_encontrados) < NODO_LIMITE and len(cola_repos) > 0:
        nombre_repo_actual = cola_repos.pop(0)
        #Comprobamos si el repositorio actual ya lo hemos visitado para explorarlo o no
        if nombre_repo_actual in repos_visitados:
            continue

        try:
            repo = g.get_repo(nombre_repo_actual)
            repos_visitados.add(nombre_repo_actual)
            print(f"Repo: {nombre_repo_actual} | Nodos capturados: {len(nodos_encontrados)}")
            
            #Exploramos 30 usuarios por repositorio
            contribuidores = repo.get_contributors()[:30] 
            lista_humanos_repo = [] #Aquí guardamos los usuarios no bots que encontramos en el repositorio actual

            for usuario in contribuidores:
                login = usuario.login
                
                #Comprobamos si es un bot
                if es_bot(login):
                    continue

                lista_humanos_repo.append(login)
                
                #Guardamos el nodo si no lo habíamos encontrado antes
                if login not in nodos_encontrados:
                    try:
                        followers = usuario.followers
                        public_repos = usuario.public_repos
                        company = limpiar_empresa(usuario.company)
                        
                        #Guardamos en CSV
                        writer_nodos.writerow([login, login, followers, company, public_repos])
                        nodos_encontrados[login] = login
                        print(f"+ {login} (Empresa: {company})")

                        #Añadimos sus cuatro repositorios mejor valorados a la cola,la cola no puede superar 100 repositorios
                        if len(cola_repos) < 100: 
                            sus_repos = usuario.get_repos(sort="stars", direction="desc")[:4]
                            for r in sus_repos:
                                if r.full_name not in repos_visitados:
                                    cola_repos.append(r.full_name)
                    except Exception as e:
                        print(f"Error leyendo atributos de {login}: {e}")
                        continue
                
                #Si llegamos al límite dentro del bucle, paramos
                if len(nodos_encontrados) >= NODO_LIMITE:
                    break

            #Creamos las aristas
            for u1, u2 in combinations(lista_humanos_repo, 2):
                origen, destino = sorted([u1, u2])
                clave = (origen, destino)
                
                if clave in aristas_encontradas:
                    aristas_encontradas[clave] += 1 
                else:
                    aristas_encontradas[clave] = 1 

            time.sleep(1.5) #Dejamos pasar un tiempo

        except Exception as e:
            print(f"Error repo {nombre_repo_actual}: {e}")
            continue

    #Guardamos Aristas al final
    with open('edges.csv', 'w', newline='', encoding='utf-8') as f:
        writer = csv.writer(f)
        writer.writerow(['Source', 'Target', 'Weight'])
        for (src, tgt), peso in aristas_encontradas.items():
            writer.writerow([src, tgt, peso])

    print(f"\n Se han guardado {len(nodos_encontrados)} nodos.")
    print("Archivos generados: 'nodes.csv' y 'edges.csv'")

except KeyboardInterrupt:
    print("\n Parada manual. Cerrando archivos...")
finally:
    archivo_nodos.close()