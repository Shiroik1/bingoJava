package model;

import java.util.*;

public class BingoCard {
    private int size;

    private int[][] board;
    private boolean[][] marked;

    public BingoCard(int size){
        this.size = size;

        board = new int[size][size];
        marked = new boolean[size][size];

        generateBoard();
        markFreeCell();
    }

    private void generateBoard(){
        List<Integer> numbers = new ArrayList<>();

        for(int i = 1; i <= 75; i++){
            numbers.add(i);
        }

        Collections.shuffle(numbers);

        int index = 0;

        for(int row = 0; row < size; row++){
            for(int col = 0; col < size; col++){
                if(isFreeCell(row, col)){
                    continue;
                }

                board[row][col] = numbers.get(index);
                index++;

            }
        }
    }

    private void markFreeCell(){
        int center = size / 2;
        marked[center][center] = true;
    }

    private boolean isFreeCell(int row, int col){
        return row == size / 2 && col == size / 2;
    }

    public void markCell(int row, int col){
        marked[row][col] = true;
    }

    public int[][] getBoard(){
        return board;
    }

    public boolean[][] getMarked(){
        return marked;
    }

    public boolean hasBingo(){
        return WinChecker.hasWon(marked);
    }

}
