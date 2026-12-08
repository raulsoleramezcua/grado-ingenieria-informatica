import java.util.ArrayList;
import java.util.Random;

public class AlgBusquedaLocalDelMejor {

    public ArrayList<Integer> AlgBusquedaLocalDelMejor(int iteraciones, double[][] matriz, int dimension,ArrayList<Integer> ruta,float tamInicialEntorno,
                                                       float frecuencia,float reduccion,LectorArchivo lector,Random random,StringBuilder contenido){
        contenido.append("Se inicializa la primera solucion con el GreedyAleatorio").append("\n");
        ArrayList<Integer> mejorVecino=new ArrayList<>(ruta);
        double mejorDistancia=lector.calcularDistanciaTotal(ruta,matriz);
        double mejorDistanciaVecino;
        float entorno=iteraciones*tamInicialEntorno;//ese es 5000*8%
        float vecindario=iteraciones*frecuencia;//este es el de 5000*10% lo de dar 500 vueltas buscando mejor en el vecindario
        contenido.append("El entorno inicial es de: ").append(entorno).append("\n");
        int i=0;
        while(i<iteraciones){
            mejorDistanciaVecino=Double.MAX_VALUE;
            for(int j=0;j<entorno;j++){
                int pos1,pos2;
                do{
                    pos1=random.nextInt(dimension);
                    pos2=random.nextInt(dimension);
                }while(pos1==pos2);
                ArrayList<Integer> actual=new ArrayList<>(ruta);
                double distancia= lector.factorizar(ruta,mejorDistancia,pos1,pos2,matriz,dimension);
                if(distancia<mejorDistanciaVecino){
                    mejorDistanciaVecino=distancia;
                    lector.intercambiarCiudades(actual,pos1,pos2);
                    mejorVecino=new ArrayList<>(actual);
                }
                //contenido.append("Se aplica el operador 2-opt en la iteracion: ").append(i).append(" y se cambian las ciudades: ").append(pos1).append(" y ").append(pos2).append("\n");
            }
            if(mejorDistanciaVecino<mejorDistancia){
                i++;
                ruta=new ArrayList<>(mejorVecino);
                mejorDistancia=mejorDistanciaVecino;
            }else{
                break;
            }
            if(i%vecindario==0&&i!=0){
                entorno=entorno*(1-reduccion);
                contenido.append("En la iteracion ").append(i).append("se cambia el entorno a: ").append(entorno).append("\n");
            }
        }
        contenido.append("El algoritmo ha terminado en la iteracion ").append(i).append("\n");
        return ruta;
    }
}