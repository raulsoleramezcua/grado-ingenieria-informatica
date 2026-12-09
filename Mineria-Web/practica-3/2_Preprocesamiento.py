import pandas as pd
import numpy as np
import gzip

print("Cargando el log de Julio y Agosto juntos...")

# 1. Leemos Julio
with gzip.open('NASA_access_log_Jul95.gz', 'rt', encoding='latin-1') as f1:
    lineas_julio = f1.readlines()

# 2. Leemos Agosto
with gzip.open('NASA_access_log_Aug95.gz', 'rt', encoding='latin-1') as f2:
    lineas_agosto = f2.readlines()

# 3. Los juntamos todos en un solo DataFrame masivo
df = pd.DataFrame({'linea_bruta': lineas_julio + lineas_agosto})

# Quitamos el salto de línea oculto (\n) del final de cada texto
df['linea_bruta'] = df['linea_bruta'].str.strip()

print(f"¡Archivos unidos con éxito! Total de líneas brutas: {len(df)}")

# 2. La Expresión Regular para separar el log en sus partes
regex = r'^(\S+) (\S+) (\S+) \[(.*?)\] "(.*?)" (\d{3}) (\S+)'

print("Separando las columnas con Expresiones Regulares...")
# Extraemos las columnas principales
parsed = df['linea_bruta'].str.extract(regex)
parsed.columns = ['Host_remoto', 'Contraseña', 'Usuario', 'Fecha_Hora', 'Peticion', 'Resultado', 'Tamaño']

# 3. Separamos la "Peticion" (ej: "GET /index.html HTTP/1.0") en 3 columnas
peticion_separada = parsed['Peticion'].str.split(n=2, expand=True)

# Por si hay líneas corruptas que no tienen 3 partes, rellenamos las que falten
if peticion_separada.shape[1] < 3:
    for i in range(peticion_separada.shape[1], 3):
        peticion_separada[i] = None

parsed['Método'] = peticion_separada[0]
parsed['Página'] = peticion_separada[1]
parsed['Protocolo'] = peticion_separada[2]

parsed = parsed.drop(columns=['Peticion'])

# 4. Limpiamos el Tamaño (viene con '-' cuando es 0 bytes)
parsed['Tamaño'] = pd.to_numeric(parsed['Tamaño'], errors='coerce').fillna(0).astype(int)

# 5. EL RETO DE LAS FECHAS
print("Procesando las fechas y creando la marca de tiempo...")
parsed['Fecha_Hora'] = pd.to_datetime(parsed['Fecha_Hora'], format='%d/%b/%Y:%H:%M:%S %z', errors='coerce')

# Creamos la fecha de referencia: 1 de Enero de 1995 UTC
fecha_referencia = pd.to_datetime('1995-01-01 00:00:00+00:00')

# Calculamos los segundos transcurridos desde esa fecha
parsed['Timestamp_Segundos'] = (parsed['Fecha_Hora'] - fecha_referencia).dt.total_seconds()

# Ordenamos las columnas como pide el guion de la práctica
columnas_finales = ['Host_remoto', 'Contraseña', 'Usuario', 'Fecha_Hora', 'Timestamp_Segundos', 
                    'Método', 'Página', 'Protocolo', 'Resultado', 'Tamaño']
df_final = parsed[columnas_finales]

print("\n" + "="*50)
print("¡Listo! Aquí tienes las primeras 5 filas perfectamente ordenadas:")
print("="*50)
# Usamos print() en lugar de display() porque estamos en terminal
print(df_final.head().to_string())

print("\n" + "="*50)
print("APARTADO 1.2: FILTRADO DE DATOS (EXTENSIONES)")
print("="*50)

# 1. Extraemos la extensión de la página (buscamos un punto seguido de letras al final)
# Usamos str.lower() para que .HTML y .html cuenten como lo mismo
df_final['Extension'] = df_final['Página'].str.extract(r'(\.[a-zA-Z0-9]+)(?:$|\?)')[0].str.lower()

# Mostramos el Top 10 de extensiones más repetidas
top_10_extensiones = df_final['Extension'].value_counts().head(10)
print("Las 10 extensiones más repetidas en el servidor:")
print(top_10_extensiones)

# 2. Filtramos los datos
extensiones_validas = ['.htm', '.html', '.pdf', '.asp', '.exe', '.txt', '.doc', '.ppt', '.xls', '.xml']

# Nos quedamos con las filas que tienen una extensión válida o que NO tienen extensión (isna)
# Guardamos esto en un nuevo DataFrame limpio
df_filtrado = df_final[df_final['Extension'].isin(extensiones_validas) | df_final['Extension'].isna()].copy()

registros_originales = len(df_final)
registros_filtrados = len(df_filtrado)
eliminados = registros_originales - registros_filtrados

print("\n--- Resultados del Filtrado ---")
print(f"Registros iniciales: {registros_originales}")
print(f"Registros tras el filtro: {registros_filtrados}")
print(f"Se han eliminado {eliminados} peticiones irrelevantes (imágenes, iconos, etc.).")

print("\n" + "="*50)
print("APARTADO 1.3: DE-SPIDERING (ELIMINACIÓN DE BOTS)")
print("="*50)

# 1. Definimos palabras clave típicas de bots de los años 90
keywords_bots = ['crawler', 'spider', 'bot', 'slurp', 'yahoo', 'infoseek', 'lycos', 'webcrawler', 'alta']

# Condición 1: El Host remoto contiene alguna de las palabras clave (ignorando mayúsculas)
es_bot_por_host = df_filtrado['Host_remoto'].str.lower().str.contains('|'.join(keywords_bots), na=False)

