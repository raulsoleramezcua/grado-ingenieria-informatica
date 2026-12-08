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
    private int tiempo;
    private ArrayList<String> cruce;
    private int m;
    private ArrayList<Integer> e;
    private ArrayList<Integer> kBest;
    private int kWorst;
    private int probMuta;
    private int probCruce;
    private double por;
    private int kBestEst;
    private int kWorstEst;
    public Configurador(String ruta) {
        archivos = new ArrayList<>();
        semillas = new ArrayList<>();
        algoritmos = new ArrayList<>();
        e= new ArrayList<>();
        kBest= new ArrayList<>();
        cruce= new ArrayList<>();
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
                    case "tiempo":
                        tiempo=Integer.parseInt(split[1]);
                        break;
                    case "cruce":
                        String[] vc=split[1].split(" ");
                        for(int i=0; i<vc.length; i++){
                            cruce.add(vc[i]);
                        }
                        break;
                    case "m":
                        m=Integer.parseInt(split[1]);
                        break;
                    case "e":
                        String[] vE=split[1].split(" ");
                        for(int i=0; i<vE.length; i++){
                            e.add(Integer.parseInt(vE[i]));
                        }
                        break;
                    case "kBest":
                        String[] vK=split[1].split(" ");
                        for(int i=0; i<vK.length; i++){
                            kBest.add(Integer.parseInt(vK[i]));
                        }
                        break;
                    case "kWorst":
                        kWorst=Integer.parseInt(split[1]);
                        break;
                    case "probMuta":
                        probMuta=Integer.parseInt(split[1]);
                        break;
                    case "probCruce":
                        probCruce=Integer.parseInt(split[1]);
                        break;
                    case "por":
                        por=Double.parseDouble(split[1]);
                        break;
                    case "kBestEst":
                        kBestEst=Integer.parseInt(split[1]);
                        break;
                    case "kWorstEst":
                        kWorstEst=Integer.parseInt(split[1]);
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

    public ArrayList<Integer> getElitismo(){return e;}
    public ArrayList<Integer> getKBest(){return kBest;}

    public void inicio(){
        for(int i=0; i<archivos.size(); i++){
            System.out.println("Archivo: "+archivos.get(i));
            for(int j=0;j<algoritmos.size();j++) {
                LectorArchivo lector = new LectorArchivo(archivos.get(i));
                lector.inicio(algoritmos.get(j),semillas,k,iteraciones,tiempo,cruce,m,kBest,kWorst,por,e,probCruce,probMuta,kBestEst,kWorstEst);
            }
        }
        //mostrarParametros();
    }
    public void mostrarParametros(){
        System.out.println("Archivos: "+archivos+"\n");
        System.out.println("Semillas: "+semillas+"\n");
        System.out.println("Algoritmos: "+algoritmos+"\n");
        System.out.println("K: "+k+"\n");
        System.out.println("Iteraciones: "+iteraciones+"\n");
        System.out.println("Tiempo: "+tiempo+"\n");
        System.out.println("Cruce: "+cruce+"\n");
        System.out.println("M: "+m+"\n");
        System.out.println("E: "+e+"\n");
        System.out.println("KBest: "+kBest+"\n");
        System.out.println("KWorst: "+kWorst+"\n");
        System.out.println("ProbMuta: "+probMuta+"\n");
        System.out.println("ProbCruce: "+probCruce+"\n");
        System.out.println("Por: "+por+"\n");
    }
}
