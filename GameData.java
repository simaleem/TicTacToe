import java.awt.*;

public class GameData
{
    public static int numRedSquares = 0;
    public static int numBlueSquares = 0;
    public static final int RED = 0;
    public static final int BLUE = 1;
    public boolean squareAdded = false;

    private static char[][] grid = {
            {'.',' ','.',' ','.',' ','.',' ','.',' ','.'},
            {' ',' ',' ',' ',' ',' ',' ',' ',' ',' ',' '},
            {'.',' ','.',' ','.',' ','.',' ','.',' ','.'},
            {' ',' ',' ',' ',' ',' ',' ',' ',' ',' ',' '},
            {'.',' ','.',' ','.',' ','.',' ','.',' ','.'},
            {' ',' ',' ',' ',' ',' ',' ',' ',' ',' ',' '},
            {'.',' ','.',' ','.',' ','.',' ','.',' ','.'},
            {' ',' ',' ',' ',' ',' ',' ',' ',' ',' ',' '},
            {'.',' ','.',' ','.',' ','.',' ','.',' ','.'},
            {' ',' ',' ',' ',' ',' ',' ',' ',' ',' ',' '},
            {'.',' ','.',' ','.',' ','.',' ','.',' ','.'},
    };

    public char[][] getGrid()
    {
        return grid;
    }

    public int getGridRows(){
        return grid.length;
    }

    public int getGridCols(){
        return grid[0].length;
    }
    public static void reset()
    {
        grid = new char[9][9];
        for(int x = 0; x<9; x++){
            for(int y = 0; y<9; y++){
                if(x%2 == 0 && y == 0){
                    grid[x][y] = '.';
                }
                else{
                    grid[x][y] = ' ';
                }
            }
        }
        numRedSquares = 0;
        numBlueSquares = 0;
       // squareAdded = false;
    }
    public void setBox(int row, int col, char player) {
        if(player == 'B'){
            grid[row][col] = 'C';
            numBlueSquares++;
           // squareAdded = true;
        }
        if(player == 'R'){
            grid[row][col] = 'D';
            numRedSquares++;
           // squareAdded = true;
        }
    }
    public boolean isSquare(int r, int c, char player)
    {
        if(grid[r + 1][c] != ' ' && grid[r - 1][c] != ' ' && grid[r][c + 1] != ' ' && grid[r][c - 1] != ' ' ){
            /*if(player == 'B'){
                grid[r][c] = 'C';
            }
            else if(player == 'R'){
                grid[r][c] = 'D';
            }*/
        //    squareAdded = true;
            return true;
        }
       // squareAdded = false;
        return false;
    }

    public int winner() {
        int count = 0;
        int red = 0;
        int blue = 0;
        //loop through whole board see if no empties
        for (int r = 0; r < grid.length; r++) {
            {
                for (int c = 0; c < grid[0].length; c++) {
                    if (grid[r][c] == 'C' || grid[r][c] == 'D') {
                        if(grid[r][c] == 'C' )
                            blue++;
                        else
                            red++;
                        count++;
                    }
                }
            }
        }
        //16 is num empties???
        if (count == 25) {
            if (red > blue) {
                return RED;
            } else {
                return BLUE;
            }
        }

        //then check which had more squares
        //each color should be given a point system or smth

        return -1;
    }
}
