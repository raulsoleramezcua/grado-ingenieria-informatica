import pandas as pd
import matplotlib.pyplot as plt
import numpy as np
from scipy import stats

# Cargamos el archivo que generasteis en el Punto 1
print("Cargando datos...")
df = pd.read_csv('NASA_Total_Procesado.csv')

# ==========================================
# 2.1 DURACIÓN DE LA SESIÓN
# ==========================================
print("\n--- 2.1 DURACIÓN DE LA SESIÓN ---")

# Agrupamos por ID_Sesion para calcular el inicio, fin y el número de páginas visitadas
sesiones = df.groupby('ID_Sesion').agg(
    Inicio=('Timestamp_Segundos', 'min'),
    Fin=('Timestamp_Segundos', 'max'),
    Num_Paginas=('Página', 'count')
).reset_index()

# La duración total es la diferencia entre el último clic y el primero
sesiones['Duracion_Total'] = sesiones['Fin'] - sesiones['Inicio']

# 1. Sesiones de una única visita
sesiones_unica_visita = sesiones[sesiones['Num_Paginas'] == 1]
print(f"Sesiones con 1 sola visita: {len(sesiones_unica_visita)}")
# Evidencia empírica: Su duración calculada es 0 porque Inicio y Fin son el mismo timestamp. 

# 2. Restringirnos a > 1 visita
sesiones_validas = sesiones[sesiones['Num_Paginas'] > 1].copy()
print(f"Sesiones con > 1 visita: {len(sesiones_validas)}")

# 3. Resumen estadístico
print("\nResumen estadístico de la duración de la sesión (en segundos):")
stats_duracion = sesiones_validas['Duracion_Total'].describe()
stats_duracion['mode'] = sesiones_validas['Duracion_Total'].mode()[0] # Añadimos la moda
print(stats_duracion)

# Histograma de duración de sesión
# Nota: Omitimos valores extremadamente altos (ej. > 2000s) para poder ver la gráfica, como sugiere el guion.
umbral_visualizacion = 2000
sesiones_filtradas_grafica = sesiones_validas[sesiones_validas['Duracion_Total'] <= umbral_visualizacion]

plt.figure(figsize=(10, 6))
plt.hist(sesiones_filtradas_grafica['Duracion_Total'], bins=50, color='skyblue', edgecolor='black')
plt.title('Histograma: Duración de la Sesión (>1 visita, omitiendo outliers)')
plt.xlabel('Duración (segundos)')
plt.ylabel('Frecuencia')
plt.show()

# ==========================================
# 2.2 TIEMPO MEDIO POR PÁGINA
# ==========================================
print("\n--- 2.2 TIEMPO MEDIO POR PÁGINA ---")

# 1. Calcular tiempo medio por página
# Fórmula: Duración Total / (Número de páginas - 1)
# Restamos 1 porque no sabemos cuánto tiempo pasa el usuario en la ÚLTIMA página antes de cerrar el navegador.
sesiones_validas['Tiempo_Medio_Pagina'] = sesiones_validas['Duracion_Total'] / (sesiones_validas['Num_Paginas'] - 1)

# 2. Resumen estadístico e histograma
print("\nResumen estadístico del tiempo medio por página (en segundos):")
stats_tiempo_medio = sesiones_validas['Tiempo_Medio_Pagina'].describe()
stats_tiempo_medio['mode'] = sesiones_validas['Tiempo_Medio_Pagina'].mode()[0]
print(stats_tiempo_medio)

# Histograma de tiempo medio
plt.figure(figsize=(10, 6))
plt.hist(sesiones_validas[sesiones_validas['Tiempo_Medio_Pagina'] <= 500]['Tiempo_Medio_Pagina'], bins=50, color='lightgreen', edgecolor='black')
plt.title('Histograma: Tiempo Medio por Página (omitiendo valores > 500s)')
plt.xlabel('Tiempo Medio (segundos)')
plt.ylabel('Frecuencia')
plt.show()

