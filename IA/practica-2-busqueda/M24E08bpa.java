package mouserun.mouse;

import java.util.*;

import mouserun.game.Mouse;
import mouserun.game.Grid;
import mouserun.game.Cheese;


public class M24E08bpa extends Mouse {
    //Estructuras de la primera parte(explorar
    private final HashMap<Pair<Integer, Integer>, Grid> celdasVisitadas;
    private final Stack<Grid> pilaMovimientos;
    //Estructuras de la segunda parte(búsqueda)
    private final HashMap<Pair<Integer,Integer>,Node> cerradas;
    private final LinkedList<Node> abiertas;
    private final LinkedList<Grid> camino;
    //Estructuras multiagente
    private final HashMap<Pair<Integer, Integer>, Grid> bombas;

    //Para el conteo correcto de las casillas
    private final HashMap<Pair<Integer,Integer>,Grid> totalVisitadas;
    /**
     * Constructor (Puedes modificar el nombre a tu gusto).
     */
    public M24E08bpa() {
        super("Ratonando");
        celdasVisitadas = new HashMap<>();
        pilaMovimientos = new Stack<>();
        cerradas = new HashMap<>();
        abiertas = new LinkedList<>();
        camino = new LinkedList<>();
        bombas =new HashMap<>();
        totalVisitadas=new HashMap<>();
    }
    /*
     *Creo una clase nodo,siguiendo el procedimiento en teoría del tema 3,creo también las estructuras
     * para mantener los nodos abiertos y los nodos cerrados,además una estructura para almacenar el camino
     * construido
     */
    class Node{
        public final Grid actual;
        public final Grid padre;

        private Node(Grid a, Grid p){
            this.actual=a;
            this.padre=p;
        }

