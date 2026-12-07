package player;

import game.BoardHelper;

import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class AlfaBetaPlayer extends GamePlayer {
    //hemos declarado una variable para almacenar el mejor movimiento a realizar
    private Point mejorMovimiento;
    //Para gestionar los tableros generados por el rival declaro una variable para gestionar los tableros
    //generados por el rival
    private final int vsMark;

    //en el constructor definimos vsMark,que será la marca del rival
    public AlfaBetaPlayer(int mark, int depth) {
        super(mark, depth);
        if (mark == 1)
            vsMark = 2;
        else
            vsMark = 1;
    }

    @Override
    public boolean isUserPlayer() {
        return false;
    }

    @Override
    public String playerName() {
        return "AlfaBeta Player";
    }

    /*
     * Método para guardar todos los tableros generados en un fichero,se generarán tantos ficheros como
     * niveles,en cada fichero se guardarán todos los tableros generados en un nivel
     */
    private void GuardarTablero(ArrayList<int[][]> tableros, int nivel) {
        String fileName = "Tableros de nivel_" + nivel + ".txt";
        try (FileWriter fileWriter = new FileWriter(fileName)) {
            int n = 1;
            for (int[][] h : tableros) {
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
     * Realiza la misma función que el método MiniMax recibe dos parámetros más alfa,que deberá estar
     * inicializado a un valor muy pequeño y beta,inicializado a un valor muy grande,el único cambio
     * es que en vez de tener una variable mejorValor,modificaremos los valores de alfa y beta,
     * comparandolos con el valor del hijo,si este es mayor en MAX se actualizará alfa y lo contrario para
     * beta,si los valores de alfa y beta se cruzan podaremos la rama.En MAX devolveremos el valor de alfa
     * y en MIN el valor de beta.
     */
    private double AlfaBeta(int[][] padre, int nivel, int mark,double alfa,double beta) {
        if(nivel <= this.depth){//Estoy dentro del nivel permitido
            //Hay movimientos posibles
            if(BoardHelper.hasAnyMoves(padre,mark)){
                ArrayList<Point> movimientos = BoardHelper.getAllPossibleMoves(padre,mark);
                if(mark==myMark){
                    for(Point movimiento : movimientos){
                        int[][] hijo=BoardHelper.getNewBoardAfterMove(padre,movimiento,myMark);
                        double valorHijo=AlfaBeta(hijo,nivel+1,vsMark,alfa,beta);
                        if(valorHijo>alfa){
                            alfa=valorHijo;
                            if(nivel==1)
                                mejorMovimiento=movimiento;
                        }
                        if (beta <= alfa) {
                            break; // Podar rama
                        }
                    }
                    return alfa;
                }else{
                    //Al ser un movimiento del contrario no me interesa su movimiento,solo el valor
                    for(Point movimiento : movimientos){
                        int[][] hijo=BoardHelper.getNewBoardAfterMove(padre,movimiento,vsMark);
                        double valorHijo=AlfaBeta(hijo,nivel+1,myMark,alfa,beta);
                        if(valorHijo<beta){
                            beta=valorHijo;
                        }
                        if (beta <= alfa) {
                            break; // Podar rama
                        }
                    }
                    return beta;
                }
            }else{//Estoy dentro de nivel permitido pero no hay movimientos(Compruebo si es tablero final)
                int ganador=compruebaTablero(padre);
                if(ganador>0){
                    return ganador;
                }
            }
        }else{//He pasado la profundidad permitida
            int ganador=compruebaTablero(padre);
            if(ganador==-1) {
                return porcentajeMovimientos(padre) + porcentajeFichas(padre);
            }
        }
        return 0;
    }

    private double porcentajeFichas(int [][] tablero){
        double fichas= (double) BoardHelper.getPlayerStoneCount(tablero, myMark) /BoardHelper.getTotalStoneCount(tablero);
        return 0.5*fichas;
    }
    private double porcentajeMovimientos(int [][] tablero){
        ArrayList<Point> m_mios=BoardHelper.getAllPossibleMoves(tablero,myMark);
        ArrayList<Point> m_cont=BoardHelper.getAllPossibleMoves(tablero,vsMark);
        double m=(double)m_mios.size()/((double)m_mios.size()+m_cont.size());
        return 0.5*m;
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
            AlfaBeta(board, 1,myMark,Integer.MIN_VALUE,Integer.MAX_VALUE);
            return mejorMovimiento;
        } else {
            return null;
        }
    }
}