# ==========================================
# 2.3 ELIMINAR COMPORTAMIENTO AUTOMÁTICO
# ==========================================
print("\n--- 2.3 ELIMINAR COMPORTAMIENTO AUTOMÁTICO ---")

# 1. Hacer una tabla con las 20 sesiones con menor tiempo medio por página
top_20_rapidas = sesiones_validas.nsmallest(20, 'Tiempo_Medio_Pagina')
print("Las 20 sesiones con menor tiempo medio por página:")
print(top_20_rapidas[['ID_Sesion', 'Num_Paginas', 'Duracion_Total', 'Tiempo_Medio_Pagina']])

# 2. Identificar y eliminar sesiones con tiempo medio < 0.5 segundos
umbral_bot = 0.5
sesiones_bots = sesiones_validas[sesiones_validas['Tiempo_Medio_Pagina'] < umbral_bot]
print(f"\nSesiones sospechosas de ser bots (< {umbral_bot}s por página): {len(sesiones_bots)}")

# Filtramos el DataFrame para quedarnos solo con los humanos
sesiones_humanas_reales = sesiones_validas[sesiones_validas['Tiempo_Medio_Pagina'] >= umbral_bot].copy()

# Guardamos los IDs de las sesiones válidas para filtrar también el dataset original si hace falta luego
ids_validos = sesiones_humanas_reales['ID_Sesion'].unique()
df_final_humanos = df[df['ID_Sesion'].isin(ids_validos)].copy()

print(f"Sesiones finales limpias de bots: {len(sesiones_humanas_reales)}")

# 3. Actualizar los histogramas (Opcional en código, pero el guion lo menciona)
# Aquí podríais volver a generar los plt.hist() usando el dataset 'sesiones_humanas_reales' 
# para ver si la curva cambia al quitar los bots ultra-rápidos de la izquierda del todo.


# ==========================================
# 2.4 PÁGINAS VISITADAS
# ==========================================
print("\n--- 2.4 PÁGINAS VISITADAS ---")

# 1. Resumen estadístico
print("Resumen estadístico de páginas visitadas por sesión (solo >1 visita y humanos):")
stats_paginas = sesiones_humanas_reales['Num_Paginas'].describe()
stats_paginas['mode'] = sesiones_humanas_reales['Num_Paginas'].mode()[0]
print(stats_paginas)

# 2. Histograma del número de visitas
# Recortamos en 50 para que la gráfica no se deforme con los outliers extremos
plt.figure(figsize=(10, 6))
plt.hist(sesiones_humanas_reales[sesiones_humanas_reales['Num_Paginas'] <= 50]['Num_Paginas'], 
         bins=50, color='coral', edgecolor='black')
plt.title('Histograma: Número de Páginas Visitadas por Sesión (omitiendo valores > 50)')
plt.xlabel('Número de páginas')
plt.ylabel('Frecuencia')
plt.show()

# ==========================================
# 2.5 RELACIÓN ENTRE VISITAS Y DURACIÓN (Regresión Lineal)
# ==========================================
print("\n--- 2.5 RELACIÓN ENTRE VISITAS Y DURACIÓN ---")

# Extraemos las variables para nuestro modelo
# X = Número de páginas (variable independiente)
# Y = Duración total (variable dependiente)
x = sesiones_humanas_reales['Num_Paginas']
y = sesiones_humanas_reales['Duracion_Total']

# Calculamos la regresión lineal simple usando scipy
slope, intercept, r_value, p_value, std_err = stats.linregress(x, y)

print(f"Ecuación de la regresión: Y = {slope:.2f} * X + {intercept:.2f}")
print(f"Pendiente (slope): {slope:.2f} segundos/página")
print(f"Punto de corte en Y (intercept): {intercept:.2f} segundos")
print(f"Coeficiente de correlación (R): {r_value:.4f}")

