import java.util.ArrayList;
import java.util.Random;

public class AlgBusquedaLocalDelMejor_Clase03_Grupo07 {
/**
 * @brief Algoritmo de Búsqueda Local del Mejor para el Problema del Viajante (TSP).
 * @param iteraciones Número máximo de iteraciones del algoritmo.
 * @param matriz Matriz de distancias entre las ciudades.
 * @param dimension Número de ciudades en el problema.
 * @param ruta Ruta inicial que se utilizará como base para la búsqueda local.
 * @param tamInicialEntorno Porcentaje inicial del tamaño del entorno (vecindario).
 * @param frecuencia Frecuencia de reducción del entorno en función de las iteraciones.
 * @param reduccion Factor de reducción del entorno en cada iteración.
 * @param utils Instancia de `Utilidades` para calcular la distancia total y aplicar el operador 2-opt.
 * @param random Objeto `Random` para generar números aleatorios.
 * @param contenido StringBuilder para registrar el proceso en un archivo log.
 *
 * @return ArrayList<Integer> La mejor ruta encontrada después de aplicar la búsqueda local.
 */
    public ArrayList<Integer> AlgBusquedaLocalDelMejor(int iteraciones, double[][] matriz, int dimension,ArrayList<Integer> ruta,float tamInicialEntorno,
                                                       float frecuencia,float reduccion,Utilidades utils,Random random,StringBuilder contenido){
        contenido.append("Se inicializa la primera solucion con el GreedyAleatorio").append("\n");
        ArrayList<Integer> mejorVecino=new ArrayList<>(ruta);
        double mejorDistancia=utils.calcularDistanciaTotal(ruta,matriz);
        double mejorDistanciaVecino;
        float entorno=iteraciones*tamInicialEntorno;
        float vecindario=iteraciones*frecuencia;
        contenido.append("El entorno inicial es de: ").append(entorno).append("\n");
        int i=0;
        boolean primeraIteracionTerminada=false;//Variable de uso exclusivo en archivo log
        contenido.append("Factorizaciones y operador 2opt en la primera iteracion: "+"\n");
        while(i<iteraciones){
            mejorDistanciaVecino=Double.MAX_VALUE;//Inicializamos a este valor porque aun no hemos empezado a explorar el vecindario
            //Generamos las posiciones aleatorias para factorizar
            for(int j=0;j<entorno;j++){
                int pos1,pos2;
                do{
                    pos1=random.nextInt(dimension);
                    pos2=random.nextInt(dimension);
                }while(pos1==pos2);
                ArrayList<Integer> actual=new ArrayList<>(ruta);
                double distancia= utils.factorizar(ruta,mejorDistancia,pos1,pos2,matriz,dimension);
                //Si la distancia factorizando mejora a la mejor distancia actual del vecindario la guardamos y realizamos el intercambio
                if(distancia<mejorDistanciaVecino){
                    mejorDistanciaVecino=distancia;
                    utils.operador_2opt(actual,pos1,pos2);
                    mejorVecino=new ArrayList<>(actual);
                }
                if(i==0) {//Esta parte es solo para el log
                    int c=0;//Variable cuyo uso es exclusivo para el archivo log
                    contenido.append("Factorizacion ciudad " + (c + 1) + ": " + distancia).append("\n");
                    contenido.append("Se aplica el operador 2-opt").append(" y se cambian las ciudades: ").append(pos1).append(" y ").append(pos2).append("\n");
                    c++;
                }else{
                    if(!primeraIteracionTerminada){
                        contenido.append("Fin de la primera iteracion\n");
                        primeraIteracionTerminada=true;
                    }
                }
            }
            //Acabamos de explorar el vecindario,si la mejor distancia encontrada en este mejora a la mejor solucion actual la guardamos
            if(mejorDistanciaVecino<mejorDistancia){
                i++;//Solo iteramos si mejoramos la mejor solución que llevabamos
                ruta=new ArrayList<>(mejorVecino);
                mejorDistancia=mejorDistanciaVecino;
            }else{//En caso de que no mejore salimos del bucle y paramos el algoritmo
                break;
            }
            if(i%vecindario==0&&i!=0){//Comprobamos si hay que reducir el entorno porque ya hemos realizado 500 iteraciones
                entorno=entorno*(1-reduccion);
                contenido.append("En la iteracion ").append(i).append(" se cambia el entorno a: ").append(entorno).append("\n");
            }
        }
        contenido.append("El algoritmo ha terminado en la iteracion ").append(i).append("\n");
        return ruta;
    }
}