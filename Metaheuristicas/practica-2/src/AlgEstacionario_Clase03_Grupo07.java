import java.util.*;

public class AlgEstacionario_Clase03_Grupo07 {


    /**
     * @brief Implementa el algoritmo evolutivo estacionario.
     * @param random Objeto Random para generar valores aleatorios.
     * @param k Número de candidatos en el torneo para selección de padres.
     * @param matriz Matriz de distancias entre las ciudades.
     * @param dimension Dimensión del problema del viajante (número de ciudades).
     * @param cruce Tipo de operador de cruce a utilizar (por ejemplo, OX2 o MOC).
     * @param iteraciones Máximo número de evaluaciones permitidas.
     * @param tiempo Límite de tiempo en milisegundos.
     * @param kbest Número de mejores individuos a seleccionar en los torneos.
     * @param kworst Número de peores individuos considerados en reemplazamiento.
     * @param probCruce Probabilidad de cruce (en porcentaje).
     * @param probMuta Probabilidad de mutación (en porcentaje).
     * @param por Porcentaje de la población inicial generado con heurística greedy.
     * @param m Tamaño de la población.
     * @param contenido StringBuilder para registrar los logs del proceso.
     * @return La población final obtenida tras completar el proceso estacionario.
     */
    public Poblacion AlgoritmoEstacionario(Random random, int k, double[][] matriz, int dimension, String cruce,
                                           int iteraciones, int tiempo, int kbest, int kworst,
                                           int probCruce, int probMuta, double por, int m, StringBuilder contenido) {
        int evaluaciones = 0;
        Utilidades utils = new Utilidades();
        contenido.append("Generamos la poblacion inicial").append("\n");
        Poblacion poblacion = utils.generarPoblacionInicial(m, random, dimension, matriz, k, por);
        Individuo mejorGlobal = null;
        double mejorCosteGlobal = Double.MAX_VALUE;
        long startTimer;
        double tiempoTranscurrido = 0;
        int t=0;

        while (evaluaciones < iteraciones && tiempoTranscurrido < tiempo) {
            startTimer = System.currentTimeMillis();
            t++;
            if(t==1)
                contenido.append("Seleccionamos a los padres").append("\n");
            //Seleccinamos los padres mediante 2 torneos
            ArrayList<Individuo> padres=new ArrayList<>(2);
            utils.torneo(padres,2,random,kbest,poblacion,m);
            if(t==1){//Enseñamos los padres en el log(han ganado el torneo)
                contenido.append("Los padres son: ").append("\n");
                contenido.append(padres.get(0).getSolucion()).append("\n");
                contenido.append(padres.get(1).getSolucion()).append("\n");
            }
            //Cruzamos los padres
            ArrayList<Individuo> descendientes = new ArrayList<>(2);
            int s1=utils.Cruce(padres,random,probCruce,t,contenido,cruce,dimension,matriz,descendientes);
            //Mutamos los individuos
            int s2=utils.mutacion(descendientes,random,probMuta,t,contenido,dimension,matriz);
            evaluaciones=evaluaciones+s1+s2;
            if(t==1)//Solo para el log
                contenido.append("Pasamos al reemplazamiento").append("\n");
            //Reemplazo de los peores individuos mediante torneo de kworst y obtenemos el mejor individuo hasta ahora
            mejorGlobal = utils.reemplazamientoEst(descendientes,kworst,random,t,contenido,m,poblacion,mejorGlobal,mejorCosteGlobal);
            mejorCosteGlobal = mejorGlobal.getCoste();
            contenido.append("El mejor inviduo en la generacion ").append(t).append(" tiene coste: "+mejorCosteGlobal+"\n");
            tiempoTranscurrido += System.currentTimeMillis() - startTimer;
        }
        //Enseñar la población final en el log
        utils.mostrarPoblacion(poblacion,m,contenido);
        if (mejorGlobal != null) {
            contenido.append("Mejor individuo final con coste: "+mejorGlobal.getCoste()).append("\n");
        }
        return poblacion;
    }
}
