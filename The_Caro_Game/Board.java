
/**
 * Write a description of class Board here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class Board
{
    public static final int SIZE = 15;
    public static final int EMPTY = 0;
    private int[][] grid;

    public Board() {
        grid = new int[SIZE][SIZE];
        reset();
    }

    public void reset() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                grid[r][c] = EMPTY;
            }
        }
    }

    public boolean placeMove(Move move) {
        int r = move.getRow();
        int c = move.getCol();

        if (r < 0 || r >= SIZE || c < 0 || c >= SIZE) {
            return false;
        }
        if (grid[r][c] != EMPTY) {
            return false;
        }

        grid[r][c] = move.getPlayer().getId();
        return true;
    }

    public boolean checkWin(Move lastMove) {
        return WinChecker.checkWin(grid, lastMove);
    }
    
    public boolean isFull() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (grid[r][c] == EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }
}