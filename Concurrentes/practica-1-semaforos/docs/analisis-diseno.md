# Parte I — Análisis y Diseño

## Instrucciones de trabajo

### Rama de trabajo

Todo el trabajo de esta entrega se realiza en la rama `analisis-diseno` del repositorio. Antes de empezar a trabajar, debes cambiar a esta rama desde IntelliJ.

**Cambiar de rama en IntelliJ.** En la esquina inferior derecha de la ventana de IntelliJ, haz clic sobre el nombre de la rama activa (probablemente `main`). En el desplegable que aparece, busca `analisis-diseno` bajo **Local Branches** o bajo **Remote Branches → origin/analisis-diseno**. Haz clic sobre ella y selecciona **Checkout**. A partir de ese momento, todos los cambios que hagas se registrarán en la rama `analisis-diseno`.

**Fichero a completar.** En esta rama encontrarás el fichero `solucion-analisis-diseno.md` con la plantilla que debes completar con tu solución. La plantilla ya incluye los tipos de datos abstractos y las variables compartidas del problema, así como las secciones en blanco que debes completar: semáforos, pseudocódigo y justificación.

**Commits frecuentes.** Se recomienda hacer commits con frecuencia a medida que vayas completando cada sección, en lugar de hacer un único commit al final. Esto te permite volver atrás si cometes un error y, además, deja constancia del proceso de trabajo.

### Cómo subir tu trabajo al repositorio

Cuando tengas tu solución lista (o parcialmente avanzada y quieras guardar tu progreso), sube tus cambios al repositorio del servidor siguiendo estos pasos desde IntelliJ.

1. Verifica que estás en la rama `analisis-diseno` (esquina inferior derecha).
2. Abre la ventana de commit con **Git → Commit** (o `Ctrl+K`).
3. Selecciona los ficheros modificados que quieras incluir en el commit.
4. Escribe un mensaje descriptivo, por ejemplo: *"Completada sección de semáforos con justificación"*.
5. Pulsa **Commit**.
6. Para enviar el commit a tu repositorio personal, usa **Git → Push** (o `Ctrl+Shift+K`). Verifica que el destino es `origin/analisis-diseno` y pulsa **Push**.

### Entrega en PLATEA

Además de subir tu trabajo al repositorio Git, es **obligatorio** entregar en la actividad correspondiente de PLATEA un documento PDF que contenga el enlace a tu repositorio personal en `http://suleiman.ujaen.es:8011`. Esta entrega en PLATEA es un requisito imprescindible: sin ella, la práctica no se considerará entregada aunque el repositorio contenga la solución completa.

El PDF debe incluir tu nombre completo, el enlace directo a tu repositorio, y una indicación de que la solución se encuentra en la rama `analisis-diseno`. La nomenclatura del fichero debe ser `ApellidoNombrePrac1AD.pdf`.

---

## Qué se pide

Debes resolver el problema descrito en el [README principal](../README.md) como un ejercicio de concurrencia teórico, utilizando semáforos como única herramienta de sincronización. Tu solución debe demostrar la comprensión del problema de concurrencia y la capacidad de diseñar una solución correcta antes de escribir código.

La plantilla `solucion-analisis-diseno.md` contiene cinco secciones. Las dos primeras —estructuras de datos y variables compartidas— se proporcionan ya completadas como punto de partida del análisis. Las tres restantes debes completarlas tú:

- **Semáforos.** Define cada semáforo necesario indicando su nombre, valor inicial, clasificación (exclusión mutua, señalización o control de capacidad) y propósito. La plantilla incluye las indicaciones detalladas de qué se espera para cada semáforo.

- **Pseudocódigo.** Presenta el pseudocódigo de los tres procesos del sistema (Proceso, GestorMemoria y Proceso Sistema) incluyendo todas las operaciones `wait` y `signal` sobre los semáforos definidos, distinguiendo claramente entre variables locales y variables compartidas.

- **Justificación.** Argumenta cada decisión de diseño relevante, explicando para cada semáforo por qué es imprescindible, qué ocurriría sin él, y por qué su valor inicial es el correcto.

---

## Evaluación

La calificación de esta primera parte se basa en los siguientes criterios.

### Corrección de la sincronización (40%)

Los semáforos propuestos garantizan la ausencia de condiciones de carrera, interbloqueos e inanición. Las operaciones `wait` y `signal` están correctamente ubicadas en el pseudocódigo y se aplican sobre los semáforos adecuados en cada situación. El número de semáforos es el necesario: no hay semáforos que falten (lo que provocaría errores de concurrencia) ni semáforos superfluos (lo que indicaría falta de comprensión del problema).

### Completitud del análisis (25%)

Se han identificado correctamente todas las variables compartidas y se ha analizado su patrón de acceso concurrente. El pseudocódigo cubre todos los escenarios descritos en el enunciado, incluyendo los casos excepcionales: buffer lleno, falta de marcos disponibles, proceso que alcanza el máximo de marcos permitido, posposición de peticiones, y finalización con liberación de marcos. No hay escenarios del enunciado sin cubrir en el pseudocódigo.

### Calidad de la justificación (20%)

Cada semáforo tiene una justificación clara que demuestra comprensión del problema de concurrencia que resuelve. Las justificaciones son técnicamente precisas y explican no solo qué hace el semáforo sino qué ocurriría en su ausencia (condición de carrera concreta, posible interbloqueo, violación de una restricción del enunciado). Los valores iniciales están justificados en relación con el estado inicial del sistema.

### Claridad y presentación (15%)

El documento está bien organizado, utiliza notación consistente, y el pseudocódigo es legible y no ambiguo. Los semáforos se identifican con nombres descriptivos. Se distinguen claramente las variables locales de las compartidas en el pseudocódigo. La estructura del documento sigue la plantilla proporcionada.
