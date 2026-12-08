import java.util.*;

public class Utilidades {
    public Utilidades() {}

    /**
     * @brief Calcula la distancia total de una ruta en función de una matriz de distancias.
     * @param ruta Lista de índices de ciudades que representan una ruta.
     * @param matriz Matriz de distancias entre ciudades.
     * @return double La distancia total recorrida en la ruta.
     */
    public double calcularDistanciaTotal(ArrayList<Integer> ruta, double[][] matriz) {
        double distanciaTotal=0.0;
        for (int i=0; i<ruta.size()-1;i++) {
            int ciudadA=ruta.get(i);
            int ciudadB=ruta.get(i+1);
            distanciaTotal+=matriz[ciudadA][ciudadB];
        }
        distanciaTotal+=matriz[ruta.get(ruta.size()-1)][ruta.get(0)];
        return distanciaTotal;
    }

    /**
     * @brief Calcula el coste total de la ruta tras un intercambio de dos ciudades utilizando el operador 2-opt.
     * @param ruta Lista de índices que representan el orden de visita de las ciudades.
     * @param distanciaTotal La distancia total de la ruta actual antes del intercambio.
     * @param pos1 Índice de la primera ciudad a intercambiar.
     * @param pos2 Índice de la segunda ciudad a intercambiar.
     * @param matriz Matriz de distancias entre las ciudades.
     * @param dimension Número total de ciudades en la ruta.
     * @return double El coste (distancia) total de la ruta tras aplicar el intercambio 2-opt entre las ciudades en `pos1` y `pos2`.
     */
    public double factorizar(ArrayList<Integer> ruta, double distanciaTotal, int pos1, int pos2, double[][] matriz, int dimension) {
        double coste = distanciaTotal;

        if (pos1 > pos2) {
            int aux = pos1;
            pos1 = pos2;
            pos2 = aux;
        }

        //Eliminamos arcos antiguos de pos1 y pos2
        if (pos1 == 0) {  //Caso especial para la primera ciudad
            coste -= matriz[ruta.get(pos1)][ruta.get(dimension - 1)] + matriz[ruta.get(pos1)][ruta.get(pos1 + 1)];
        } else {
            coste -= matriz[ruta.get(pos1)][ruta.get(pos1 - 1)] + matriz[ruta.get(pos1)][ruta.get(pos1 + 1)];
        }

        if (pos2 == dimension - 1) {  //Caso especial para la última ciudad
            coste -= matriz[ruta.get(pos2)][ruta.get(pos2 - 1)] + matriz[ruta.get(pos2)][ruta.get(0)];
        } else {
            coste -= matriz[ruta.get(pos2)][ruta.get(pos2 - 1)] + matriz[ruta.get(pos2)][ruta.get(pos2 + 1)];
        }

        //Añadimos nuevos arcos tras el intercambio
        if (pos1 == 0) {  //Caso especial para la primera ciudad
            coste += matriz[ruta.get(pos2)][ruta.get(dimension - 1)] + matriz[ruta.get(pos2)][ruta.get(pos1 + 1)];
        } else {
            coste += matriz[ruta.get(pos2)][ruta.get(pos1 - 1)] + matriz[ruta.get(pos2)][ruta.get(pos1 + 1)];
        }

        if (pos2 == dimension - 1) {  //Caso especial para la última ciudad
            coste += matriz[ruta.get(pos1)][ruta.get(pos2 - 1)] + matriz[ruta.get(pos1)][ruta.get(0)];
        } else {
            coste += matriz[ruta.get(pos1)][ruta.get(pos2 - 1)] + matriz[ruta.get(pos1)][ruta.get(pos2 + 1)];
        }

        //Caso especial de ciudades contiguas
        if (Math.abs(pos1 - pos2) == 1) {
            coste += 2 * matriz[ruta.get(pos1)][ruta.get(pos2)];
        }

        return coste;
    }

    /**
     * @brief Realiza un intercambio 2-opt entre dos ciudades en una ruta.
     * @param ruta Lista de índices que representan el orden de visita de las ciudades.
     * @param pos1 Índice de la primera ciudad a intercambiar.
     * @param pos2 Índice de la segunda ciudad a intercambiar.
     */
    public void operador_2opt(ArrayList<Integer> ruta, int pos1, int pos2) {
        int temp=ruta.get(pos1);
        ruta.set(pos1,ruta.get(pos2));
        ruta.set(pos2,temp);
    }

