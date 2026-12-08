import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class Configurador {
    private ArrayList<String> archivos;
    private ArrayList<Long> semillas;
    private ArrayList<String> algoritmos;
    private int k;
    private int iteraciones;
    private float tamInicialEntorno;
    private float frecuencia;
    private float reduccion;
    private float empeoramiento;
    private int tenencia;
    private float oscilacion;
    public Configurador(String ruta) {
        archivos = new ArrayList<>();
        semillas = new ArrayList<>();
        algoritmos = new ArrayList<>();
        String linea;
        FileReader f=null;
        try{
            f=new FileReader(ruta);
            BufferedReader b=new BufferedReader(f);
            while((linea=b.readLine())!=null){
                    String[] split=linea.trim().split(":");
                    switch(split[0].trim()) {
                        case "archivos":
                            String[] v=split[1].split(" ");
                            for(int i=0; i<v.length; i++){
                                archivos.add(v[i]);
                            }
                            break;
                        case "semillas":
                            String[] vsemillas=split[1].split(" ");
                            for(int i=0; i<vsemillas.length; i++){
                                semillas.add(Long.parseLong(vsemillas[i]));
                            }
                            break;
                        case "algoritmos":
                            String[] valgoritmos = split[1].split(" ");
                            for(int i=0; i<valgoritmos.length; i++){
                                algoritmos.add(valgoritmos[i]);
                            }
                            break;
                        case "k":
                            k = Integer.parseInt(split[1]);
                            break;
                        case "iteraciones":
                            iteraciones=Integer.parseInt(split[1]);
                            break;
                        case "tamInicialEntorno":
                            tamInicialEntorno=Float.parseFloat(split[1]);
                            break;
                        case "frecuencia":
                            frecuencia=Float.parseFloat(split[1]);
                            break;
                        case "reduccion":
                            reduccion=Float.parseFloat(split[1]);
                            break;
                        case "empeoramiento":
                            empeoramiento=Float.parseFloat(split[1]);
                            break;
                        case "tenencia":
                            tenencia=Integer.parseInt(split[1]);
                            break;
                        case "oscilacion":
                            oscilacion=Float.parseFloat(split[1]);
                            break;
                    }
                }
            }catch(IOException e){
            System.out.println(e);
        }
    }
    public ArrayList<String> getArchivos(){
        return archivos;
    }
    public ArrayList<Long> getSemillas(){
        return semillas;
    }
    public ArrayList<String> getAlgoritmos(){
        return algoritmos;
    }

    public int getK() {
        return k;
    }
    public int getIteraciones() {return iteraciones;}

    public void inicio(){
        for(int i=0; i<archivos.size(); i++){
            for(int j=0;j<algoritmos.size();j++) {
                LectorArchivo lector = new LectorArchivo(archivos.get(i));
                lector.inicio(algoritmos.get(j),semillas,k,iteraciones,tamInicialEntorno,frecuencia,reduccion
                        ,empeoramiento,tenencia,oscilacion);
            }
        }
    }
    public void mostrarParametros(){
        System.out.println("Iteraciones: "+iteraciones);
        System.out.println("Tamaño inicial del entorno: "+tamInicialEntorno);
        System.out.println("Frecuencia: "+frecuencia);
        System.out.println("Reduccion: "+reduccion);
    }
}