        public Grid getActual() {
            return actual;
        }
        public Grid getPadre(){
            return padre;
        }
    }
    /*
     * El método move cambia un poco,si el queso está en una casilla no visitada,tendrá que explorar,ya
     * que no sabe como llegar a ese punto,por el contrario,si el queso aparece en una casilla que
     * ha sido previamente visitada,si la estructura camino está vacía
     * entonces llama a BPA(Búsqueda primero en anchura),para construir el camino
     * y almacenarlo en su respectiva estructura,hay otro caso más,si la estructura camino no está vacía
     * entonces lo que hará es llamar a la función continuarcamino,que se limita a sacar la siguiente casilla
     * del camino y devolver el movimiento que el ratón tiene que hacer para llegar a esta.
     */
    @Override
    public int move(Grid currentGrid, Cheese cheese) {
        //Compruebo si la celda actual ha sido previamente visitada
        if(!totalVisitadas.containsKey(new Pair(currentGrid.getX(),currentGrid.getY()))){
            totalVisitadas.put(new Pair(currentGrid.getX(),currentGrid.getY()),currentGrid);
            this.incExploredGrids();
        }
        if(!celdasVisitadas.containsKey(new Pair(currentGrid.getX(),currentGrid.getY()))){
            celdasVisitadas.put(new Pair(currentGrid.getX(),currentGrid.getY()),currentGrid);
        }
        if(cheese.getX()==currentGrid.getX() && cheese.getY()==currentGrid.getY()+1 && currentGrid.canGoUp()) {
            pilaMovimientos.add(currentGrid);
            return Mouse.UP;
        }
        else if(cheese.getX()==currentGrid.getX() && cheese.getY()==currentGrid.getY()-1 && currentGrid.canGoDown()) {
            pilaMovimientos.add(currentGrid);
            return Mouse.DOWN;
        }
        else if(cheese.getX()==currentGrid.getX()+1 && cheese.getY()==currentGrid.getY() && currentGrid.canGoRight()) {
            pilaMovimientos.add(currentGrid);
            return Mouse.RIGHT;
        }
        else if(cheese.getX()==currentGrid.getX()-1 && cheese.getY()==currentGrid.getY() && currentGrid.canGoLeft()) {
            pilaMovimientos.add(currentGrid);
            return Mouse.LEFT;
        }
        if(!celdasVisitadas.containsKey(new Pair(cheese.getX(),cheese.getY()))) {
            //Chequeo qué posibles movimientos hay, mirando si cada dirección es accesible y nueva
            if (currentGrid.canGoUp() && !visitada(currentGrid, Mouse.UP)) {
                pilaMovimientos.add(currentGrid);
                return Mouse.UP;
            }
            if (currentGrid.canGoRight() && !visitada(currentGrid, Mouse.RIGHT)) {
                pilaMovimientos.add(currentGrid);
                return Mouse.RIGHT;
            }
            if (currentGrid.canGoDown() && !visitada(currentGrid, Mouse.DOWN)) {
                pilaMovimientos.add(currentGrid);
                return Mouse.DOWN;
            }
            if (currentGrid.canGoLeft() && !visitada(currentGrid, Mouse.LEFT)) {
                pilaMovimientos.add(currentGrid);
                return Mouse.LEFT;
            }
            //Si se ejecuta el método hasta esta línea, debo volver hacia atrás
            Grid vueltaAtras = pilaMovimientos.pop();//Obtengo la dirección del camino de vuelta
            if (currentGrid.getX() < vueltaAtras.getX())
                return Mouse.RIGHT;
            else if (currentGrid.getX() > vueltaAtras.getX())
                return Mouse.LEFT;
            else if (currentGrid.getY() < vueltaAtras.getY())
                return Mouse.UP;
            else return Mouse.DOWN;
        }else {//el queso está en una casilla visitada
            //si el camino está vacío lo construyo
            if(camino.isEmpty()){
                BPA(currentGrid,cheese);
            }
            //sigo con el resto del camino que me queda
            return continuarCamino(currentGrid);
        }
    }
    /*
     * Esta es una función que usaremos más tarde en BPA,que se limita a generar los sucesores de un nodo dado
     * para esto calculamos cada una de las posibles posiciones que pueden ser sucesoras de se nodo,
     * y después para cada una de estos posibles sucesores compruebo si se puede acceder a la casilla,
     * si ya la he visitado y además si no está en cerradas,es decir,una casilla accesible que haya sido
     * generada pero no haya sido expandida,si esta condición se cumple obtengo la casilla,creo un nuevo,nodo
     * donde el padre es la casilla que estoy procesando actualmente y el sucesor de esta es el posible sucesor
     * cuya condición en el if se ha cumplido.
     */
    public void generaSucesores(Node procesando){
        Pair<Integer,Integer> arriba=new Pair<>(procesando.actual.getX(),procesando.actual.getY()+1);
        Pair<Integer,Integer> abajo=new Pair<>(procesando.actual.getX(),procesando.actual.getY()-1);
        Pair<Integer,Integer> izquierda=new Pair<>(procesando.actual.getX()-1,procesando.actual.getY());
        Pair<Integer,Integer> derecha=new Pair<>(procesando.actual.getX()+1,procesando.actual.getY());
        //si no es objetivo genero sucesores
        if(procesando.actual.canGoUp() && celdasVisitadas.containsKey(arriba) && !cerradas.containsKey(arriba)){
            Grid sucesor=celdasVisitadas.get(arriba);
            Node nuevo=new Node(sucesor,procesando.actual);
            abiertas.add(nuevo);
        }
        if(procesando.actual.canGoDown() && celdasVisitadas.containsKey(abajo) && !cerradas.containsKey(abajo)){
            Grid sucesor=celdasVisitadas.get(abajo);
            abiertas.add(new Node(sucesor,procesando.actual));
        }
        if(procesando.actual.canGoLeft() && celdasVisitadas.containsKey(izquierda) && !cerradas.containsKey(izquierda)){
            Grid sucesor=celdasVisitadas.get(izquierda);
            abiertas.add(new Node(sucesor,procesando.actual));
        }
        if(procesando.actual.canGoRight() && celdasVisitadas.containsKey(derecha) && !cerradas.containsKey(derecha)){
            Grid sucesor=celdasVisitadas.get(derecha);
            abiertas.add(new Node(sucesor,procesando.actual));
        }
    }
    /*
     * Comiendo a procesar los nodos desde la casilla del queso,hasta las casilla del raton,inserto el primer
     * nodo en abiertas,y a partir de aqui lo qe hago es entrar en un bucle,que lo que hace es extraer el
     * primer nodo de abiertas,lo inserta en certradas y comprueba si es el objetivo,que en este caso sería
     * la posición del ratón,comprueba si este es el nodo objetivo,si no es el objetivo llama a generar
     * sucesores,si es objetivo entonces construye el camino a partir del padre del nodo con el que se ha hecho
     * la comprobación,y asi sucesivamente con los demás.
     */
    public void BPA(Grid currentGrid, Cheese cheese){
        //comienzo procesamiento en la posicion del queso
        Grid inicial = celdasVisitadas.get(new Pair(cheese.getX(),cheese.getY()));
        abiertas.add(new Node(inicial,null));
        while(!abiertas.isEmpty()) {
            //tomo el primer nodo abierto
            Node procesando = abiertas.pollFirst();
            //lo cierro
            if (procesando != null) {
                cerradas.put(new Pair(procesando.actual.getX(), procesando.actual.getY()), procesando);
                //compruebo si el recién cerrado es objetivo (pos raton)
                if (procesando.actual.getX() == currentGrid.getX() && procesando.actual.getY() == currentGrid.getY()) {
                    while (procesando.padre != null) {//uno mediante padres objetivo con inicial
                        camino.add(procesando.padre);
                        procesando = cerradas.get(new Pair<>(procesando.padre.getX(), procesando.padre.getY()));
                    }
                }
                generaSucesores(procesando);
            }
        }
    }

