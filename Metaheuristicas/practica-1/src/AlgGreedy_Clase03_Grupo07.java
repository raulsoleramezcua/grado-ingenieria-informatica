import java.util.ArrayList;

public class AlgGreedy_Clase03_Grupo07 {

    public AlgGreedy_Clase03_Grupo07(){

    }

    public ArrayList<Integer> Greedy(int dimension, double[][] Distancias){
        boolean[] visitado=new boolean[dimension];
        ArrayList<Integer> ruta=new ArrayList<>(dimension);
        ruta.add(0);
        visitado[0]=true;
        for(int i=1; i<dimension; i++){
            double menorDistancia=Double.MAX_VALUE;
            int ciudadMenorDistancia=0;
            for(int j=0; j<dimension; j++){
                if(!visitado[j]&&Distancias[ruta.get(i-1)][j]<menorDistancia){
                    menorDistancia=Distancias[ruta.get(i-1)][j];
                    ciudadMenorDistancia=j;
                }
            }
            visitado[ciudadMenorDistancia]=true;
            ruta.add(ciudadMenorDistancia);
        }
        ruta.add(ruta.getFirst());
        return ruta;
    }
}
