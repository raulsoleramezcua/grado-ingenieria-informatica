public class PairCyD implements Comparable<PairCyD>{
    private int ciudad;
    private double distancia;

    public PairCyD(int ciudad, double distancia){
        this.ciudad=ciudad;
        this.distancia=distancia;
    }
    public int getCiudad(){
        return ciudad;
    }
    public double distancia(){
        return distancia;
    }

    @Override
    public int compareTo(PairCyD o) {
        return Double.compare(this.distancia,o.distancia);
    }
}

