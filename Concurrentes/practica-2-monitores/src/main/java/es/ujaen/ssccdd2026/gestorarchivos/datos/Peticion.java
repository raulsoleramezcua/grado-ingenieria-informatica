package es.ujaen.ssccdd2026.gestorarchivos.datos;

import es.ujaen.ssccdd2026.gestorarchivos.Constantes;

import java.util.Arrays;
import java.util.StringJoiner;

/**
 * Petición inmutable que un proceso deposita en el monitor y que el
 * Gestor de Archivos recoge mediante {@code obtenerPeticion()}.
 *
 * <p>Cada petición transporta tres datos:</p>
 * <ol>
 *   <li>El <strong>identificador del proceso</strong> que la origina.</li>
 *   <li>El <strong>tipo de petición</strong>
 *       ({@link Constantes.TipoPeticion}), que indica al Gestor qué
 *       evaluación debe realizar.</li>
 *   <li>Un <strong>vector de datos</strong> cuya semántica depende
 *       del tipo:
 *       <ul>
 *         <li>Para {@link Constantes.TipoPeticion#REGISTRO}: el
 *             vector de máximos declarados por el proceso.</li>
 *         <li>Para {@link Constantes.TipoPeticion#SOLICITUD_RECURSOS}:
 *             el vector de accesos adicionales solicitados.</li>
 *       </ul>
 *   </li>
 * </ol>
 *
 * <p>Al ser un {@code record}, todos los componentes son inmutables.
 * El constructor canónico realiza copias defensivas del vector de
 * datos y valida los parámetros de entrada, por lo que la instancia
 * resultante es segura para su uso concurrente sin sincronización
 * adicional.</p>
 *
 * <p><strong>Uso típico desde el monitor:</strong></p>
 * <pre>{@code
 * // El proceso deposita una petición de registro
 * Peticion pet = Peticion.deRegistro(idProceso, maximos);
 * colaPeticiones.add(pet);
 *
 * // El Gestor recoge la petición
 * Peticion pet = colaPeticiones.poll();
 * switch (pet.tipo()) {
 *     case REGISTRO          -> evaluarAdmision(pet);
 *     case SOLICITUD_RECURSOS -> evaluarSolicitud(pet);
 * }
 * }</pre>
 *
 * <p><strong>Métodos factoría con nombres semánticos:</strong></p>
 * <pre>{@code
 * // Petición de registro con vector de máximos
 * Peticion reg = Peticion.deRegistro(0, new int[]{7, 5, 3});
 *
 * // Petición de solicitud de recursos
 * Peticion sol = Peticion.deSolicitud(2, new int[]{1, 0, 2});
 * }</pre>
 *
 * @param proceso identificador del proceso que origina la petición
 *                (entero no negativo)
 * @param tipo    tipo de petición ({@link Constantes.TipoPeticion})
 * @param datos   vector de datos asociado (máximos o solicitud);
 *                se almacena una copia defensiva
 */
public record Peticion(int proceso, Constantes.TipoPeticion tipo, int[] datos) {

    /**
     * Constructor canónico con validación y copia defensiva.
     *
     * @param proceso identificador del proceso (no negativo)
     * @param tipo    tipo de petición (no nulo)
     * @param datos   vector de datos (no nulo, sin componentes negativos)
     * @throws IllegalArgumentException si {@code proceso} es negativo,
     *         {@code tipo} es nulo, {@code datos} es nulo o vacío,
     *         o algún componente de {@code datos} es negativo
     */
    public Peticion {
        if (proceso < 0) {
            throw new IllegalArgumentException(
                "El identificador de proceso no puede ser negativo: " + proceso);
        }
        if (tipo == null) {
            throw new IllegalArgumentException(
                "El tipo de petición no puede ser nulo");
        }
        if (datos == null || datos.length == 0) {
            throw new IllegalArgumentException(
                "El vector de datos no puede ser nulo ni vacío");
        }
        for (int i = 0; i < datos.length; i++) {
            if (datos[i] < 0) {
                throw new IllegalArgumentException(
                    "El componente datos[" + i + "] no puede ser negativo: "
                    + datos[i]);
            }
        }
        // Copia defensiva: el record almacena su propia copia,
        // aislándose de modificaciones externas al array original.
        datos = Arrays.copyOf(datos, datos.length);
    }

