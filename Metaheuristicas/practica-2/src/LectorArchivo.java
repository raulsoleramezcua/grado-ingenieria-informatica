import java.io.*;
import java.util.ArrayList;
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

    /**
     * @brief Genera una matriz de distancias para un conjunto de ciudades.
     *
     * Esta función crea una matriz simétrica de distancias entre las ciudades, calculadas utilizando la fórmula de la distancia
     * euclidiana entre dos puntos en el plano.
     *
     * @param ciudades Lista de objetos `Ciudad`, cada uno con coordenadas x e y.
     * @return double[][] Matriz de distancias entre todas las ciudades.
     * La diagonal principal tiene valores de `Double.MAX_VALUE` para evitar auto-bucle en una ciudad.
     */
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

    /**
     * @brief Inicializa la ejecución de diferentes algoritmos para resolver el problema del viajante (TSP).
     *
     * Dependiendo del algoritmo seleccionado, esta función ejecuta uno de los siguientes algoritmos:
     * Greedy, GreedyAleatorio, Búsqueda Local del Mejor o Búsqueda Tabú. Guarda los resultados en un archivo log.
     *
     * @param algoritmo Nombre del algoritmo a ejecutar (Greedy, GreedyAleatorio, BusquedaLocalDelMejor, BusquedaTabu).
     * @param semillas Lista de semillas para la generación de números aleatorios en las distintas ejecuciones.
     * @param k Número de ciudades candidatas que se considerarán en la selección aleatoria en el algoritmo GreedyAleatorio.
     * @param iteraciones Número máximo de iteraciones para los algoritmos de Búsqueda Local y Búsqueda Tabú.
     */
    public void inicio(String algoritmo,ArrayList<Long> semillas,int k,int iteraciones,int tiempo,ArrayList<String> cruce,int m,
                       ArrayList<Integer> kBest,int kWorst,double por,
                       ArrayList<Integer> elitismo,int probCruce,int probMuta,int kBestEst,int kWorstEst){
        ArrayList<Ciudad> ciudades=getCiudades();
        double[][] matriz=generarMatrizDeDistancias(ciudades);
        System.out.println("Ejecutando con algoritmo: "+algoritmo);
        StringBuilder contenido=new StringBuilder();
        String archivoLog;
        Poblacion p=new Poblacion();
        File logsDir = new File("logs");
        if (!logsDir.exists()) {
            logsDir.mkdir();
        }
        switch (algoritmo){
            case "Generacional":
                AlgGeneracional_Clase03_Grupo07 alg=new AlgGeneracional_Clase03_Grupo07();
                for(int i=0; i<semillas.size(); i++){
                    for(int j=0;j<cruce.size();j++) {
                        for(int x=0;x<kBest.size();x++) {
                            for(int y=0;y<elitismo.size();y++) {
                                contenido=new StringBuilder();
                                Random random = new Random(semillas.get(i));
                                long tiempoInicio=System.currentTimeMillis();
                                alg.AlgGeneracional(random, k, matriz, dimension, cruce.get(j), iteraciones, tiempo, kBest.get(x),
                                                    kWorst, elitismo.get(y), probCruce, probMuta, por, m,contenido);
                                long tiempoFinal=System.currentTimeMillis()-tiempoInicio;
                                contenido.append("Tiempo del algoritmo: "+tiempoFinal).append("\n");
                                archivoLog = "logs/" + nombre + "_" + algoritmo+"_" + semillas.get(i) +"_"+cruce.get(j)
                                            +"_"+kBest.get(x)+"_"+elitismo.get(y)+ ".txt";
                                escribirLog(archivoLog,contenido.toString());
                            }
                        }
                    }
                }
                break;
            case "Estacionario":
                AlgEstacionario_Clase03_Grupo07 est=new AlgEstacionario_Clase03_Grupo07();
                for(int i=0; i<semillas.size(); i++){
                    for(int j=0;j<cruce.size();j++) {
                        contenido=new StringBuilder();
                        Random random = new Random(semillas.get(i));
                        long tiempoInicio=System.currentTimeMillis();
                        est.AlgoritmoEstacionario(random, k, matriz, dimension, cruce.get(j), iteraciones, tiempo, kBestEst,
                                kWorstEst,100, probMuta, por, m,contenido);
                        long tiempoFinal=System.currentTimeMillis()-tiempoInicio;
                        contenido.append("Tiempo del algoritmo: "+tiempoFinal).append("\n");
                        archivoLog = "logs/" + nombre + "_" + algoritmo+"_" + semillas.get(i) +"_"+cruce.get(j)+".txt";
                        escribirLog(archivoLog,contenido.toString());
                    }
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
}