# Gráfico de dispersión (Scatter Plot) con la línea de regresión superpuesta
# Para el scatter, también limitamos la visualización para ver bien la tendencia general
filtro_scatter = (sesiones_humanas_reales['Num_Paginas'] <= 50) & (sesiones_humanas_reales['Duracion_Total'] <= 3000)
x_plot = sesiones_humanas_reales[filtro_scatter]['Num_Paginas']
y_plot = sesiones_humanas_reales[filtro_scatter]['Duracion_Total']

plt.figure(figsize=(10, 6))
# 1. Dibujamos los puntos (dispersión)
plt.scatter(x_plot, y_plot, alpha=0.3, color='purple', s=10, label='Sesiones')

# 2. Dibujamos la línea de regresión estimada
# Calculamos los puntos Y teóricos para la línea roja basados en los X que estamos mostrando
linea_tendencia = slope * x_plot + intercept
plt.plot(x_plot, linea_tendencia, color='red', linewidth=2, label=f'Regresión: Y = {slope:.2f}X + {intercept:.2f}')

plt.title('Diagrama de Dispersión: Páginas vs Duración')
plt.xlabel('Número de Páginas (X)')
plt.ylabel('Duración de la Sesión en seg. (Y)')
plt.legend()
plt.show()


# ==========================================
# 2.6 DURACIÓN DE LA VISITA A LAS DOS PRIMERAS PÁGINAS
# ==========================================
print("\n--- 2.6 DURACIÓN A LAS DOS PRIMERAS PÁGINAS ---")

# Necesitamos el dataset original de humanos, ordenado por sesión y tiempo
df_humanos = df_final_humanos.sort_values(by=['ID_Sesion', 'Timestamp_Segundos']).copy()

# Numeramos las visitas dentro de cada sesión (1 para la primera página, 2 para la segunda...)
df_humanos['Num_Visita'] = df_humanos.groupby('ID_Sesion').cumcount() + 1

# Extraemos los tiempos de la visita 1, 2 y 3 para hacer las restas
# Pivoteamos la tabla para tener el timestamp de cada visita en columnas separadas
tiempos = df_humanos[df_humanos['Num_Visita'] <= 3].pivot(index='ID_Sesion', columns='Num_Visita', values='Timestamp_Segundos')

# Duración Página 1 = Tiempo Visita 2 - Tiempo Visita 1 (Requiere que la sesión tenga al menos 2 visitas)
tiempos['Duracion_Pag_1'] = tiempos[2] - tiempos[1]

# Duración Página 2 = Tiempo Visita 3 - Tiempo Visita 2 (Requiere que la sesión tenga al menos 3 visitas)
tiempos['Duracion_Pag_2'] = tiempos[3] - tiempos[2]

# 2.6.2 Calcular los estadísticos habituales
print("Estadísticos de la duración de la PRIMERA página (segundos):")
print(tiempos['Duracion_Pag_1'].dropna().describe())

print("\nEstadísticos de la duración de la SEGUNDA página (segundos):")
print(tiempos['Duracion_Pag_2'].dropna().describe())

# 2.6.1 Histograma de la primera página
plt.figure(figsize=(10, 6))
# Filtramos valores extremos (ej. > 500s) para que la gráfica sea legible
plt.hist(tiempos['Duracion_Pag_1'].dropna()[tiempos['Duracion_Pag_1'] <= 500], bins=50, color='teal', edgecolor='black')
plt.title('Histograma: Duración de la Primera Página (omitiendo > 500s)')
plt.xlabel('Duración (segundos)')
plt.ylabel('Frecuencia')
plt.show()


# ==========================================
# 2.7 DETERMINACIÓN DEL TIPO DE PÁGINA (NAVEGACIÓN VS CONTENIDO)
# ==========================================
print("\n--- 2.7 TIPO DE PÁGINA (NAVEGACIÓN VS CONTENIDO) ---")

# 2.7.1 Clasificación por extensión
# Obtenemos la extensión de las páginas de los humanos
df_humanos['Extension'] = df_humanos['Página'].str.extract(r'(\.[a-zA-Z0-9]+)(?:$|\?)')[0].str.lower()

