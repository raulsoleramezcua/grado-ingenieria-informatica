import java.util.ArrayList;

public class Poblacion {
    private ArrayList<Individuo> individuos;
    private int tamPoblacion;
    public Poblacion() {

    }
    public Poblacion(int numeroIndividuos) {
        individuos = new ArrayList<>(numeroIndividuos);
        tamPoblacion = numeroIndividuos;
    }
    void añadirIndividuo(Individuo nuevoIndividuo){
        individuos.add(nuevoIndividuo);
    }
    int getTamPoblacion(){
        return tamPoblacion;
    }
    Individuo getIndividuo(int individuo){
        return individuos.get(individuo);
    }
    void setIndidividuo(Individuo nuevoIndividuo,int pos){
        individuos.set(pos, nuevoIndividuo);
    }
    ArrayList<Individuo> getIndividuos(){
        return individuos;
    }
    void setIndividuos(ArrayList<Individuo> individuos){
        this.individuos = individuos;
    }
}
