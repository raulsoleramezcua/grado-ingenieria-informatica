import java.util.ArrayList;
import java.util.Random;
/*
    Si ya tengo la lista no necesito la triangular superior de la mtriz,meter las ciudades en orden
    implica que por ejemplo la 3,4 no volvera a entrar pero la 4,3 tampoco porque si por ejemplo siempre
    metes la pequeña primero la 4,3 pasara a 3,4 y no entrará.
    La lista tabu puedo seguirla gestionando como ahora,vacia y luego inicializarla vacia,y cuando llegue a 10 borrar
    el primer elemento,por ejemplo,despues de añadir compruebo si el tamaño es 10,y si es asi,borro la primera.
    Importante meter las ciudades ordenadas en la listaTabu para que se gestione bien esta.

 */
public class AlgBusquedaTabu {

    // Método para generar una solución inicial, eligiendo las ciudades más visitadas
    public ArrayList<Integer> masVisitados(int[][] matrizMemorias, ArrayList<Integer> ruta, int dimension, Random random) {
        ruta.clear();
        ArrayList<Boolean> marcaf = new ArrayList<>();

        // Inicializa marcaf con 'false' para cada ciudad
        for (int i = 0; i < dimension; i++) {
            marcaf.add(false);
        }

        // La primera ciudad se elige aleatoria
        int c = random.nextInt(dimension);
        ruta.add(c);
        marcaf.set(c, true);

        // Para las ciudades restantes, elige la más visitada junto a la anterior
        for (int k = 1; k <= dimension - 1; k++) {
            long mayor = 0;
            for (int i = 0; i < dimension; i++) {
                if (!marcaf.get(i) && matrizMemorias[ruta.get(k - 1)][i] > mayor) {
                    mayor = matrizMemorias[ruta.get(k - 1)][i];
                    c = i;
                }
            }
            ruta.add(k, c);
            marcaf.set(c, true);
        }
        return ruta;
    }

    // Método para generar una solución inicial, eligiendo las ciudades menos visitadas
    public ArrayList<Integer> menosVisitados(int[][] matrizMemorias, ArrayList<Integer> ruta, int dimension, Random random) {
        ruta.clear();
        ArrayList<Boolean> marcaf = new ArrayList<>();

        // Inicializa marcaf con 'false' para cada ciudad
        for (int i = 0; i < dimension; i++) {
            marcaf.add(false);
        }

        // La primera ciudad se elige aleatoria
        int c = random.nextInt(dimension);
        ruta.add(c);
        marcaf.set(c, true);

        // Para las ciudades restantes, elige la menos visitada junto a la anterior
        for (int k = 1; k <= dimension - 1; k++) {
            long menor = Long.MAX_VALUE;
            for (int i = 0; i < dimension; i++) {
                if (!marcaf.get(i) && matrizMemorias[ruta.get(k - 1)][i] < menor) {
                    menor = matrizMemorias[ruta.get(k - 1)][i];
                    c = i;
                }
            }
            ruta.add(k, c);
            marcaf.set(c, true);
        }
        return ruta;
    }