# Clasificamos: sin extensión (NaN) = Navegación, el resto = Contenido
df_humanos['Tipo_Pagina'] = np.where(df_humanos['Extension'].isna(), 'Navegacion', 'Contenido')

# Unimos la duración calculada en el paso 2.6 con el tipo de página de la visita 1
pag1_info = df_humanos[df_humanos['Num_Visita'] == 1][['ID_Sesion', 'Tipo_Pagina']].set_index('ID_Sesion')
pag1_info['Duracion'] = tiempos['Duracion_Pag_1']

# Hacemos lo mismo para la visita 2
pag2_info = df_humanos[df_humanos['Num_Visita'] == 2][['ID_Sesion', 'Tipo_Pagina']].set_index('ID_Sesion')
pag2_info['Duracion'] = tiempos['Duracion_Pag_2']

# 2.7.2 Comparar la duración media separada por navegación vs contenido
print("\nMedia de duración de la PÁGINA 1 por tipo:")
print(pag1_info.groupby('Tipo_Pagina')['Duracion'].mean())

print("\nMedia de duración de la PÁGINA 2 por tipo:")
print(pag2_info.groupby('Tipo_Pagina')['Duracion'].mean())

# 2.7.3 Histograma normalizado con solapamiento (Usamos la Página 1 de ejemplo)
# Quitamos nulos y filtramos outliers visuales (ej. > 300s)
nav_dur = pag1_info[(pag1_info['Tipo_Pagina'] == 'Navegacion') & (pag1_info['Duracion'] <= 300)]['Duracion'].dropna()
cont_dur = pag1_info[(pag1_info['Tipo_Pagina'] == 'Contenido') & (pag1_info['Duracion'] <= 300)]['Duracion'].dropna()

plt.figure(figsize=(10, 6))
# Al usar density=True hacemos que el histograma esté normalizado, como pide el guion
plt.hist(nav_dur, bins=30, density=True, alpha=0.5, color='blue', label='Navegación (sin extensión)')
plt.hist(cont_dur, bins=30, density=True, alpha=0.5, color='orange', label='Contenido (con extensión)')
plt.title('Histograma Normalizado: Duración de la Primera Página por Tipo')
plt.xlabel('Duración (segundos)')
plt.ylabel('Densidad (Normalizada)')
plt.legend()
plt.show()


# ==========================================
# 2.8 ANÁLISIS DE DATOS
# ==========================================
print("\n" + "="*50)
print("2.8 ANÁLISIS DE DATOS")
print("="*50)

# Para este apartado, cruzamos los clics de df_final_humanos con las sesiones válidas
# Calculamos 'visitas' (sesiones únicas) y 'clics' (filas totales)

# 1. Los 20 dominios más repetidos (por visitas y clics)
dominios = df_final_humanos.groupby('Host_remoto').agg(
    Visitas=('ID_Sesion', 'nunique'),
    Clics=('ID_Sesion', 'count')
).sort_values(by='Visitas', ascending=False).head(20)
print("\n1. Top 20 dominios más repetidos:")
print(dominios)

# 2. Los 7 tipos de dominio más repetidos
# Extraemos las letras después del último punto. Ignoramos IPs (que terminan en números)
df_final_humanos['Tipo_Dominio'] = df_final_humanos['Host_remoto'].str.extract(r'\.([a-zA-Z]+)$')
tipos_dominio = df_final_humanos.dropna(subset=['Tipo_Dominio']).groupby('Tipo_Dominio').agg(
    Visitas=('ID_Sesion', 'nunique'),
    Clics=('ID_Sesion', 'count')
).sort_values(by='Visitas', ascending=False).head(7)
print("\n2. Top 7 tipos de dominio (.com, .edu, etc.):")
print(tipos_dominio)