    //Métodos para algoritmos genéticos-----------------------------------------------------------



    /**
     * @brief Genera la población inicial para el algoritmo genético.
     * @param m Número de individuos en la población.
     * @param random Objeto Random para generar valores aleatorios.
     * @param dimension Número de ciudades o nodos en el problema.
     * @param matriz Matriz de distancias entre las ciudades.
     * @param k Tamaño de la lista restringida de candidatos para el algoritmo Greedy Aleatorio.
     * @param por Porcentaje de individuos generados de manera aleatoria.
     * @return Poblacion Objeto que contiene los individuos generados.
     */
    Poblacion generarPoblacionInicial(int m,Random random,int dimension,double[][] matriz,int k,double por){
        Poblacion poblacion = new Poblacion(m);
        ArrayList<Integer> base=new ArrayList<>(dimension);
        AlgGreedyAleatorio_Clase03_Grupo07 alg=new AlgGreedyAleatorio_Clase03_Grupo07();
        for(int i=0;i<dimension;i++){
            base.add(i);
        }
        for(int i=0;i<m;i++){
            ArrayList<Integer> solucion;
            if(i<(m*por)){
                solucion = new ArrayList<>(base);
                solucion=barajar(solucion,random);
            }else{
                solucion=alg.GreedyAleatorio(random,k,matriz,dimension);
            }
            double coste=calcularDistanciaTotal(solucion,matriz);
            Individuo nuevoIndividuo=new Individuo(solucion,coste);
            poblacion.añadirIndividuo(nuevoIndividuo);
        }
        return poblacion;
    }

    /**
     * @brief Baraja los elementos de una lista utilizando un operador 2-opt.
     * @param barajar Lista que será barajada.
     * @param random Objeto Random para generar valores aleatorios.
     * @return ArrayList<Integer> Lista barajada.
     */
    ArrayList<Integer> barajar(ArrayList<Integer> barajar,Random random){
        for(int i=0;i<barajar.size()-1;i++){
            int aleatorio=random.nextInt(barajar.size());
            operador_2opt(barajar,i,aleatorio);
        }
        return barajar;
    }

    /**
     * @brief Realiza el cruce OX2 entre dos soluciones.
     * @param a Primer padre.
     * @param b Segundo padre.
     * @param dimension Número de nodos o ciudades en la solución.
     * @param random Objeto Random para generar valores aleatorios.
     * @return ArrayList<Integer> Hijo generado tras el cruce.
     */
    ArrayList<Integer> OX2(ArrayList<Integer> a,ArrayList<Integer> b,int dimension,Random random){
        ArrayList<Integer> hijo=new ArrayList<>(a);
        ArrayList<Integer> p1=new ArrayList<>();
        for(int i=0;i<dimension;i++){
            int aleatorio=random.nextInt(2);
            if(aleatorio==0){
                int[] x=new int[1];
                if(buscar(a,b.get(i),x)){
                    hijo.set(x[0],-1);
                    p1.add(i);
                }
            }
        }
        int j=0;
        for(int i=0;i<dimension;i++){
            if(hijo.get(i)==-1){
                hijo.set(i,b.get(p1.get(j++)));
            }
        }
        return hijo;
    }

    /**
     * @brief Realiza el cruce MOC entre dos soluciones.
     * @param a Primer padre.
     * @param b Segundo padre.
     * @param dimension Número de nodos o ciudades en la solución.
     * @param random Objeto Random para generar valores aleatorios.
     * @return ArrayList<Integer> Hijo generado tras el cruce.
     */
    ArrayList<Integer> MOC(ArrayList<Integer> a, ArrayList<Integer> b, int dimension, Random random) {
        ArrayList<Integer> hijo = new ArrayList<>(Collections.nCopies(dimension, -1));
        int p1 = random.nextInt(1, dimension - 2);
        for (int i = 0; i <= p1; i++) {
            hijo.set(i, a.get(i));
        }
        int j = 0;
        for (int i = 0; i < dimension; i++) {
            if (hijo.get(i) == -1) {
                while (j < dimension && hijo.contains(b.get(j))) {
                    j++;
                }
                hijo.set(i, b.get(j));
                j++;
            }
        }
        return hijo;
    }