    // Implementación del algoritmo de búsqueda tabu
    public ArrayList<Integer> AlgBusquedaTabu(int iteraciones, double[][] matriz, int dimension, ArrayList<Integer> ruta, float tamInicialEntorno,
                                              float frecuencia, float reduccion, LectorArchivo lector, Random random,
                                              float empeoramiento, int k, int tenencia, float oscilacion) {

        ArrayList<Integer> actual = new ArrayList<>();
        ArrayList<Integer> mejorVecino = new ArrayList<>();
        ArrayList<Integer> mejorGlobal = actual;
        double mejorDistancia = lector.calcularDistanciaTotal(ruta, matriz);
        double mejorDistanciaGlobal = mejorDistancia;
        double mejorDistanciaVecino;
        double distanciaMejorMomentoAnt = mejorDistancia;
        float entorno = iteraciones * tamInicialEntorno;
        float vecindario = iteraciones * frecuencia;
        float estancamiento = iteraciones * empeoramiento;

        ArrayList<Pair> listaTabu = new ArrayList<>(tenencia); // Lista para movimientos Tabú
        int[][] matrizMemorias = new int[dimension][dimension];
        int pos1temp = 0, pos2temp = 0, ciudad1temp = 0, ciudad2temp = 0;

        // Inicializar matriz de memorias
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

            // Búsqueda en el vecindario
            for (int j = 0; j < entorno; j++) {
                int pos1, pos2;
                do {
                    pos1 = random.nextInt(dimension);
                    pos2 = random.nextInt(dimension);
                } while (pos1 == pos2);

                // Verificar si el movimiento es tabu
                movimiento = new Pair(ruta.get(pos1), ruta.get(pos2), pos1, pos2);
                if(movimiento.getCiudad1()>movimiento.getCiudad2()){
                    movimiento.swapC(movimiento.getCiudad1(),movimiento.getCiudad2());
                }
                if(movimiento.getPosicion1()>movimiento.getPosicion2()){
                    movimiento.swapP(movimiento.getPosicion1(),movimiento.getPosicion2());
                }
                boolean esTabu = false;
                for (Pair tabuMove : listaTabu) {
                    if (tabuMove.equals(movimiento)) {
                        esTabu = true;
                        break;
                    }
                }

                // Si no es tabu, evaluar el costo del vecino
                if (!esTabu) {
                    actual = new ArrayList<>(ruta);
                    double distancia = lector.factorizar(ruta, mejorDistancia, pos1, pos2, matriz, dimension);
                    if (distancia < mejorDistanciaVecino) {
                        mejorDistanciaVecino = distancia;
                        lector.intercambiarCiudades(actual, pos1, pos2);
                        mejorVecino = new ArrayList<>(actual);
                        ciudad1temp=ruta.get(pos1);
                        ciudad2temp=ruta.get(pos2);
                        pos1temp=pos1;
                        pos2temp=pos2;
                    }
                }
            }

            // Actualización de la mejor solución
            if (mejorDistanciaVecino < mejorDistancia) {
                i++;
                ruta = new ArrayList<>(mejorVecino);
                mejorDistancia = mejorDistanciaVecino;
                if (mejorDistanciaVecino < mejorDistanciaGlobal) {
                    mejorDistanciaGlobal = mejorDistancia;
                    mejorGlobal = new ArrayList<>(actual);
                }
                if (mejorDistancia < distanciaMejorMomentoAnt) {
                    numEmp = 0;
                    distanciaMejorMomentoAnt = mejorDistancia;
                } else {
                    numEmp++;
                }
            } else {
                i++;
                numEmp++;
                ruta = new ArrayList<>(mejorVecino);
                mejorDistancia = mejorDistanciaVecino;
            }

            int ciudad1,ciudad2;
            for (int x = 0; x < dimension - 1; x++) {
                ciudad1 = ruta.get(x);
                ciudad2 = ruta.get(x + 1);
                matrizMemorias[ciudad1][ciudad2]++;
                matrizMemorias[ciudad2][ciudad1]++;
            }

            ciudad1 = ruta.get(dimension - 1);
            ciudad2 = ruta.get(0);
            matrizMemorias[ciudad1][ciudad2]++;
            matrizMemorias[ciudad2][ciudad1]++;

            // Actualizar lista tabu
            listaTabu.add(movimiento);
            // Limitar el tamaño de la lista Tabú
            if (listaTabu.size() == tenencia) {
                listaTabu.remove(0); // Elimina el movimiento más antiguo
            }

            // Si se alcanza el estancamiento, reinicializar la solución
            if (numEmp >= estancamiento) {
                System.out.println("Reinicio");
                numEmp = 0;
                int aleatorio = random.nextInt(100) + 1;
                if (aleatorio <= oscilacion * 100) {
                    ruta = menosVisitados(matrizMemorias, ruta, dimension, random);
                    mejorDistancia = lector.calcularDistanciaTotal(ruta, matriz);
                } else {
                    ruta = masVisitados(matrizMemorias, ruta, dimension, random);
                    mejorDistancia = lector.calcularDistanciaTotal(ruta, matriz);
                }
                distanciaMejorMomentoAnt = mejorDistancia;
                if (mejorDistancia < mejorDistanciaGlobal) {
                    mejorDistanciaGlobal = mejorDistancia;
                    mejorGlobal = ruta;
                }
                listaTabu.clear(); // Limpiar la lista Tabú
            }

            // Reducir el tamaño del vecindario después de cierto número de iteraciones
            if (i % vecindario == 0) {
                entorno = entorno * (1 - reduccion);
            }
        }

        // Devuelve la mejor ruta encontrada
        return new ArrayList<>(mejorGlobal);
    }
}