# 3. Gráfico de barras de longitud media de las visitas en 24 horas
# CORRECCIÓN: Usamos una fecha tz-naive (sin el +00:00 al final)
fecha_referencia = pd.to_datetime('1995-01-01 00:00:00')
sesiones_humanas_reales['Hora_Inicio'] = pd.to_datetime(sesiones_humanas_reales['Inicio'], unit='s', origin=fecha_referencia).dt.hour

duracion_por_hora = sesiones_humanas_reales.groupby('Hora_Inicio')['Duracion_Total'].mean()

plt.figure(figsize=(10, 6))
duracion_por_hora.plot(kind='bar', color='mediumpurple', edgecolor='black')
plt.title('3. Longitud media de las visitas por hora del día (24h)')
plt.xlabel('Hora del día (UTC)')
plt.ylabel('Duración Media (segundos)')
plt.xticks(rotation=0)
plt.show()

# 4. Los 10 visitantes más repetidos por número de visitas
# En nuestro caso, el 'visitante' lo identifica su ID_Usuario
top_visitantes = sesiones_humanas_reales.groupby('ID_Sesion').first().reset_index()
top_visitantes = df_final_humanos.groupby('Host_remoto').agg(Visitas=('ID_Sesion', 'nunique')).sort_values(by='Visitas', ascending=False).head(10)
print("\n4. Top 10 visitantes más repetidos:")
print(top_visitantes)

# 5. Visitantes únicos por número de visitas (del 1 al 9)
visitas_por_usuario = df_final_humanos.groupby('Host_remoto')['ID_Sesion'].nunique()
visitantes_1_a_9 = visitas_por_usuario[visitas_por_usuario <= 9].value_counts().sort_index()
print("\n5. Visitantes únicos según el número de visitas que hicieron (1 a 9):")
print(visitantes_1_a_9)

# 6. Las 10 páginas más visitadas (por visitas y vistas)
top_paginas = df_final_humanos.groupby('Página').agg(
    Visitas=('ID_Sesion', 'nunique'),
    Vistas=('ID_Sesion', 'count')
).sort_values(by='Visitas', ascending=False).head(10)
print("\n6. Top 10 páginas más visitadas:")
print(top_paginas)

# 7. Los 10 directorios más visitados
# Extraemos el directorio base (todo hasta la última barra inclinada)
df_final_humanos['Directorio'] = df_final_humanos['Página'].str.extract(r'^(.*/)')
top_directorios = df_final_humanos.dropna(subset=['Directorio']).groupby('Directorio').agg(
    Visitas=('ID_Sesion', 'nunique'),
    Clics=('ID_Sesion', 'count')
).sort_values(by='Visitas', ascending=False).head(10)
print("\n7. Top 10 directorios más visitados:")
print(top_directorios)

# 8. Los 10 tipos de fichero más repetidos
# Calculamos la extensión directamente en la tabla principal para evitar el KeyError
df_final_humanos['Extension'] = df_final_humanos['Página'].str.extract(r'(\.[a-zA-Z0-9]+)(?:$|\?)')[0].str.lower()
top_ficheros = df_final_humanos.dropna(subset=['Extension']).groupby('Extension').agg(
    Accesos=('ID_Sesion', 'count')
).sort_values(by='Accesos', ascending=False).head(10)
print("\n8. Top 10 tipos de fichero más repetidos:")
print(top_ficheros)

# 9. Las 10 páginas de entrada más repetidas
# Obtenemos el primer clic de cada sesión
paginas_entrada = df_final_humanos.sort_values(by=['ID_Sesion', 'Timestamp_Segundos']).groupby('ID_Sesion').first()
top_entradas = paginas_entrada['Página'].value_counts().head(10)
print("\n9. Top 10 páginas de entrada (primera página de la sesión):")
print(top_entradas)

# 10. Las 10 páginas de salida más repetidas
# Obtenemos el último clic de cada sesión
paginas_salida = df_final_humanos.sort_values(by=['ID_Sesion', 'Timestamp_Segundos']).groupby('ID_Sesion').last()
top_salidas = paginas_salida['Página'].value_counts().head(10)
print("\n10. Top 10 páginas de salida (última página de la sesión):")
print(top_salidas)

