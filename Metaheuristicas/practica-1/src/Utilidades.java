import java.util.ArrayList;
import java.util.Random;

public class Utilidades {
    public Utilidades() {}

    /**
     * @brief Calcula la distancia total de una ruta en función de una matriz de distancias.
     * @param ruta Lista de índices de ciudades que representan una ruta.
     * @param matriz Matriz de distancias entre ciudades.
     * @return double La distancia total recorrida en la ruta.
     */
    public double calcularDistanciaTotal(ArrayList<Integer> ruta, double[][] matriz) {
        double distanciaTotal=0.0;
        for (int i=0; i<ruta.size()-1;i++) {
            int ciudadA=ruta.get(i);
            int ciudadB=ruta.get(i+1);
            distanciaTotal+=matriz[ciudadA][ciudadB];
        }
        distanciaTotal+=matriz[ruta.size()-1][ruta.get(0)];
        return distanciaTotal;
    }

    /**
     * @brief Calcula el coste total de la ruta tras un intercambio de dos ciudades utilizando el operador 2-opt.
     * @param ruta Lista de índices que representan el orden de visita de las ciudades.
     * @param distanciaTotal La distancia total de la ruta actual antes del intercambio.
     * @param pos1 Índice de la primera ciudad a intercambiar.
     * @param pos2 Índice de la segunda ciudad a intercambiar.
     * @param matriz Matriz de distancias entre las ciudades.
     * @param dimension Número total de ciudades en la ruta.
     * @return double El coste (distancia) total de la ruta tras aplicar el intercambio 2-opt entre las ciudades en `pos1` y `pos2`.
     */
    public double factorizar(ArrayList<Integer> ruta, double distanciaTotal, int pos1, int pos2, double[][] matriz, int dimension) {
        double coste = distanciaTotal;

        if (pos1 > pos2) {
            int aux = pos1;
            pos1 = pos2;
            pos2 = aux;
        }

        //Eliminamos arcos de las antiguas posiciones
        if (pos1 == 0) {  //Caso especial para la primera ciudad
            coste -= matriz[ruta.get(pos1)][ruta.get(dimension - 1)] + matriz[ruta.get(pos1)][ruta.get(pos1 + 1)];
        } else {
            coste -= matriz[ruta.get(pos1)][ruta.get(pos1 - 1)] + matriz[ruta.get(pos1)][ruta.get(pos1 + 1)];
        }

        if (pos2 == dimension - 1) {  //Caso especial para la última ciudad
            coste -= matriz[ruta.get(pos2)][ruta.get(pos2 - 1)] + matriz[ruta.get(pos2)][ruta.get(0)];
        } else {
            coste -= matriz[ruta.get(pos2)][ruta.get(pos2 - 1)] + matriz[ruta.get(pos2)][ruta.get(pos2 + 1)];
        }

        //Añadimos nuevos arcos tras el intercambio
        if (pos1 == 0) {  //Caso especial para la primera ciudad
            coste += matriz[ruta.get(pos2)][ruta.get(dimension - 1)] + matriz[ruta.get(pos2)][ruta.get(pos1 + 1)];
        } else {
            coste += matriz[ruta.get(pos2)][ruta.get(pos1 - 1)] + matriz[ruta.get(pos2)][ruta.get(pos1 + 1)];
        }

        if (pos2 == dimension - 1) {  //Caso especial para la última ciudad
            coste += matriz[ruta.get(pos1)][ruta.get(pos2 - 1)] + matriz[ruta.get(pos1)][ruta.get(0)];
        } else {
            coste += matriz[ruta.get(pos1)][ruta.get(pos2 - 1)] + matriz[ruta.get(pos1)][ruta.get(pos2 + 1)];
        }

        //Caso especial de ciudades contiguas
        if (Math.abs(pos1 - pos2) == 1) {
            coste += 2 * matriz[ruta.get(pos1)][ruta.get(pos2)];
        }

        return coste;
    }

