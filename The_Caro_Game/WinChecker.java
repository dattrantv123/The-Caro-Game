
/**
 * Write a description of class WinChecker here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class WinChecker
{
    // Kiểm tra 4 hướng: Ngang, Dọc, Chéo chính, Chéo phụ
    public static boolean checkWin(int[][] grid, Move lastMove) {
        int row = lastMove.getRow();
        int col = lastMove.getCol();
        int playerId = lastMove.getPlayer().getId();

        int[][] directions = {
            {0, 1},  // Ngang
            {1, 0},  // Dọc
            {1, 1},  // Chéo xuống phải
            {1, -1}  // Chéo xuống trái
        };

        for (int[] dir : directions) {
            int count = 1;
            count += countOneSide(grid, row, col, dir[0], dir[1], playerId);
            count += countOneSide(grid, row, col, -dir[0], -dir[1], playerId);

            if (count >= 5) {
                return true;
            }
        }
        return false;
    }

    private static int countOneSide(int[][] grid, int r, int c, int dRow, int dCol, int playerId) {
        int count = 0;
        int size = grid.length;
        int nextR = r + dRow;
        int nextC = c + dCol;

        while (nextR >= 0 && nextR < size && nextC >= 0 && nextC < size
                && grid[nextR][nextC] == playerId) {
            count++;
            nextR += dRow;
            nextC += dCol;
        }
        return count;
    }
}