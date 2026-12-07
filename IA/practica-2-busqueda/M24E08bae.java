package mouserun.mouse;

import java.util.*;

import mouserun.game.Mouse;
import mouserun.game.Grid;
import mouserun.game.Cheese;

public class M24E08bae extends Mouse {
    //Estructuras de la primera parte(explorar
    private final HashMap<Pair<Integer, Integer>, Grid> celdasVisitadas;
    private final Stack<Grid> pilaMovimientos;
    //Estructuras de la segunda parte(búsqueda)
    private final HashMap<Pair<Integer,Integer>,Node> cerradas;
    private final PriorityQueue<Node> abiertas;
    private final LinkedList<Grid> camino;
    //Estructuras multiagente
    private final HashMap<Pair<Integer, Integer>, Grid> bombas;

    //Para el conteo correcto de las casillas
    private final HashMap<Pair<Integer,Integer>,Grid> totalVisitadas;
    /**
     * Constructor (Puedes modificar el nombre a tu gusto).
     */
    public M24E08bae() {
        super("Mouslonso");
        celdasVisitadas = new HashMap<>();
        pilaMovimientos = new Stack<>();
        cerradas = new HashMap<>();
        abiertas = new PriorityQueue<>();
        camino = new LinkedList<>();
        bombas=new HashMap<>();
        totalVisitadas=new HashMap<>();
    }
    /*
     *Creo una clase nodo,siguiendo el procedimiento en teoría del tema 3,para saber cual es el padre
     * de cada nodo y así poder construir el camino,necesitamos que herede de la clase Comparable y que
     * incluya el método compareTo para mantener la lista de abiertas ordenadas por heurística.
     */
    class Node implements Comparable<Node>{
        public final Grid actual;
        public final Grid padre;
        public final float coste;
        public final float heuristica;

        private Node(Grid a, Grid p, float c, float h){
            this.actual=a;
            this.padre=p;
            this.coste=c;
            this.heuristica=h;
        }

        public Grid getActual() {
            return actual;
        }

        public Grid getPadre() {
            return padre;
        }

        public float getCoste() {
            return coste;
        }

        public float getHeuristica() {
            return heuristica;
        }