    /*
     * Simplemente extraigo la siguiente casilla del camino,añado a la pila de movimientos mi casilla actual
     * para poder posteriormente volver hacia atrás,compruebo cual es la posición del ratón respecto de la
     * casilla siguiente para realizar el movimiento que situe al ratón en esa casilla
     */
    public Integer continuarCamino(Grid currentGrid){
        if(!bombas.containsKey(new Pair<>(currentGrid.getX(),currentGrid.getY()))&&optimoBomba(currentGrid)){
            bombas.put(new Pair(currentGrid.getX(),currentGrid.getY()),currentGrid);
            return Mouse.BOMB;
        }else {
            Grid siguiente = camino.pollFirst();
            pilaMovimientos.add(currentGrid);
            if (currentGrid.getX() == siguiente.getX() + 1 && currentGrid.getY() == siguiente.getY()) {
                return Mouse.LEFT;
            }
            if (currentGrid.getX() == siguiente.getX() - 1 && currentGrid.getY() == siguiente.getY()) {
                return Mouse.RIGHT;
            }
            if (currentGrid.getX() == siguiente.getX() && currentGrid.getY() == siguiente.getY() + 1) {
                return Mouse.DOWN;
            }
            if (currentGrid.getX() == siguiente.getX() && currentGrid.getY() == siguiente.getY() - 1) {
                return Mouse.UP;
            }
            return 0;
        }
    }
    //borro las estructuras de la búsqueda para construir otro camino.
    @Override
    public void newCheese() {
        camino.clear();
        cerradas.clear();
        abiertas.clear();
    }
    //En este caso es multiagente por lo que debemos implementar este método
    //Arreglar el error,porque si el queso esta en una visitada,el ratón intentará explorarla y se quedará en bucle
    //No borro celdas visitadas y añado un mapa a la pila de mapas
    @Override
    public void respawned() {
        camino.clear();
        abiertas.clear();
        cerradas.clear();
        pilaMovimientos.clear();
        celdasVisitadas.clear();
    }
    public boolean visitada(Grid casilla, int direccion) {
        int x = casilla.getX();
        int y = casilla.getY();

        switch (direccion) {
            case UP:
                y += 1;
                break;

            case DOWN:
                y -= 1;
                break;

            case LEFT:
                x -= 1;
                break;

            case RIGHT:
                x += 1;
                break;
        }
        Pair par = new Pair(x, y);
        return celdasVisitadas.containsKey(par);
    }
    class Pair<U, V> {

        public final U first;       // el primer campo de un par
        public final V second;      // el segundo campo de un par

        // Construye un nuevo par con valores especificados
        private Pair(U first, V second) {
            this.first = first;
            this.second = second;
        }

        @Override
        // Verifica que el objeto especificado sea "igual a" el objeto actual o no
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }

            if (o == null || getClass() != o.getClass()) {
                return false;
            }

            Pair<?, ?> pair = (Pair<?, ?>) o;

            // llamar al método `equals()` de los objetos subyacentes
            if (!first.equals(pair.first)) {
                return false;
            }
            return second.equals(pair.second);
        }

        @Override
        // Calcula el código hash de un objeto para admitir tablas hash
        public int hashCode() {
            // usa códigos hash de los objetos subyacentes
            return 31 * first.hashCode() + second.hashCode();
        }

        @Override
        public String toString() {
            return "(" + first + ", " + second + ")";
        }

    }
    /*
     * Método en el que elegimos si poner la bomba o no,nuestra estrategia es que si se pueden ir por 3 direcciones
     * distintas o más es un buen punto para poner la bomba
     */
    boolean optimoBomba(Grid casilla){
        int c=0;
       if(casilla.canGoRight()){
           c++;
       }
       if(casilla.canGoLeft()){
           c++;
       }
       if(casilla.canGoDown()){
           c++;
       }
       if(casilla.canGoUp()){
           c++;
       }
       if(c>=3){
           return true;
       }else{
           return false;
       }
    }
} // class MXXA04A