# Condición 2: El visitante está pidiendo explícitamente el archivo "robots.txt"
es_bot_por_pagina = df_filtrado['Página'].str.lower().str.contains('robots.txt', na=False)

# Marcamos las filas que cumplen cualquiera de las dos condiciones
df_filtrado['Es_Bot'] = es_bot_por_host | es_bot_por_pagina

# Separamos los bots para hacer la tabla
bots_detectados = df_filtrado[df_filtrado['Es_Bot']]

# Hacemos una tabla con los hosts de los bots más activos
ranking_bots = bots_detectados['Host_remoto'].value_counts().head(10)

print("Top 10 Bots/Crawlers detectados y número de peticiones:")
print(ranking_bots)

# Calculamos las proporciones
total_tras_filtro_extension = len(df_filtrado)
total_bots = len(bots_detectados)
porcentaje_bots = (total_bots / total_tras_filtro_extension) * 100

print(f"\nProporción de bots: {porcentaje_bots:.2f}% ({total_bots} registros de {total_tras_filtro_extension})")

# 2. ELIMINAMOS LOS BOTS DEL DATASET PRINCIPAL
df_limpio_humanos = df_filtrado[~df_filtrado['Es_Bot']].copy()
df_limpio_humanos = df_limpio_humanos.drop(columns=['Es_Bot'])

print(f"Registros finales de visitantes humanos: {len(df_limpio_humanos)}")

print("\n" + "="*50)
print("APARTADO 1.4: IDENTIFICACIÓN DE USUARIOS")
print("="*50)

# 1. Comprobamos cuántos registros tienen un usuario real (distinto de '-')
usuarios_reales = df_limpio_humanos[df_limpio_humanos['Usuario'] != '-']
print(f"Peticiones con el campo 'Usuario' completado: {len(usuarios_reales)}")

# 3. Como no hay usuarios identificados, creamos un ID basado en el Host_remoto (IP)
# pd.factorize() asigna un número entero único (0, 1, 2...) a cada Host distinto
df_limpio_humanos['ID_Usuario'], hosts_unicos = pd.factorize(df_limpio_humanos['Host_remoto'])

# Contamos cuántos usuarios únicos tenemos en el mes de Julio
num_usuarios_unicos = len(hosts_unicos)
print(f"Se han identificado {num_usuarios_unicos} usuarios únicos distintos (basados en su IP/Host).")

print("\nMuestra de los datos con el nuevo campo 'ID_Usuario':")
print(df_limpio_humanos[['Host_remoto', 'ID_Usuario', 'Timestamp_Segundos', 'Página']].head().to_string())

print("\n" + "="*50)
print("APARTADO 1.5: IDENTIFICACIÓN DE SESIONES")
print("="*50)

# 1. Ordenamos el DataFrame por Usuario y luego por Fecha (Vital para la secuencia lógica)
df_limpio_humanos = df_limpio_humanos.sort_values(by=['ID_Usuario', 'Timestamp_Segundos'])

# 2. Calculamos la diferencia de tiempo entre una petición y la anterior (solo dentro del mismo usuario)
diferencia_tiempo = df_limpio_humanos.groupby('ID_Usuario')['Timestamp_Segundos'].diff()

# 3. Definimos el timeout: 30 minutos = 1800 segundos
umbral_timeout = 30 * 60

# 4. Una petición inicia una nueva sesión SÍ: 
#    - Es la primera petición del usuario (diff es nulo/NaN)
#    - La diferencia de tiempo con el clic anterior es mayor al umbral de 30 minutos
nueva_sesion = (diferencia_tiempo.isna()) | (diferencia_tiempo > umbral_timeout)

# 5. Generamos el 'ID_Sesion' global sumando acumulativamente los inicios de sesión (cumsum)
df_limpio_humanos['ID_Sesion'] = nueva_sesion.cumsum()

# 6. Preparamos la tabla final ordenada por sesión y marca de tiempo como pide el guion
columnas_sesion = ['ID_Sesion', 'ID_Usuario', 'Host_remoto', 'Timestamp_Segundos', 'Página']
df_sesiones = df_limpio_humanos[columnas_sesion]

num_sesiones = df_limpio_humanos['ID_Sesion'].nunique()
print(f"Se han identificado un total de {num_sesiones} sesiones distintas.")

print("\nResultados: Tabla ordenada por ID de Sesión y Marca de Tiempo (Top 10):")
print(df_sesiones.head(10).to_string())

print("\n" + "="*50)
print("GUARDANDO DATOS PRE-PROCESADOS")
print("="*50)

# Para la fase de análisis vamos a necesitar el 'Tamaño' y el 'Resultado', así que los incluimos
columnas_guardar = ['ID_Sesion', 'ID_Usuario', 'Host_remoto', 'Timestamp_Segundos', 'Método', 'Página', 'Protocolo', 'Resultado', 'Tamaño']
df_guardar = df_limpio_humanos[columnas_guardar].copy()

# Eliminamos cualquier fila residual que se haya quedado sin Timestamp por un error del log original
df_guardar = df_guardar.dropna(subset=['Timestamp_Segundos'])

# Aseguramos que los IDs sean números enteros bonitos
df_guardar['ID_Sesion'] = df_guardar['ID_Sesion'].astype(int)
df_guardar['ID_Usuario'] = df_guardar['ID_Usuario'].astype(int)

# Guardamos el resultado en un archivo CSV
archivo_salida = 'NASA_Total_Procesado.csv'
df_guardar.to_csv(archivo_salida, index=False)

print(f"¡ÉXITO! Se ha guardado el archivo '{archivo_salida}' con {len(df_guardar)} registros.")