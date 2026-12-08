import java.util.ArrayList;

public class Individuo {
    private ArrayList<Integer> solucion;
    private double coste;
    public Individuo(ArrayList<Integer> inicial,double cost) {
        solucion=new ArrayList<>(inicial);
        coste=cost;
    }
    public Individuo(){
        solucion=new ArrayList<>();
    }
    public Individuo(Individuo nuevoIndividuo){
        solucion=new ArrayList<>(nuevoIndividuo.getSolucion());
        coste=nuevoIndividuo.getCoste();
    }
    ArrayList<Integer> getSolucion() {
        return solucion;
    }
    double getCoste() {
        return coste;
    }
    void setSolucion(ArrayList<Integer> solucion) {
        this.solucion = solucion;
    }
    void setCoste(double coste) {
        this.coste = coste;
    }
}
