package model;

public class WinChecker {
    public static boolean hasWon(boolean[][] marked){
        int rows = marked.length;
        int cols = marked[0].length;

        for(int row = 0; row < rows; row++){
            boolean win = true;
            for(int col = 0; col < cols; col++){
                if(!marked[row][col]){
                    win = false;
                    break;
                }
            }
            if(win){
                return true;
            }
        }

        for(int col = 0; col < cols; col++){
            boolean win = true;
            for(int row = 0; row < rows; row++){
                if(!marked[row][col]){
                    win = false;
                    break;
                }
            }
            if(win){
                return true;
            }
        }

        boolean diagonalWin = true;

        for(int i = 0; i < Math.min(rows,cols); i++){
            if(!marked[i][i]){
                diagonalWin = false;
                break;
            }
        }
        if(diagonalWin){
            return true;
        }

        diagonalWin = true;

        for(int i = 0; i < Math.min(rows,cols); i++){
            if(!marked[i][cols - 1 -i]){
                diagonalWin = false;
                break;
            }
        }
        return diagonalWin;
    }
}
