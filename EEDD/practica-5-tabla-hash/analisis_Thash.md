# Análisis de tablas de dispersión

* *Raúl Soler Amezcua*

## Tamaño de tabla: xx
| función | máximo de colisiones | factor de carga | promedio de colisiones |
|---------|:--------------------:|:---------------:|:----------------------:|
| fhash1  |         174          |    0.650004     |        7.17589         |
| fhash2  |          25          |    0.650004     |        0.649565        |
| fhash3  |          29          |    0.650004     |        0.966827        |
## Tamaño de tabla: yy
| función | máximo de colisiones | factor de carga | promedio de colisiones |
|---------|:--------------------:|:---------------:|:----------------------:|
| fhash1  |         136          |      0.68       |        6.91839         |
| fhash2  |          21          |      0.68       |        0.652434        |
| fhash3  |          21          |      0.68       |        1.06321         |

## Justificación de la configuración elegida
He optado por fhash2, debido a que con fhash1 se producen demasiadas colisiones y comparado con cualquiera de las otras dos no es viable.
Entre la fhash2 y fhash3 su rendimiento es muy similar,con factor de carga 0.65 la fhash2 tiene algo menos de maximas colisiones que fhash3,
pero el promedio de colisiones de fhash3 es mayor que fhash2.
Con factor de carga 0.68 fhash2 y fhash3 tienen el mismo numero maximo de colisiones,sin embargo,el promedio de colisiones de fhash3 es mayor,
por este motivo he elegido fhash2 con factor de carga 0.65,ya que tiene un promedio de colisiones un poco mas bajo que fhash2 con factor de carga 0.68

## Prueba de rendimiento frente a un mapa
Realizando la busqueda de 1000000 de Aeropuertos en la tabla hash se ha tardado 0.113 segundos.
Realizando la busqueda de 1000000 de Aeripuertos en el mapa se ha tardado 0.137 segundos.
Este tiempo varía en cada ejecución del programa,sin embargo, el tiempo que tarda la tabla hash siempre es menor que el tiempo que tarda el mapa,
normalmente los tiempos suelen ser muy similares a los proporcionados anteriormente.