    /**
     * @brief Busca un valor en una lista y guarda su posición si se encuentra.
     * @param v Lista de enteros donde buscar.
     * @param x Valor a buscar.
     * @param p Arreglo donde se guarda la posición del valor encontrado (si existe).
     * @return boolean `true` si el valor se encuentra en la lista, `false` en caso contrario.
     */
    boolean buscar(ArrayList<Integer> v,int x,int[] p){
        for(int i=0;i<v.size();i++){
            if(v.get(i)==x){
                p[0]=i;
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Realiza un torneo para seleccionar individuos ganadores basándose en su coste.
     * @param ganadores Lista donde se almacenarán los individuos ganadores.
     * @param vap Número de torneos a realizar.
     * @param random Objeto Random para generar valores aleatorios.
     * @param kbest Número de individuos seleccionados para participar en cada torneo.
     * @param pob Población de donde se seleccionan los individuos.
     * @param m Tamaño de la población.
     */
    void torneo(ArrayList<Individuo> ganadores,int vap,Random random,int kbest,Poblacion pob,int m){
        for(int i=0;i<vap;i++) {
            HashSet<Integer> indicesSeleccionados = new HashSet<>();
            ArrayList<Individuo> seleccionados = new ArrayList<>();
            while (indicesSeleccionados.size() < kbest) {
                int indice = random.nextInt(m);
                //Si el índice no está en el conjunto, lo añadimos y agregamos el individuo a la lista
                if (indicesSeleccionados.add(indice)) {
                    seleccionados.add(pob.getIndividuo(indice));
                }
            }
            double mejor=Double.MAX_VALUE;
            int indiceMejor=-1;
            for(int j=0;j<seleccionados.size();j++){
                if(seleccionados.get(j).getCoste()<mejor){
                    mejor=seleccionados.get(j).getCoste();
                    indiceMejor=j;
                }
            }
            Individuo ganador=seleccionados.get(indiceMejor);
            ganadores.add(ganador);
        }
    }

    /**
     * @brief Realiza el cruce de individuos seleccionados para generar descendientes.
     * @param ganadores Lista de individuos seleccionados como padres.
     * @param random Objeto Random para generar valores aleatorios.
     * @param probCruce Probabilidad de realizar el cruce entre dos individuos.
     * @param t Indicador de log (1 para generar log, 0 para no generar).
     * @param contenido StringBuilder donde se guarda el log del proceso.
     * @param cruce Tipo de cruce a realizar ("OX2" o "MOC").
     * @param dimension Tamaño del problema (número de nodos o ciudades).
     * @param matriz Matriz de distancias entre las ciudades.
     * @param descendientes Lista donde se almacenarán los individuos generados (hijos).
     * @return int Número de evaluaciones realizadas durante el proceso de cruce.
     */
    int Cruce(ArrayList<Individuo> ganadores,Random random,int probCruce,int t,StringBuilder contenido,
               String cruce,int dimension,double[][] matriz,ArrayList<Individuo> descendientes){
        int evaluaciones=0;
        for (int i = 0; i < ganadores.size() - 1; i += 2) {
            int a1,a2;
            a1=random.nextInt(ganadores.size());
            while(a1==(a2=random.nextInt(ganadores.size())));
            Individuo padre1 = ganadores.get(a1);
            Individuo padre2 = ganadores.get(a2);
            //Generamos un valor aleatorio para determinar si se cruzan
            if (random.nextDouble() < probCruce) {
                if(t==1) {//Solo para el log
                    contenido.append("Se van a cruzar los individuos: " + "\n");
                    contenido.append(padre1.getSolucion()).append("\n");
                    contenido.append(padre2.getSolucion()).append("\n");
                }
                Individuo hijo1 = new Individuo(), hijo2=new Individuo();
                if (cruce.equals("OX2")) {
                    ArrayList<Integer> sol1=OX2(padre1.getSolucion(), padre2.getSolucion(),dimension,random);
                    hijo1.setSolucion(sol1);
                    hijo1.setCoste(calcularDistanciaTotal(sol1,matriz));
                    evaluaciones++;
                    ArrayList<Integer> sol2=OX2(padre2.getSolucion(), padre1.getSolucion(),dimension,random);
                    hijo2.setSolucion(sol2);
                    hijo2.setCoste(calcularDistanciaTotal(sol2,matriz));
                    evaluaciones++;
                } else if (cruce.equals("MOC")) {
                    ArrayList<Integer> sol1=MOC(padre1.getSolucion(), padre2.getSolucion(),dimension,random);
                    hijo1.setSolucion(sol1);
                    hijo1.setCoste(calcularDistanciaTotal(sol1,matriz));
                    evaluaciones++;
                    ArrayList<Integer> sol2=MOC(padre2.getSolucion(), padre1.getSolucion(),dimension,random);
                    hijo2.setSolucion(sol2);
                    hijo2.setCoste(calcularDistanciaTotal(sol2,matriz));
                    evaluaciones++;
                }
                if(t==1){//Solo para el log
                    contenido.append("Dando lugar a los hijos: "+"\n");
                    contenido.append(hijo1.getSolucion()).append("\n");
                    contenido.append(hijo2.getSolucion()).append("\n");
                }
                descendientes.add(hijo1);
                descendientes.add(hijo2);
            } else {
                //Si no se cruzan, los padres pasan a la siguiente generación
                descendientes.add(padre1);
                descendientes.add(padre2);
            }
        }
        return evaluaciones;
    }

    /**
     * @brief Aplica mutación a los descendientes utilizando el operador 2-opt.
     * @param descendientes Lista de individuos a los que se les puede aplicar mutación.
     * @param random Objeto Random para generar valores aleatorios.
     * @param probMuta Probabilidad de realizar la mutación.
     * @param t Indicador de log (1 para generar log, 0 para no generar).
     * @param contenido StringBuilder donde se guarda el log del proceso.
     * @param dimension Tamaño del problema (número de nodos o ciudades).
     * @param matriz Matriz de distancias entre las ciudades.
     * @return int Número de evaluaciones realizadas durante el proceso de mutación.
     */
    int mutacion(ArrayList<Individuo> descendientes,Random random,int probMuta,int t,StringBuilder contenido,int dimension,
                  double[][] matriz){
        int evaluaciones=0;
        for (Individuo individuo : descendientes) {
            // Genera un número aleatorio entre 0 y 100, y si es menor que probMuta, aplicamos 2-opt
            if (random.nextInt(100) < probMuta) {
                if(t==1) {//Solo para el log
                    contenido.append("Va a mutar el individuo: ").append("\n");
                    contenido.append(individuo.getSolucion()).append("\n");
                }
                // Genera dos posiciones aleatorias para aplicar el 2-opt
                int pos1,pos2;
                pos1 = random.nextInt(dimension);
                while(pos1==(pos2 = random.nextInt(dimension)));
                if(t==1)//Solo para el log
                    contenido.append("Se intercambiaran los valores de las ciudades: "+pos1+" y "+pos2+"\n");
                operador_2opt(individuo.getSolucion(), pos1, pos2);
                individuo.setCoste(calcularDistanciaTotal(individuo.getSolucion(),matriz));
                evaluaciones++;
            }
        }
        return evaluaciones;
    }

    /**
     * @brief Realiza el reemplazo de individuos en la población descendiente, asegurando la preservación de los élites.
     * @param descendientes Lista de individuos descendientes generados tras el cruce y mutación.
     * @param elitismo Número de individuos élite que deben mantenerse en la población.
     * @param kworst Número de individuos seleccionados aleatoriamente para determinar el peor.
     * @param random Objeto Random para generar valores aleatorios.
     * @param t Indicador de log (1 para generar log, 0 para no generar).
     * @param contenido StringBuilder donde se guarda el log del proceso.
     * @param elites Lista de individuos considerados élites.
     */
    void reemplazamiento(ArrayList<Individuo> descendientes,int elitismo,int kworst,Random random,int t,StringBuilder contenido,
                         ArrayList<Individuo> elites) {
        //Reemplazamiento en la población descendiente con elitismo
        boolean[] encElite = new boolean[elitismo]; //Array para verificar si los elites están en la población de descendientes
        //Verificamos si los individuos elite ya están presentes en la población descendiente
        for (int i = 0; i < descendientes.size(); i++) {
            for (int j = 0; j < elitismo; j++) {
                if (descendientes.get(i).equals(elites.get(j))) {
                    encElite[j] = true;
                }
            }
        }
        if (t == 1)
            contenido.append("Buscamos los elites y si no siguen en la poblacion los añadimos reemplazando a los peores individuos").append("\n");
        //En caso de que algún elite no esté presente, lo añadimos reemplazando a los peores
        for (int i = 0; i < elitismo; i++) {
            if (!encElite[i]) {
                if (t == 1)
                    contenido.append("No está el elite,buscamos el peor de entre kworst individuos y los reemplazamos").append("\n");
                //Seleccionamos kworst individuos aleatorios para determinar el peor
                HashSet<Integer> indicesSeleccionados = new HashSet<>();
                while (indicesSeleccionados.size() < kworst) {
                    int index = random.nextInt(descendientes.size());
                    indicesSeleccionados.add(index);
                }

                //Buscamos el individuo con el mayor coste entre los seleccionados
                double peorCoste = Double.NEGATIVE_INFINITY;
                int indicePeor = -1;
                for (int index : indicesSeleccionados) {
                    if (descendientes.get(index).getCoste() > peorCoste) {
                        peorCoste = descendientes.get(index).getCoste();
                        indicePeor = index;
                    }
                }
                if (t == 1)
                    contenido.append("Lo reemplazamos por el individuo con coste: " + descendientes.get(indicePeor).getCoste()).append("\n");
                //Reemplazamos el peor individuo con el elite correspondiente
                descendientes.set(indicePeor, elites.get(i));
            }
        }
    }

    /**
     * @brief Realiza el reemplazo de los peores individuos de la población con nuevos descendientes,
     * actualizando el mejor individuo global si es necesario.
     * @param descendientes Lista de individuos descendientes generados tras el cruce y mutación.
     * @param kworst Número de individuos seleccionados aleatoriamente para determinar el peor.
     * @param random Objeto Random para generar valores aleatorios.
     * @param t Indicador de log (1 para generar log, 0 para no generar).
     * @param contenido StringBuilder donde se guarda el log del proceso.
     * @param m Tamaño de la población.
     * @param poblacion Población actual de individuos.
     * @param mejorGlobal Referencia al mejor individuo global encontrado hasta el momento.
     * @param mejorCosteGlobal Coste del mejor individuo global encontrado hasta el momento.
     * @return Individuo El mejor individuo global actualizado tras el reemplazo.
     */
    public Individuo reemplazamientoEst(ArrayList<Individuo> descendientes,int kworst,Random random,int t,StringBuilder contenido,int m,Poblacion poblacion,
                                        Individuo mejorGlobal,double mejorCosteGlobal) {
        //Reemplazo de los peores individuos mediante torneo de kworst
        for (Individuo hijo : descendientes) {
            HashSet<Integer> indicesPeores = new HashSet<>();
            ArrayList<Individuo> seleccionPeores = new ArrayList<>();

            while (indicesPeores.size() < kworst) {
                int indice = random.nextInt(m);
                if (indicesPeores.add(indice)) {
                    seleccionPeores.add(poblacion.getIndividuo(indice));
                }
            }

            Individuo peor = seleccionPeores.get(0);
            for (int j = 1; j < seleccionPeores.size(); j++) {
                if (seleccionPeores.get(j).getCoste() > peor.getCoste()) {
                    peor = seleccionPeores.get(j);
                }
            }
            if (t == 1)
                contenido.append("El individuo que será reemplazado por el nuevo hijo tiene coste: " + peor.getCoste()).append("\n");

            poblacion.getIndividuos().set(poblacion.getIndividuos().indexOf(peor), hijo);

            if (hijo.getCoste() < mejorCosteGlobal) {
                mejorCosteGlobal = hijo.getCoste();
                mejorGlobal = hijo;
            }
        }
        return mejorGlobal;
    }
    public void mostrarPoblacion(Poblacion poblacion,int m,StringBuilder contenido){
        for(int j=0;j<m;j++){
            Individuo ind=poblacion.getIndividuo(j);
            contenido.append(ind.getSolucion()+"\n");
        }
    }
}