    /**
     * Devuelve una copia defensiva del vector de datos.
     *
     * <p>Sobrescribe el accesor generado automáticamente por el
     * record para garantizar la inmutabilidad: el código externo
     * nunca obtiene una referencia al array interno.</p>
     *
     * @return copia del vector de datos
     */
    @Override
    public int[] datos() {
        return Arrays.copyOf(datos, datos.length);
    }

    // ---------------------------------------------------------------
    // Métodos factoría con nombres semánticos
    // ---------------------------------------------------------------

    /**
     * Crea una petición de registro.
     *
     * <p>Se utiliza cuando un proceso solicita registrarse en el
     * sistema declarando su vector de máximos. Equivale a invocar
     * el constructor con
     * {@link Constantes.TipoPeticion#REGISTRO}.</p>
     *
     * @param proceso identificador del proceso (no negativo)
     * @param maximos vector de máximos declarados por el proceso
     *                (no nulo, sin componentes negativos)
     * @return nueva petición de tipo {@code REGISTRO}
     * @throws IllegalArgumentException si los parámetros son
     *         inválidos (véase el constructor)
     */
    public static Peticion deRegistro(int proceso, int[] maximos) {
        return new Peticion(proceso, Constantes.TipoPeticion.REGISTRO, maximos);
    }

    /**
     * Crea una petición de solicitud de recursos.
     *
     * <p>Se utiliza cuando un proceso solicita accesos adicionales
     * a secciones del archivo durante su fase de trabajo. Equivale
     * a invocar el constructor con
     * {@link Constantes.TipoPeticion#SOLICITUD_RECURSOS}.</p>
     *
     * @param proceso   identificador del proceso (no negativo)
     * @param solicitud vector de accesos adicionales solicitados
     *                  (no nulo, sin componentes negativos)
     * @return nueva petición de tipo {@code SOLICITUD_RECURSOS}
     * @throws IllegalArgumentException si los parámetros son
     *         inválidos (véase el constructor)
     */
    public static Peticion deSolicitud(int proceso, int[] solicitud) {
        return new Peticion(proceso, Constantes.TipoPeticion.SOLICITUD_RECURSOS, solicitud);
    }

    // ---------------------------------------------------------------
    // Representación textual del vector de datos
    // ---------------------------------------------------------------

    /**
     * Devuelve la representación textual del vector de datos en el
     * formato normalizado de los eventos: {@code "{1,0,2}"}.
     *
     * <p>Este método facilita la construcción de los eventos de
     * registro. En lugar de formatear el array manualmente, el
     * alumno puede escribir:</p>
     * <pre>{@code
     * eventos.add(
     *     EventoProceso.SOLICITUD.registrar(pet.proceso(), pet.datosComoTexto())
     * );
     * // Resultado: "[PROCESO-0] SOLICITUD: solicitud={1,0,2}"
     * }</pre>
     *
     * @return representación textual del vector, por ejemplo
     *         {@code "{7,5,3}"}
     */
    public String datosComoTexto() {
        var sj = new StringJoiner(",", "{", "}");
        for (int valor : datos) {
            sj.add(Integer.toString(valor));
        }
        return sj.toString();
    }

    // ---------------------------------------------------------------
    // equals, hashCode, toString
    // ---------------------------------------------------------------

    /**
     * Compara esta petición con otra por valor, incluyendo el
     * contenido del vector de datos (no la referencia).
     *
     * <p>Sobrescribe la implementación generada por el record,
     * que compara arrays por referencia, para proporcionar
     * igualdad estructural completa.</p>
     */
    @Override
    public boolean equals(Object obj) {
        boolean resultado = false;
        if (this == obj) {
            resultado = true;
        } else if (obj instanceof Peticion otra) {
            resultado = this.proceso == otra.proceso
                     && this.tipo == otra.tipo
                     && Arrays.equals(this.datos, otra.datos);
        }
        return resultado;
    }

    /**
     * Calcula el código hash basándose en el contenido del vector
     * de datos, coherente con {@link #equals(Object)}.
     */
    @Override
    public int hashCode() {
        int resultado = Integer.hashCode(proceso);
        resultado = 31 * resultado + tipo.hashCode();
        resultado = 31 * resultado + Arrays.hashCode(datos);
        return resultado;
    }

    /**
     * Devuelve una representación legible de la petición, útil
     * para depuración.
     *
     * <p>Ejemplo: {@code "Peticion[proceso=0, tipo=REGISTRO,
     * datos={7,5,3}]"}</p>
     */
    @Override
    public String toString() {
        return "Peticion[proceso=" + proceso
             + ", tipo=" + tipo
             + ", datos=" + datosComoTexto() + "]";
    }
}
