import java.util.*;

public class AlgGreedyAleatorio {
    public AlgGreedyAleatorio(){

    }
    public ArrayList<Integer> GreedyAleatorio(Random random,int k,double[][] matriz,int dimension){
        ArrayList<Integer> ruta=new ArrayList<>(dimension);
        ArrayList<PairCyD> lista=new ArrayList<>(dimension);
        for(int i=0;i<dimension;i++){
            int suma=0;
            for(int j=0;j<dimension;j++){
                if(i!=j){
                    suma+=matriz[i][j];
                }
            }
            PairCyD p=new PairCyD(i,suma);
            lista.add(p);
        }
        Collections.sort(lista);
        for(int i=0;i<dimension;i++){
            int aleatorio=random.nextInt(Math.min(k,lista.size()))+1;
            ruta.add(lista.get(aleatorio-1).getCiudad());
            lista.remove(aleatorio-1);
        }
        return ruta;
    }
}
