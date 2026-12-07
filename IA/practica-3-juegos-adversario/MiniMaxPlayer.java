package player;

import game.BoardHelper;
import java.io.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class MiniMaxPlayer extends GamePlayer {
    //hemos declarado una variable para almacenar el mejor movimiento a realizar
    private Point mejorMovimiento;
    //Para gestionar los tableros generados por el rival declaro una variable para gestionar los tableros
    //generados por el rival
    private int vsMark;
    //en el constructor definimos vsMark,que será la marca del rival
    public MiniMaxPlayer(int mark, int depth) {
        super(mark, depth);
        if(mark==1)
            vsMark=2;
        else
            vsMark=1;
    }

    @Override
    public boolean isUserPlayer() {
        return false;
    }

    @Override
    public String playerName() {
        return "MiniMax Player";
    }
    /*
     * Método para guardar todos los tableros generados en un fichero,se generarán tantos ficheros como
     * niveles,en cada fichero se guardarán todos los tableros generados en un nivel
     */
    private void GuardarTablero(ArrayList<int[][]> tableros, int nivel) {
        String fileName = "Tableros de nivel_" + nivel + ".txt";
        try (FileWriter fileWriter = new FileWriter(fileName)) {
            int n=1;
            for(int[][] h : tableros){
                fileWriter.write("Tablero " + n + ": ");
                n++;
                fileWriter.write("\n");
                for (int[] row : h) {
                    for (int cell : row) {
                        fileWriter.write(cell + " ");
                    }
                    fileWriter.write("\n");
                }
                fileWriter.write("\n");
            }
            System.out.println("Board saved to: " + fileName);
        } catch (IOException e) {
            System.out.println("Error saving board: " + e.getMessage());
        }
    }
    /*
     * El método MiniMax lo que hace primero es una comprobación de que estamos en el nivel de profundidad
     * permitido,si es así comprobamos si hay movimientos,si hay movimientos,claculamos los movimientos
     * y los tableros para guardarlos en un fichero,lo siguiente es que dependiendo del turno del jugador
     * calcularemos el valor MiniMax y según MAX devolveremos el mayor y según MIN el menor,en MAX si
     * además de ser el mayor nos encontramos en el nivel 1 nos quedaremos con el movimiento que lleva
     * a ese valor,en MIN con saber el valor es suficiente,si no hay movimientos permitidos comprobamos
     * si es tablero final,y si nos pasamos del nivel de profundidad comprobamos si es tablero final
     * o si no lo es devolvemos el valor de la función heurística.
     */
    private Integer MiniMax(int[][] padre, int nivel, int mark){
        if(nivel <= this.depth){//Estoy dentro del nivel permitido
            //Hay movimientos posibles
            if(BoardHelper.hasAnyMoves(padre,mark)){
                ArrayList<Point> movimientos = BoardHelper.getAllPossibleMoves(padre,mark);
                ArrayList<int[][]> hijos = new ArrayList<>();
                //Inserto los tableros en la estructura para guardar los tableros en un fichero
                for(Point m: movimientos){
                    hijos.add(BoardHelper.getNewBoardAfterMove(padre,m,mark));
                }
                GuardarTablero(hijos,nivel);//se insertan en un fichero de su correspondiente nivel
                if(mark==myMark){
                    int mejorValor=Integer.MIN_VALUE;
                    for(Point movimiento : movimientos){
                        int[][] hijo=BoardHelper.getNewBoardAfterMove(padre,movimiento,myMark);
                        int valorHijo=MiniMax(hijo,nivel+1,vsMark);
                        if(valorHijo>mejorValor){
                            mejorValor=valorHijo;
                            if(nivel==1)
                                mejorMovimiento=movimiento;
                        }
                    }
                    return mejorValor;
                }else{
                    //Al ser un movimiento del contrario no me interesa su movimiento,solo el valor
                    int mejorValor=Integer.MAX_VALUE;
                    for(Point movimiento : movimientos){
                        int[][] hijo=BoardHelper.getNewBoardAfterMove(padre,movimiento,vsMark);
                        int valorHijo=MiniMax(hijo,nivel+1,myMark);
                        if(valorHijo<mejorValor){
                            mejorValor=valorHijo;
                        }
                    }
                    return mejorValor;
                }
            }else{//Estoy dentro de nivel permitido pero no hay movimientos(Compruebo si es tablero final)
                int ganador=compruebaTablero(padre);
                if(ganador>=0){
                    return ganador;
                }
            }
        }else{//He pasado la profundidad permitida
            int ganador=compruebaTablero(padre);
            if(ganador==-1) {
                return BoardHelper.getPlayerStoneCount(padre, myMark) -
                        BoardHelper.getPlayerStoneCount(padre, vsMark);
            }
        }
        return 0;
    }
    private Integer compruebaTablero(int [][] tablero){
        int ganador=BoardHelper.getWinner(tablero);
        if(ganador==myMark)
            return Integer.MAX_VALUE;
        else if(ganador==vsMark)
            return Integer.MIN_VALUE;
        else if(ganador == 0)
            return 0;
        else return -1;
    }
    /*
     * Método que se usa cada vez que le toca el turno al jugador,importante devolver el mejorMovimiento,
     * que se guarda en la variable del mismo nombre,si esque el jugador puede realizar algún movimiento,
     * también es importante que si se pueden realizar movimientos se llame a la función minimax pasandole
     * como parámetro la marca de MAX
     */
    @Override
    public Point play(int[][] board) {
        mejorMovimiento=null;
        if (BoardHelper.hasAnyMoves(board, myMark)) {
            MiniMax(board, 1,myMark);
            return mejorMovimiento;
        } else {
            return null;
        }
    }
}