package player;

import game.BoardHelper;

import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class MinMaxImprovedPlayer extends GamePlayer {
    //hemos declarado una variable para almacenar el mejor movimiento a realizar
    private Point mejorMovimiento;
    //Para gestionar los tableros generados por el rival declaro una variable para gestionar los tableros
    //generados por el rival
    private final int vsMark;

    //en el constructor definimos vsMark,que será la marca del rival
    public MinMaxImprovedPlayer(int mark, int depth) {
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
        return "MinMaxImproved Player";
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
    
    private double MiniMax(int[][] padre, int nivel, int mark) {
        if(nivel <= this.depth){//Estoy dentro del nivel permitido
            //Hay movimientos posibles
            if(BoardHelper.hasAnyMoves(padre,mark)){
                ArrayList<Point> movimientos = BoardHelper.getAllPossibleMoves(padre,mark);
                ArrayList<int[][]> hijos = new ArrayList<>();
                //Inserto los tableros en la estructura para guardar los tableros en un fichero
                for(Point m: movimientos){
                    hijos.add(BoardHelper.getNewBoardAfterMove(padre,m,mark));
                }
                //GuardarTablero(hijos,nivel);//se insertan en un fichero de su correspondiente nivel
                if(mark==myMark){
                    double mejorValor=Integer.MIN_VALUE;
                    for(Point movimiento : movimientos){
                        int[][] hijo=BoardHelper.getNewBoardAfterMove(padre,movimiento,myMark);
                        double valorHijo=MiniMax(hijo,nivel+1,vsMark);
                        if(valorHijo>mejorValor){
                            mejorValor=valorHijo;
                            if(nivel==1)
                                mejorMovimiento=movimiento;
                        }
                    }
                    return mejorValor;
                }else{
                    //Al ser un movimiento del contrario no me interesa su movimiento,solo el valor
                    double mejorValor=Integer.MAX_VALUE;
                    for(Point movimiento : movimientos){
                        int[][] hijo=BoardHelper.getNewBoardAfterMove(padre,movimiento,vsMark);
                        double valorHijo=MiniMax(hijo,nivel+1,myMark);
                        if(valorHijo<mejorValor){
                            mejorValor=valorHijo;
                        }
                    }
                    return mejorValor;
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
            MiniMax(board, 1,myMark);
            return mejorMovimiento;
        } else {
            return null;
        }
    }
}
