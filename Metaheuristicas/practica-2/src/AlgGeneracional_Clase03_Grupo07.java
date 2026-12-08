import jdk.jshell.execution.Util;

import java.util.*;

public class AlgGeneracional_Clase03_Grupo07 {

    /**
     * @brief Implementa el algoritmo evolutivo generacional.
     * @param random Objeto Random para generar valores aleatorios.
     * @param k Número de candidatos en el torneo para selección de padres.
     * @param matriz Matriz de distancias entre las ciudades.
     * @param dimension Dimensión del problema del viajante (número de ciudades).
     * @param cruce Tipo de operador de cruce a utilizar (por ejemplo, OX2 o MOC).
     * @param iteraciones Máximo número de evaluaciones permitidas.
     * @param tiempo Límite de tiempo en milisegundos.
     * @param kbest Número de mejores individuos a seleccionar en los torneos.
     * @param kworst Número de peores individuos considerados en reemplazamiento.
     * @param elitismo Número de individuos élite que se preservan entre generaciones.
     * @param probCruce Probabilidad de cruce (en porcentaje).
     * @param probMuta Probabilidad de mutación (en porcentaje).
     * @param por Porcentaje de la población inicial generado con heurística greedy.
     * @param m Tamaño de la población.
     * @param contenido StringBuilder para registrar los logs del proceso.
     * @return La población final obtenida tras completar el proceso generacional.
     */
    Poblacion AlgGeneracional(Random random, int k,double[][] matriz,int dimension,String cruce,int iteraciones,int tiempo,int kbest,
                              int kworst,int elitismo,int probCruce,int probMuta,double por,int m,StringBuilder contenido){
        //Inicializacion
        int t=0;
        Utilidades utils = new Utilidades();
        //Generamos la población inicial
        contenido.append("Generamos la poblacion inicial"+"\n");
        Poblacion pob=utils.generarPoblacionInicial(m,random,dimension,matriz,k,por);
        int evaluaciones=m;
        ArrayList<Individuo> elites=new ArrayList<>(elitismo);
        long startTimer;
        double transcurrido=0;
        while(evaluaciones<iteraciones&&transcurrido<tiempo){
            t++;
            startTimer=System.currentTimeMillis();
            elites.clear();
            if(t==1)//Solo para el log
                contenido.append("Realizamos el torneo").append("\n");
            //Ordenamos los individuos por su coste (de menor a mayor)
            ArrayList<Individuo> sortedIndividuos = new ArrayList<>(pob.getIndividuos());
            sortedIndividuos.sort(Comparator.comparingDouble(Individuo::getCoste));
            //Seleccionamos los elites(los mejores)
            for(int i=0;i<elitismo;i++){
                elites.add(sortedIndividuos.get(i));
            }
            contenido.append("En la generación ").append(t).append(" el elite es: ").append(elites.getFirst().getCoste()).append("\n");
            //Seleccionamos los individuos que se van a cruzar(torneo)
            ArrayList<Individuo> ganadores=new ArrayList<>(m);
            utils.torneo(ganadores,m,random,kbest,pob,m);

            //Cruzamos los invidivuos que han ganado el torneo
            ArrayList<Individuo> descendientes = new ArrayList<>(m);
            int s1=utils.Cruce(ganadores,random,probCruce,t,contenido,cruce,dimension,matriz,descendientes);
            //Mutamos los individuos
            int s2=utils.mutacion(descendientes,random,probMuta,t,contenido,dimension,matriz);
            evaluaciones=evaluaciones+s2+s1;//Sumamos las evaluaciones solo de los nuevos individuos
            if(t==1)//Solo para el log
                contenido.append("Pasamos al reemplazamiento"+"\n");
            //Reemplazamiento
            utils.reemplazamiento(descendientes,elitismo,kworst,random,t,contenido,elites);
            //Actualizamos la población
            pob.setIndividuos(descendientes);
            transcurrido += System.currentTimeMillis() - startTimer;
        }
        //Enseñar la población final en el log
        contenido.append("Poblacion final: ").append("\n");
        utils.mostrarPoblacion(pob,m,contenido);

        //Obtengo el mejor individuo de la poblacion final que se ha obtenido
        Individuo mejorIndividuo = Collections.min(pob.getIndividuos(), Comparator.comparingDouble(Individuo::getCoste));
        contenido.append("Mejor individuo final con coste: ").append(mejorIndividuo.getCoste()).append("\n");
        return pob;
    }

}