        @Override
        public int compareTo(Node o) {
            float dif=(this.coste+this.heuristica)-(o.coste+o.heuristica);
            if(dif<=0) return -1;
            return 1;
        }
    }
    /*
     * El método move cambia un poco,si el queso está en una casilla no visitada,tendrá que explorar,ya
     * que no sabe como llegar a ese punto,por el contrario,si el queso aparece en una casilla que
     * ha sido previamente visitada,si la estructura camino está vacía
     * entonces llama a Aestrella,para construir el camino
     * y almacenarlo en su respectiva estructura,hay otro caso más,si la estructura camino no está vacía
     * entonces lo que hará es llamar a la función continuarcamino,que se limita a sacar la siguiente casilla
     * del camino y devolver el movimiento que el ratón tiene que hacer para llegar a esta.
     */
    @Override
    public int move(Grid currentGrid, Cheese cheese) {
        //Compruebo si la celda procesando había sido previamente visitada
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

        //Si el queso cae en una casilla no visitada,exploro
        if(!celdasVisitadas.containsKey(new Pair(cheese.getX(),cheese.getY()))) {
            //Compruebo cual será el posible movimiento para explorar,priorizando las no visitadas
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
            Grid vueltaAtras = pilaMovimientos.pop();
            if (currentGrid.getX() < vueltaAtras.getX())
                return Mouse.RIGHT;
            else if (currentGrid.getX() > vueltaAtras.getX())
                return Mouse.LEFT;
            else if (currentGrid.getY() < vueltaAtras.getY())
                return Mouse.UP;
            else return Mouse.DOWN;
        }else {
            if(camino.isEmpty()){
                //Si el camino está vacío lo construyo(BAEstrella)
                BAEstrella(currentGrid,cheese);
            }
            //sigo con el resto de camino que me queda
            return continuarCamino(currentGrid);
        }
    }
    /*
     * Esta es una función que usaremos más tarde en Aestrella,que se limita a generar los sucesores de un nodo dado
     * para esto calculamos cada una de las posibles posiciones que pueden ser sucesoras de se nodo,
     * y después para cada una de estos posibles sucesores compruebo si se puede acceder a la casilla,
     * si ya la he visitado y además si no está en cerradas,es decir,una casilla accesible que haya sido
     * generada pero no haya sido expandida,si esta condición se cumple obtengo la casilla,creo un nuevo,nodo
     * donde el padre es la casilla que estoy procesando actualmente,calculo tambien la heurística y calculamos
     * el coste,dado que estamos usando una priorityqueue los nodos en abiertas estarán ordenados por heurística
     * de forma que el que esté más a la izquierda será el que tenga menor valor.
     */
    public void generaSucesores(Node procesando,Grid currentGrid,Cheese cheese){
        Pair<Integer,Integer> arriba=new Pair<>(procesando.actual.getX(),procesando.actual.getY()+1);
        Pair<Integer,Integer> abajo=new Pair<>(procesando.actual.getX(),procesando.actual.getY()-1);
        Pair<Integer,Integer> izquierda=new Pair<>(procesando.actual.getX()-1,procesando.actual.getY());
        Pair<Integer,Integer> derecha=new Pair<>(procesando.actual.getX()+1,procesando.actual.getY());
        if(procesando.actual.canGoUp() && celdasVisitadas.containsKey(arriba) &&
                !cerradas.containsKey(arriba)){
            int sucesorX = procesando.actual.getX();
            int sucesorY = procesando.actual.getY()+1;
            Grid sucesor = celdasVisitadas.get(new Pair(sucesorX,sucesorY));
            float heuristica =  Math.abs(cheese.getX() - currentGrid.getX()) + Math.abs(cheese.getY() - currentGrid.getY());
            abiertas.add(new Node(sucesor,procesando.actual,procesando.coste+1,heuristica));
        }
        if(procesando.actual.canGoDown() && celdasVisitadas.containsKey(abajo) &&
                !cerradas.containsKey(abajo)){
            int sucesorX = procesando.actual.getX();
            int sucesorY = procesando.actual.getY()-1;
            Grid sucesor =celdasVisitadas.get(new Pair(sucesorX,sucesorY));
            float heuristica = Math.abs(cheese.getX() - currentGrid.getX()) + Math.abs(cheese.getY() - currentGrid.getY());
            abiertas.add(new Node(sucesor,procesando.actual,procesando.coste+1,heuristica));
        }
        if(procesando.actual.canGoLeft() && celdasVisitadas.containsKey(izquierda) &&
                !cerradas.containsKey(izquierda)){
            int sucesorX = procesando.actual.getX()-1;
            int sucesorY= procesando.actual.getY();
            Grid sucesor=celdasVisitadas.get(new Pair(sucesorX,sucesorY));
            float heuristica =  Math.abs(cheese.getX() - currentGrid.getX()) + Math.abs(cheese.getY() - currentGrid.getY());
            abiertas.add(new Node(sucesor,procesando.actual,procesando.coste+1,heuristica));
        }
        if(procesando.actual.canGoRight() &&
                celdasVisitadas.containsKey(derecha) &&
                !cerradas.containsKey(derecha)){
            int sucesorX = procesando.actual.getX()+1;
            int sucesorY= procesando.actual.getY();
            Grid sucesor=celdasVisitadas.get(new Pair(sucesorX,sucesorY));
            float heuristica =  Math.abs(cheese.getX() - currentGrid.getX()) + Math.abs(cheese.getY() - currentGrid.getY());
            abiertas.add(new Node(sucesor,procesando.actual,procesando.coste+1,heuristica));
        }
    }
    /*
     * Comienzo a procesar los nodos desde la casilla del queso,hasta las casilla del raton,inserto el primer
     * nodo en abiertas,calculo la heurística de el nodo inicial,para la heurística usaremos una
     * aplicación del teorema de pitágoras en geometría,usaremos la formula de la distancia
     * que es la raíz cuadrada de la suma de las diferencias de x e y al cuadrado,para el coste,
     * empezará en 0 en el nodo inicial y por cada nivel de celdas expandidas se le suma uno al coste,
     * a partir de aqui lo que hacemos es entrar en un bucle,que lo que hace es extraer el
     * primer nodo de abiertas,lo inserta en certradas y comprueba si es el objetivo,que en este caso sería
     * la posición del ratón,comprueba si este es el nodo objetivo,si no es el objetivo llama a generar
     * sucesores,si es objetivo entonces construye el camino a partir del padre del nodo con el que se ha hecho
     * la comprobación,y asi sucesivamente con los demás.
     */
    public void BAEstrella(Grid currentGrid, Cheese cheese){
        //comienzo procesamiento en la posicion del queso
        Grid inicial = celdasVisitadas.get(new Pair(cheese.getX(),cheese.getY()));
        float heuristica = (float)Math.sqrt(Math.pow(cheese.getX()-currentGrid.getX(),2)+
                Math.pow(cheese.getY()-currentGrid.getY(),2));
        float coste=0;
        abiertas.add(new Node(inicial,null,coste,heuristica));
        while(!abiertas.isEmpty()){
            //tomo el primer nodo abierto
            Node procesando = abiertas.poll();
            //lo cierro
            cerradas.put(new Pair(procesando.actual.getX(),procesando.actual.getY()),procesando);
            //compruebo si el recién cerrado es objetivo (pos raton)
            if(procesando.actual.getX() == currentGrid.getX() && procesando.actual.getY() == currentGrid.getY()){
                //si es objetivo construyo el camino mediante los padres de cada nodo
                while (procesando.padre != null) {//uno mediante padres objetivo con inicial
                        camino.add(procesando.padre);
                        procesando = cerradas.get(new Pair<>(procesando.padre.getX(), procesando.padre.getY()));
                }
            }
            //si no es objetivo genero sucesores
            generaSucesores(procesando,currentGrid,cheese);
        }
    }

    /*
     * Simplemente extraigo la siguiente casilla del camino,añado a la pila de movimientos mi casilla actual
     * para poder posteriormente volver hacia atrás,compruebo cual es la posición del ratón respecto de la
     * casilla siguiente para realizar el movimiento que situe al ratón en esa casilla
     */
    public Integer continuarCamino(Grid currentGrid){
        if(!bombas.containsKey(new Pair<>(currentGrid.getX(),currentGrid.getY()))&&optimoBomba(currentGrid)) {
            bombas.put(new Pair(currentGrid.getX(), currentGrid.getY()), currentGrid);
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
    //borro las estructuras de la búsqueda para construir otro camino
    @Override
    public void newCheese() {
        camino.clear();
        cerradas.clear();
        abiertas.clear();
    }
    //Al ser monoagente no tenemos en cuenta otros ratones por lo que no implementamos este método
    @Override
    public void respawned() {
        camino.clear();
        abiertas.clear();
        cerradas.clear();
        pilaMovimientos.clear();
        celdasVisitadas.clear();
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
        // Verifica que el objeto especificado sea "igual a" el objeto procesando o no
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
} // class MXXA04A