    /**
     * @brief Realiza un intercambio 2-opt entre dos ciudades en una ruta.
     * @param ruta Lista de índices que representan el orden de visita de las ciudades.
     * @param pos1 Índice de la primera ciudad a intercambiar.
     * @param pos2 Índice de la segunda ciudad a intercambiar.
     */
    public void operador_2opt(ArrayList<Integer> ruta, int pos1, int pos2) {
        int temp=ruta.get(pos1);
        ruta.set(pos1,ruta.get(pos2));
        ruta.set(pos2,temp);
    }

    /**
     * @brief Genera una solución inicial intensificando la búsqueda, eligiendo las ciudades más visitadas.
     * @param matrizMemorias Matriz de memoria que registra las visitas entre ciudades.
     * @param ruta Solución actual de la ruta, que se vacía y se rellena.
     * @param dimension Número total de ciudades.
     * @param random Objeto Random para seleccionar una ciudad inicial aleatoria.
     * @param contenido StringBuilder donde se almacena información del proceso (log).
     *
     * @return La nueva solución inicial intensificada.
     */
    public ArrayList<Integer> masVisitados(int[][] matrizMemorias, ArrayList<Integer> ruta, int dimension, Random random, StringBuilder contenido) {
        contenido.append("Reinicio intensificando"+"\n\n");
        ruta.clear();
        ArrayList<Boolean> marcaje = new ArrayList<>();

        //Inicializa marcaje con 'false' para cada ciudad
        for (int i = 0; i < dimension; i++) {
            marcaje.add(false);
        }

        //La primera ciudad se elige aleatoria
        int c = random.nextInt(dimension);
        ruta.add(c);
        marcaje.set(c, true);

        //Para las ciudades restantes, elige la más visitada junto a la anterior
        for (int k = 1; k <= dimension - 1; k++) {
            long mayor = Long.MIN_VALUE;
            for (int i = 0; i < dimension; i++) {
                if (!marcaje.get(i) && matrizMemorias[ruta.get(k - 1)][i] > mayor) {
                    mayor = matrizMemorias[ruta.get(k - 1)][i];
                    c = i;
                }
            }
            ruta.add(k, c);
            marcaje.set(c, true);
        }
        return ruta;
    }

    /**
     * @brief Genera una solución inicial diversificando la búsqueda, eligiendo las ciudades menos visitadas.
     * @param matrizMemorias Matriz de memoria que registra las visitas entre ciudades.
     * @param ruta Solución actual de la ruta, que se vacía y se rellena.
     * @param dimension Número total de ciudades.
     * @param random Objeto Random para seleccionar una ciudad inicial aleatoria.
     * @param contenido StringBuilder donde se almacena información del proceso (log).
     *
     * @return La nueva solución inicial diversificada.
     */
    public ArrayList<Integer> menosVisitados(int[][] matrizMemorias, ArrayList<Integer> ruta, int dimension, Random random,StringBuilder contenido) {
        contenido.append("Reinicio diversificando"+"\n\n");
        ruta.clear();
        ArrayList<Boolean> marcaje = new ArrayList<>();

        //Inicializa marcaje con 'false' para cada ciudad
        for (int i = 0; i < dimension; i++) {
            marcaje.add(false);
        }

        //La primera ciudad se elige aleatoria
        int c = random.nextInt(dimension);
        ruta.add(c);
        marcaje.set(c, true);

        //Para las ciudades restantes, elige la menos visitada junto a la anterior
        for (int k = 1; k <= dimension - 1; k++) {
            long menor = Long.MAX_VALUE;
            for (int i = 0; i < dimension; i++) {
                if (!marcaje.get(i) && matrizMemorias[ruta.get(k - 1)][i] < menor) {
                    menor = matrizMemorias[ruta.get(k - 1)][i];
                    c = i;
                }
            }
            ruta.add(k, c);
            marcaje.set(c, true);
        }
        return ruta;
    }

}