# 11. Las 10 páginas de acceso único más visitadas
# Recuperamos del apartado 2.1 las sesiones que tenían solo 1 visita (que descartamos para las medias)
sesiones_una_visita = sesiones[sesiones['Num_Paginas'] == 1]['ID_Sesion']
paginas_acceso_unico = df[df['ID_Sesion'].isin(sesiones_una_visita)]['Página'].value_counts().head(10)
print("\n11. Top 10 páginas de acceso único (sesiones de una sola página):")
print(paginas_acceso_unico)

# 12. Tabla de duración de las visitas en minutos (0-1, 1-2...)
# Convertimos la duración total de segundos a minutos enteros (0, 1, 2...)
sesiones_humanas_reales['Minutos'] = (sesiones_humanas_reales['Duracion_Total'] / 60).astype(int)
duracion_minutos = sesiones_humanas_reales['Minutos'].value_counts().sort_index().head(15) # Mostramos los primeros 15 tramos
print("\n12. Sesiones según su duración en minutos (Muestra de los primeros tramos):")
# Formateamos la salida para que sea "De X a X+1 min"
for minuto, cantidad in duracion_minutos.items():
    print(f"De {minuto} a {minuto + 1} min: {cantidad} visitas")


# ==========================================
# EXPORTACIÓN OPCIONAL: TODAS LAS TABLAS A UN CSV
# ==========================================
archivo_resultados = 'Resultados_Tablas_2_8.csv'

print(f"\nExportando todas las tablas al archivo: {archivo_resultados} ...")

# Abrimos el archivo en modo escritura ('w') con codificación utf-8
with open(archivo_resultados, 'w', encoding='utf-8') as f:
    
    f.write("=== 1. Top 20 dominios mas repetidos ===\n")
    dominios.to_csv(f)
    f.write("\n")
    
    f.write("=== 2. Top 7 tipos de dominio ===\n")
    tipos_dominio.to_csv(f)
    f.write("\n")
    
    f.write("=== 4. Top 10 visitantes mas repetidos ===\n")
    top_visitantes.to_csv(f)
    f.write("\n")
    
    f.write("=== 5. Visitantes unicos segun el numero de visitas (1 a 9) ===\n")
    visitantes_1_a_9.to_csv(f, header=['Cantidad_Usuarios'], index_label='Num_Visitas')
    f.write("\n")
    
    f.write("=== 6. Top 10 paginas mas visitadas ===\n")
    top_paginas.to_csv(f)
    f.write("\n")
    
    f.write("=== 7. Top 10 directorios mas visitados ===\n")
    top_directorios.to_csv(f)
    f.write("\n")
    
    f.write("=== 8. Top 10 tipos de fichero mas repetidos ===\n")
    top_ficheros.to_csv(f)
    f.write("\n")
    
    f.write("=== 9. Top 10 paginas de entrada ===\n")
    top_entradas.to_csv(f, header=['Accesos'], index_label='Pagina')
    f.write("\n")
    
    f.write("=== 10. Top 10 paginas de salida ===\n")
    top_salidas.to_csv(f, header=['Accesos'], index_label='Pagina')
    f.write("\n")
    
    f.write("=== 11. Top 10 paginas de acceso unico ===\n")
    paginas_acceso_unico.to_csv(f, header=['Accesos'], index_label='Pagina')
    f.write("\n")
    
    f.write("=== 12. Sesiones segun su duracion en minutos ===\n")
    # Para esta tabla, convertimos la Serie en un DataFrame para que quede bien formateada
    df_minutos = duracion_minutos.reset_index()
    df_minutos.columns = ['Minuto_Inicial', 'Cantidad_Visitas']
    df_minutos.to_csv(f, index=False)
    f.write("\n")

print("¡Exportacion completada con exito! Ya tienes todas las tablas juntas para la memoria.")