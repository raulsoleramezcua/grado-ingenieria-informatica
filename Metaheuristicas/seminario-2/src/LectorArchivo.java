import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class LectorArchivo {
    private String nombre;
    private String tipo;
    private String comentario;
    private int dimension;
    private String edge_weight_type;
    private ArrayList<Ciudad> ciudades;

    public LectorArchivo() {}
    public LectorArchivo(String ruta) {
        ciudades=new ArrayList<>();
        double[][] Distancias=new double[dimension][dimension];
        String linea;
        FileReader f=null;
        try{
            f=new FileReader(ruta);
            BufferedReader b=new BufferedReader(f);
            while((linea=b.readLine())!=null){
                if(linea.contains(":")){
                 String[] split=linea.trim().split(":");
                switch(split[0].trim()) {
                    case "NAME":
                        nombre = split[1];
                        break;
                    case "TYPE":
                        tipo = split[1];
                        break;
                    case "COMMENT":
                        comentario = split[1];
                        break;
                    case "DIMENSION":
                        dimension = Integer.parseInt(split[1].trim());
                        break;
                    case "EDGE_WEIGHT_TYPE":
                        edge_weight_type = split[1];
                        break;
                }
                }else if(linea.trim().equals("NODE_COORD_SECTION")){
                        leerCoordenadas(b);
                        break;
                }
            }
        }catch(IOException e){
            System.out.println(e);
        }
    }

    private void leerCoordenadas(BufferedReader b) throws IOException {
        String linea;
        while ((linea = b.readLine()) != null && !linea.equals("EOF")) {
            String[] datos = linea.trim().split("\\s+");
            if (datos.length == 3) {
                // Ignoramos el índice, y leemos las coordenadas x e y
                int indice = Integer.parseInt(datos[0]);
                double x = Double.parseDouble(datos[1]);
                double y = Double.parseDouble(datos[2]);
                ciudades.add(new Ciudad(x, y));
            }
        }
    }

    public double[][] generarMatrizDeDistancias(ArrayList<Ciudad> ciudades){
        double[][] matDistancias=new double[dimension][dimension];
        for(int i=0; i<dimension; i++){
            for(int j=i; j<dimension; j++){
                if(i==j){
                    matDistancias[i][j]=Double.MAX_VALUE;
                }
                else{
                    double x1=ciudades.get(i).getX();
                    double y1=ciudades.get(i).getY();
                    double x2=ciudades.get(j).getX();
                    double y2=ciudades.get(j).getY();
                    double resultado=Math.sqrt(Math.pow(x2-x1,2)+Math.pow(y2-y1,2));
                    matDistancias[i][j]=resultado;
                    matDistancias[j][i]=resultado;
                }
            }
        }
        return matDistancias;
    }



    public double calcularDistanciaTotal(ArrayList<Integer> ruta,double[][] matriz) {
        double distanciaTotal=0.0;
        for (int i=0; i<ruta.size()-1;i++) {
            int ciudadA=ruta.get(i);
            int ciudadB=ruta.get(i+1);
            distanciaTotal+=matriz[ciudadA][ciudadB];
        }
        return distanciaTotal;
    }

    public void mostrarCiudades() {
        for (Ciudad ciudad:ciudades) {
            System.out.println(ciudad);
        }
    }

    public void mostrarNombreArchivo(){
        System.out.println("Nombre: "+nombre);
    }

    public void mostrarDimension(){
        System.out.println("Dimension: "+dimension);
    }

    public void mostrarEdgeWeightType(){
        System.out.println("Edge Weight Type: "+edge_weight_type);
    }

    public ArrayList<Ciudad> getCiudades(){
        return ciudades;
    }

    public void mostrarDatos(){
        mostrarNombreArchivo();
        mostrarDimension();
        mostrarEdgeWeightType();
        mostrarCiudades();
    }

    public void inicio(String algoritmo,ArrayList<Long> semillas,int k,int iteraciones,float tamInicialEntorno,
                       float frecuencia,float reduccion,float empeoramiento,int tenencia,float oscilacion){
        //mostrarDatos();
        ArrayList<Ciudad> ciudades=getCiudades();
        double[][] matriz=generarMatrizDeDistancias(ciudades);
        ArrayList<Integer> ruta=new ArrayList<>();
        String mensajeLog;
        System.out.println("Ejecutando con algoritmo: "+algoritmo);
        StringBuilder contenido=new StringBuilder();
        String archivoLog;
        File logsDir = new File("logs");
        if (!logsDir.exists()) {
            logsDir.mkdir();
        }
        switch (algoritmo){
            case "Greedy":
                AlgGreedy alg=new AlgGreedy();
                ruta=alg.Greedy(dimension,matriz);
                mensajeLog="Archivo:"+nombre+" Distancia mínima encontrada: "+calcularDistanciaTotal(ruta,matriz);
                escribirLog("log.txt",mensajeLog);
                break;
            case "GreedyAleatorio":
                AlgGreedyAleatorio alg2 = new AlgGreedyAleatorio();
                for(int i=0;i<semillas.size();i++) {
                    contenido.append("Semilla: ").append(semillas.get(i)).append(" y k=").append(k).append("\n");
                    Random random=new Random(semillas.get(i));
                    long startTime = System.nanoTime();
                    ruta=alg2.GreedyAleatorio(random, k, matriz, dimension);
                    long endTime = System.nanoTime();

                    // Calculamos la duración en nanosegundos y la convertimos a segundos
                    long duration = endTime - startTime;
                    double durationInMillis = duration / 1_000_000.0;
                    contenido.append("Tiempo de ejecución: ").append(durationInMillis).append(" milisegundos.").append("\n");
                    contenido.append("Distancia mínima encontrada: ").append(calcularDistanciaTotal(ruta,matriz)).append("\n\n");
                }
                archivoLog ="logs/" + nombre + "_" + algoritmo + ".txt";
                escribirLog(archivoLog, contenido.toString());
                break;
            case "BusquedaLocalDelMejor":
                AlgGreedyAleatorio algAux = new AlgGreedyAleatorio();
                AlgBusquedaLocalDelMejor alg3=new AlgBusquedaLocalDelMejor();
                for(int i=0;i<semillas.size();i++) {
                    contenido.append("Semilla: ").append(semillas.get(i)).append(" y k=").append(k).append("\n");
                    Random random=new Random(semillas.get(i));
                    ruta=algAux.GreedyAleatorio(random, k, matriz, dimension);
                    long startTime = System.nanoTime();
                    ruta=alg3.AlgBusquedaLocalDelMejor(iteraciones,matriz,dimension,ruta,tamInicialEntorno,frecuencia,reduccion,this,random,contenido);
                    long endTime = System.nanoTime();
                    long duration = endTime - startTime;
                    contenido.append("Tiempo de ejecución: ").append(duration).append(" nanosegundos.").append("\n");
                    contenido.append("Distancia mínima encontrada: ").append(calcularDistanciaTotal(ruta,matriz)).append("\n\n");
                }
                archivoLog ="logs/" + nombre + "_" + algoritmo + ".txt";
                escribirLog(archivoLog, contenido.toString());
                break;
            case "BusquedaTabu":
                AlgGreedyAleatorio algAux2= new AlgGreedyAleatorio();
                AlgBusquedaTabu alg4=new AlgBusquedaTabu();
                for(int i=0;i<semillas.size();i++) {
                    System.out.println("semilla: "+semillas.get(i)+" y k="+k);
                    Random random=new Random(semillas.get(i));
                    ruta=algAux2.GreedyAleatorio(random, k, matriz, dimension);
                    long startTime = System.nanoTime();
                    ruta=alg4.AlgBusquedaTabu(iteraciones,matriz,dimension,ruta,tamInicialEntorno,frecuencia,
                            reduccion,this,random,empeoramiento,k,tenencia,oscilacion);
                    long endTime = System.nanoTime();
                    long duration = endTime - startTime;
                    double durationInSeconds = duration / 1_000_000_000.0;
                    System.out.println("Tiempo de ejecución: " + durationInSeconds + " segundos.");
                    System.out.println("Archivo:"+nombre+" Distancia mínima encontrada: "+calcularDistanciaTotal(ruta,matriz));
                }
                break;
        }
    }
    public static void escribirLog(String nombreArchivo, String contenido) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(nombreArchivo, false))) {
            // 'false' sobrescribe el archivo
            writer.write(contenido);
        } catch (IOException e) {
            System.out.println("Error al escribir en el archivo de log: " + e.getMessage());
        }
    }
    public double factorizar(ArrayList<Integer> ruta, double matrizanciaTotal, int pos1, int pos2, double[][] matriz, int dimension) {
        double coste=matrizanciaTotal;
        if (pos1>pos2) {
            int aux = pos1;
            pos1 = pos2;
            pos2 = aux;
        }
        if (pos1==0) {   //si la pos1 esta como primera
            coste= coste - matriz[ruta.get(pos1)][ruta.get(dimension - 1)] - matriz[ruta.get(pos1)][ruta.get(pos1 + 1)];
            if (pos2!=dimension-1) {  //si la pos2 No esta la ultima
                coste = coste + matriz[ruta.get(pos2)][ruta.get(dimension - 1)] + matriz[ruta.get(pos2)][ruta.get(pos1 + 1)];
            }else{  //sino se cuenta la matrizancia respecto de la otra
                coste = coste + matriz[ruta.get(pos2)][ruta.get(pos1)] + matriz[ruta.get(pos2)][ruta.get(pos1 + 1)];
            }
        }else {  //si esta centrada ( no hay problema )
            coste= coste - matriz[ruta.get(pos1)][ruta.get(pos1 - 1)] - matriz[ruta.get(pos1)][ruta.get(pos1 + 1)];
            coste= coste + matriz[ruta.get(pos2)][ruta.get(pos1 - 1)] + matriz[ruta.get(pos2)][ruta.get(pos1 + 1)];
        }
        if (pos2==dimension-1) {   //si la pos2 esta como ultima
            coste= coste - matriz[ruta.get(pos2)][ruta.get(pos2 - 1)] - matriz[ruta.get(pos2)][ruta.get(0)];
            if (pos1!=0) {   //si la pos1 No esta la primera
                coste= coste + matriz[ruta.get(pos1)][ruta.get(pos2 - 1)] + matriz[ruta.get(pos1)][ruta.get(0)];
            }else{   //sino se cuenta la matrizancia respecto de la otra
                coste= coste + matriz[ruta.get(pos1)][ruta.get(pos2 - 1)] + matriz[ruta.get(pos1)][ruta.get(pos2)];
            }
        }else{   //si esta centrada ( no hay problema )
            coste= coste - matriz[ruta.get(pos2)][ruta.get(pos2-1)] - matriz[ruta.get(pos2)][ruta.get(pos2+1)];
            coste= coste + matriz[ruta.get(pos1)][ruta.get(pos2-1)] + matriz[ruta.get(pos1)][ruta.get(pos2+1)];
        }
        // al ser ciudades contiguas la matrizancia entre ellas
        // mutuamente no se suma en ambos sentidos,
        // por lo tanto se incrementa al final
        if (Math.abs(pos1-pos2)==1 )
            coste= coste + 2*matriz[ruta.get(pos1)][ruta.get(pos2)];
        return coste;
    }

    public void intercambiarCiudades(ArrayList<Integer> ruta, int pos1, int pos2) {
            int temp=ruta.get(pos1);
            ruta.set(pos1,ruta.get(pos2));
            ruta.set(pos2,temp);
    }
}
