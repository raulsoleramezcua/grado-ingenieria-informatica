import java.util.ArrayList;
import java.util.Random;

public class AlgBusquedaTabu_Clase03_Grupo07 {

    /**
     * @brief Ejecuta el algoritmo de búsqueda tabú para encontrar la mejor solución al problema del viajante.
     * @param iteraciones Número de iteraciones que realizará el algoritmo.
     * @param matriz Matriz de distancias entre ciudades.
     * @param dimension Número total de ciudades.
     * @param soluActual Solución inicial que contiene el recorrido de las ciudades.
     * @param tamInicialEntorno Tamaño inicial del entorno a explorar.
     * @param frecuencia Frecuencia con la que se reduce el tamaño del vecindario.
     * @param reduccion Tasa de reducción del entorno de búsqueda.
     * @param utils Objeto de utilidades que contiene métodos auxiliares como cálculos de distancias.
     * @param random Objeto Random para generar posiciones aleatorias.
     * @param empeoramiento Umbral que determina cuántas iteraciones consecutivas sin mejora son permitidas.
     * @param tenencia Tamaño de la lista tabú.
     * @param oscilacion Probabilidad de reinicializar la solución cuando hay estancamiento.
     * @param contenido StringBuilder donde se almacena información del proceso (log).
     * @return La mejor solución encontrada durante la búsqueda.
     */
    public ArrayList<Integer> AlgBusquedaTabu(int iteraciones, double[][] matriz, int dimension, ArrayList<Integer> soluActual, float tamInicialEntorno,
                                              float frecuencia, float reduccion, Utilidades utils, Random random,
                                              float empeoramiento, int tenencia, float oscilacion,StringBuilder contenido) {
        //Inicializacion de variables
        ArrayList<Integer> actual = new ArrayList<>();
        ArrayList<Integer> mejorVecino = new ArrayList<>();
        ArrayList<Integer> mejorGlobal = actual;
        double distanciasoluActual = utils.calcularDistanciaTotal(soluActual, matriz);
        double mejorDistanciaGlobal = distanciasoluActual;
        double mejorDistanciaVecino;
        double distanciaMejorMomentoAnterior = distanciasoluActual;
        float entorno = iteraciones * tamInicialEntorno;
        float vecindario = iteraciones * frecuencia;
        float estancamiento = iteraciones * empeoramiento;

        ArrayList<Pair> listaTabu = new ArrayList<>(tenencia); // Lista para movimientos Tabú
        int[][] matrizMemorias = new int[dimension][dimension];//Matriz MLP
        int pos1temp = 0, pos2temp = 0, ciudad1temp = 0, ciudad2temp = 0;

        //Inicializamos matriz de memorias
        for (int i = 0; i < dimension; i++) {
            for (int j = 0; j < dimension; j++) {
                matrizMemorias[i][j] = 0;
            }
        }
        int numEmp = 0;
        int i = 0;
        Pair movimiento=new Pair(0,0,0,0);
        while (i < iteraciones) {
            mejorDistanciaVecino = Double.MAX_VALUE;
            //Buscamos en el vecindario
            for (int j = 0; j < entorno; j++) {
                //Generamos las posiciones aleatorias para factorizar
                int pos1, pos2;
                do {
                    pos1 = random.nextInt(dimension);
                    pos2 = random.nextInt(dimension);
                } while (pos1 == pos2);
                //Creamos un par,donde insertaremos los datos ordenados,por ejemplo,(ciudad1,ciudad2,pos1,pos2)para no tener que comprobar duplicados
                movimiento = new Pair(soluActual.get(pos1), soluActual.get(pos2), pos1, pos2);
                if(movimiento.getCiudad1()>movimiento.getCiudad2()){
                    movimiento.swapC();
                }
                if(movimiento.getPosicion1()>movimiento.getPosicion2()){
                    movimiento.swapP();
                }
                //Comprobamos si el movimiento es Tabú
                boolean esTabu = false;
                for (Pair tabuMove : listaTabu) {
                    if (tabuMove.equals(movimiento)) {
                        esTabu = true;
                        break;
                    }
                }
                //Si no es tabu, evaluamos el vecino
                if (!esTabu) {
                    actual = new ArrayList<>(soluActual);
                    double distancia = utils.factorizar(soluActual, distanciasoluActual, pos1, pos2, matriz, dimension);
                    if (distancia < mejorDistanciaVecino) {
                        mejorDistanciaVecino = distancia;
                        utils.operador_2opt(actual, pos1, pos2);
                        mejorVecino = new ArrayList<>(actual);
                        pos1temp = pos1;
                        pos2temp = pos2;
                        ciudad1temp = actual.get(pos1);
                        ciudad2temp = actual.get(pos2);
                    }
                }
            }
            //Si la distancia factorizando mejora a la mejor distancia actual del vecindario la guardamos y realizamos el intercambio
            if (mejorDistanciaVecino < distanciasoluActual) {
                i++;
                soluActual = new ArrayList<>(mejorVecino);
                distanciasoluActual = mejorDistanciaVecino;
                if (mejorDistanciaVecino < mejorDistanciaGlobal) {//Ya que el mejor vecino a mejorado a la solucion actual,comprobamos si tambien mejora la global
                    mejorDistanciaGlobal = distanciasoluActual;
                    mejorGlobal = new ArrayList<>(actual);
                }
                if (distanciasoluActual < distanciaMejorMomentoAnterior) {//Si la solucion actual mejora a la solucion del mejor momento anterior nos la quedamos como mejor solucion del momento anterior
                    numEmp = 0;
                    distanciaMejorMomentoAnterior = distanciasoluActual;
                } else {
                    numEmp++;//Si no mejora contamos empeoramientoa
                }
            } else {//Nos lo quedamos de todas formas
                i++;
                numEmp++;
                soluActual = new ArrayList<>(mejorVecino);
                distanciasoluActual = mejorDistanciaVecino;
            }
            //Actualizamos MLP
            int ciudad1,ciudad2;
            for (int x = 0; x < dimension - 1; x++) {
                ciudad1 = soluActual.get(x);
                ciudad2 = soluActual.get(x + 1);
                matrizMemorias[ciudad1][ciudad2]++;
                matrizMemorias[ciudad2][ciudad1]++;
            }

            ciudad1 = soluActual.get(dimension - 1);
            ciudad2 = soluActual.get(0);
            matrizMemorias[ciudad1][ciudad2]++;
            matrizMemorias[ciudad2][ciudad1]++;
            //Insertamos en la MCP el movimiento
            Pair p=new Pair(ciudad1temp,ciudad2temp,pos1temp,pos2temp);
            if(movimiento.getCiudad1()>movimiento.getCiudad2()){
                movimiento.swapC();
            }
            if(movimiento.getPosicion1()>movimiento.getPosicion2()){
                movimiento.swapP();
            }
            //Actualizamos la MCP
            listaTabu.add(p);
            if (listaTabu.size() == tenencia) {
                listaTabu.remove(0); // Elimina el movimiento más antiguo
            }
            // Si se alcanza el estancamiento, reinicializamos con oscilación estratégica
            if (numEmp >= estancamiento) {
                contenido.append("Estancamiento en la iteracion: "+i+"!!!!"+"\n");
                numEmp = 0;
                int aleatorio = random.nextInt(100) + 1;
                if (aleatorio <= oscilacion * 100) {
                    soluActual = utils.menosVisitados(matrizMemorias, soluActual, dimension, random,contenido);
                    distanciasoluActual = utils.calcularDistanciaTotal(soluActual, matriz);
                } else {
                    soluActual = utils.masVisitados(matrizMemorias, soluActual, dimension, random,contenido);
                    distanciasoluActual = utils.calcularDistanciaTotal(soluActual, matriz);
                }
                distanciaMejorMomentoAnterior = distanciasoluActual;
                if (distanciasoluActual < mejorDistanciaGlobal) {
                    mejorDistanciaGlobal = distanciasoluActual;
                    mejorGlobal = new ArrayList<>(soluActual);
                }
                listaTabu.clear(); // Limpiar la lista Tabú
            }

            //Reducir el tamaño del vecindario después de cierto número de iteraciones
            if (i % vecindario == 0) {
                entorno = entorno * (1 - reduccion);
            }
            contenido.append("Soluciones en la iteracion: "+i+"\n");
            contenido.append("Sol actual: "+distanciasoluActual+"\n");
            contenido.append("Mejor vecino: "+mejorDistanciaVecino+"\n");
            contenido.append("Sol global: "+mejorDistanciaGlobal+"\n");
            contenido.append("\n");
        }
        //Devuelve la mejor ruta encontrada
        contenido.append("=============================================================================================="+"\n");
        contenido.append("Mejor solucion encontrada: "+mejorDistanciaGlobal+"\n");
        return mejorGlobal;
    }
}