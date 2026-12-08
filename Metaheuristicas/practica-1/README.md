# Practica1Meta24
Para el desarrollo de esta práctica, se ha optado por la implementación desde cero de uno de los algoritmos metaheurísticos propuestos,
utilizando el lenguaje de programación Java y el entorno de desarrollo integrado IntelliJ IDEA. Con el objetivo de facilitar la
experimentación y la reproducibilidad de los resultados, se ha diseñado una arquitectura modular que permite parametrizar los
experimentos a través de un archivo de configuración (config.txt). Este archivo centraliza todos los parámetros necesarios para la
ejecución de cualquiera de los tres algoritmos implementados. Los parámetros son los siguientes:

_**archivos**_: Aquí indicaremos el nombre de los archivos con los que vamos a trabajar,
_**semillas**_: Permutación de números a partir de nuestros DNIs explicado en informe,
_**algoritmos**_: Algoritmos metaheurísticos que hemos desarrollado para la ejecuciónd de la práctica,
_**k**_: es el número máximo que aplicaremos para escoger la ciudad aleatoria (es decir entre 1 y k),
_**iteraciones**_: número máximo de reitera el algoritmo,
_**tamInicialEntorno**_: entorno inicial con el que comienza el algoritmo,
_**frecuencia**_: porcentaje que determina cuando se reduce el entorno,
_**reduccion**_: porcentaje que determina cada cuanto se reduce el entorno,
_**empeoramiento**_: porcentaje que calcula el estancamiento,
_**tenencia**_: tenencia tabú,
_**oscilacion**_: oscilación estratégica,


Una vez comienza la ejecución, procedemos a leer los diferentes archivos indicados a través de unas líneas de código que extraerán de
estos archivos los datos necesarios para posteriormente guardarlos y poder usarlos en nuestro algoritmo.

Después de este procedimiento los archivos de logs quedarán guardados en la carpeta logs, donde podremos consultar las soluciones,
costes, tiempos e iteraciones.
