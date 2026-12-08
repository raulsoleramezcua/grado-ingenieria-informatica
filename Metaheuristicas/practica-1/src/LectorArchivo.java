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
     * @param algoritmo Nombre del algoritmo a ejecutar (Greedy, GreedyAleatorio, BusquedaLocalDelMejor, BusquedaTabu).
     * @param semillas Lista de semillas para la generación de números aleatorios en las distintas ejecuciones.
     * @param k Número de ciudades candidatas que se considerarán en la selección aleatoria en el algoritmo GreedyAleatorio.
     * @param iteraciones Número máximo de iteraciones para los algoritmos de Búsqueda Local y Búsqueda Tabú.
     * @param tamInicialEntorno Tamaño inicial del entorno (vecindario) para los algoritmos de Búsqueda Local y Tabú.
     * @param frecuencia Frecuencia con la que se reduce el entorno en función de las iteraciones.
     * @param reduccion Factor de reducción del entorno en cada iteración.
     * @param empeoramiento Factor que controla el grado de empeoramiento permitido en la Búsqueda Tabú.
     * @param tenencia Tamaño de la lista Tabú.
     * @param oscilacion Frecuencia con la que se permite una mayor oscilación en la Búsqueda Tabú.
     *
     */
    public void inicio(String algoritmo,ArrayList<Long> semillas,int k,int iteraciones,float tamInicialEntorno,
                       float frecuencia,float reduccion,float empeoramiento,int tenencia,float oscilacion){
        //mostrarDatos();
        Utilidades utils=new Utilidades();
        ArrayList<Ciudad> ciudades=getCiudades();
        double[][] matriz=generarMatrizDeDistancias(ciudades);
        ArrayList<Integer> ruta=new ArrayList<>();
        String mensajeLog;
        StringBuilder contenido=new StringBuilder();
        String archivoLog;
        File logsDir = new File("logs");
        if (!logsDir.exists()) {
            logsDir.mkdir();
        }
        switch (algoritmo){
            case "Greedy":
                AlgGreedy_Clase03_Grupo07 alg=new AlgGreedy_Clase03_Grupo07();
                ruta=alg.Greedy(dimension,matriz);
                mensajeLog="Archivo:"+nombre+" Distancia mínima encontrada: "+utils.calcularDistanciaTotal(ruta,matriz);
                escribirLog("log.txt",mensajeLog);
                break;
            case "GreedyAleatorio":
                AlgGreedyAleatorio_Clase03_Grupo07 alg2 = new AlgGreedyAleatorio_Clase03_Grupo07();
                for(int i=0;i<semillas.size();i++) {
                    contenido=new StringBuilder();
                    contenido.append("Semilla: ").append(semillas.get(i)).append(" y k=").append(k).append("\n");
                    Random random=new Random(semillas.get(i));
                    long startTime = System.currentTimeMillis();
                    ruta=alg2.GreedyAleatorio(random, k, matriz, dimension,true,contenido);
                    long endTime = System.currentTimeMillis();

                    // Calculamos la duración en nanosegundos y la convertimos a segundos
                    long duration = endTime - startTime;
                    contenido.append("Tiempo de ejecución: ").append(duration).append(" milisegundos.").append("\n");
                    contenido.append("Distancia mínima encontrada: ").append(utils.calcularDistanciaTotal(ruta,matriz)).append("\n\n");
                    archivoLog = "logs/" + nombre + "_" + algoritmo + "_semilla_" + semillas.get(i) + ".txt";
                    escribirLog(archivoLog, contenido.toString());
                }
                break;
            case "BusquedaLocalDelMejor":
                AlgGreedyAleatorio_Clase03_Grupo07 algAux = new AlgGreedyAleatorio_Clase03_Grupo07();
                AlgBusquedaLocalDelMejor_Clase03_Grupo07 alg3=new AlgBusquedaLocalDelMejor_Clase03_Grupo07();
                for(int i=0;i<semillas.size();i++) {
                    contenido=new StringBuilder();
                    Random random=new Random(semillas.get(i));
                    ruta=algAux.GreedyAleatorio(random, k, matriz, dimension,false,contenido);
                    long startTime = System.currentTimeMillis();
                    ruta=alg3.AlgBusquedaLocalDelMejor(iteraciones,matriz,dimension,ruta,tamInicialEntorno,frecuencia,reduccion,utils,random,contenido);
                    long endTime = System.currentTimeMillis();
                    long duration = endTime - startTime;
                    contenido.append("=============================================================================================="+"\n");
                    contenido.append("Tiempo de ejecución: ").append(duration).append(" milisegundos.").append("\n");
                    contenido.append("Distancia mínima encontrada: ").append(utils.calcularDistanciaTotal(ruta,matriz)).append("\n");
                    contenido.append("=============================================================================================="+"\n\n");
                    archivoLog = "logs/" + nombre + "_" + algoritmo + "_semilla_" + semillas.get(i) + ".txt";
                    escribirLog(archivoLog, contenido.toString());
                }
                break;
            case "BusquedaTabu":
                AlgGreedyAleatorio_Clase03_Grupo07 algAux2= new AlgGreedyAleatorio_Clase03_Grupo07();
                AlgBusquedaTabu_Clase03_Grupo07 alg4=new AlgBusquedaTabu_Clase03_Grupo07();
                for(int i=0;i<semillas.size();i++) {
                    contenido=new StringBuilder();
                    Random random=new Random(semillas.get(i));
                    ruta=algAux2.GreedyAleatorio(random, k, matriz, dimension,false,contenido);
                    long startTime = System.currentTimeMillis();
                    ruta=alg4.AlgBusquedaTabu(iteraciones,matriz,dimension,ruta,tamInicialEntorno,frecuencia,
                            reduccion,utils,random,empeoramiento,tenencia,oscilacion,contenido);
                    long endTime = System.currentTimeMillis();
                    long duration = endTime - startTime;
                    contenido.append("Tiempo de ejecución: ").append(duration).append(" milisegundos.").append("\n");
                    contenido.append("=============================================================================================="+"\n\n");
                    archivoLog = "logs/" + nombre + "_" + algoritmo + "_semilla_" + semillas.get(i) + ".txt";
                    escribirLog(archivoLog, contenido.toString());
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
