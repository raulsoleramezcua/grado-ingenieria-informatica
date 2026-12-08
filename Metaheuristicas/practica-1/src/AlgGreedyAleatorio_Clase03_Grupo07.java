import java.util.*;

public class AlgGreedyAleatorio_Clase03_Grupo07 {
    public AlgGreedyAleatorio_Clase03_Grupo07(){

    }
    /**
     * @brief Genera una solución inicial utilizando un enfoque Greedy Aleatorio.
     * @param random Objeto Random para generar números aleatorios.
     * @param k Número de ciudades entre las cuales se selecciona aleatoriamente en cada paso.
     * @param matriz Matriz de distancias entre las ciudades.
     * @param dimension Número de ciudades en el problema.
     * @return ArrayList<Integer> Una lista de enteros que representa la ruta generada.
    */
    public ArrayList<Integer> GreedyAleatorio(Random random,int k,double[][] matriz,int dimension,boolean escribir,StringBuilder contenido){
        ArrayList<Integer> ruta=new ArrayList<>(dimension);//Aqui guardaremos la solucion que construyamos
        ArrayList<PairCyD> lista=new ArrayList<>(dimension);//Esta sera la lista de pares (ciudad,distancia)
        for(int i=0;i<dimension;i++){//Sumamos la distancia de una ciudad con todas las demás
            int sumaTotal=0;
            for(int j=0;j<dimension;j++){
                if(i!=j){
                    sumaTotal+=matriz[i][j];
                }
            }
            PairCyD p=new PairCyD(i,sumaTotal);
            lista.add(p);//Guardamos el par y lo añadimos a la lista
        }
        Collections.sort(lista);//Ordenamos la lista de menor a mayor distancia
        if(escribir){//Para escribir en el log cuales son las k primeras ciudades y sus distancias
            contenido.append("Las k primeras ciudades son: "+"\n");
            for(int i=0;i<k;i++){
                contenido.append("Ciudad "+(i+1)+": "+lista.get(i).getCiudad()+" con distancia: "+lista.get(i).distancia()+"\n");
            }
        }
        for(int i=0;i<dimension;i++){//De los k primeros elementos se escogerá uno aleatorio,la ciudad se guardará en la lista de ciudades y el par será borrado de la lista de pares
            int aleatorio=random.nextInt(Math.min(k,lista.size()))+1;
            ruta.add(lista.get(aleatorio-1).getCiudad());
            lista.remove(aleatorio-1);
        }
        return ruta;
    }
}
