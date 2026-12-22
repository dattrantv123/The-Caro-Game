import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Write a description of class Game here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class Game
{
    private Board board;
    private GameDisplay ui;
    private List<Player> roster;
    private Player playerX;
    private Player playerO;
    private Player currentPlayer;
    private boolean gameOver;

    public Game() {
        board = new Board();
        ui = new GameDisplay(Board.SIZE);
        roster = new ArrayList<Player>();

        // Phải chọn người chơi trước khi bắt đầu; hủy thì thoát.
        Player[] chosen = ui.askPlayers(roster);
        if (chosen == null) {
            System.exit(0);
        }
        applyPlayers(chosen);

        initEvents();
        ui.setStatus("Turn: " + currentPlayer.getName() + " (" + currentPlayer.getSymbol() + ")");
        ui.showScores(roster, playerX, playerO);
        ui.setVisible(true);
    }
    
    private void applyPlayers(Player[] chosen) {
        playerX = chosen[0];
        playerO = chosen[1];
        playerX.setSide("X", 1);
        playerO.setSide("O", 2);
        currentPlayer = playerX;
        gameOver = false;
    }

    private void changePlayers() {
        Player[] chosen = ui.askPlayers(roster);
        if (chosen == null) return;       // hủy: giữ nguyên ván hiện tại
        
        // Người rời ván không còn mang ký hiệu cũ
        if (playerX != null) playerX.setSide("", 0);
        if (playerO != null) playerO.setSide("", 0);
        
        applyPlayers(chosen);
        board.reset();
        ui.resetBoardUI();
        ui.setStatus("Turn: " + currentPlayer.getName() + " (" + currentPlayer.getSymbol() + ")");
        ui.showScores(roster, playerX, playerO);
    }

    private void initEvents() {
        ui.setChangePlayersListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                changePlayers();
            }
        });

        ui.setCellClickListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (gameOver) return;

                String[] coords = e.getActionCommand().split(",");
                int row = Integer.parseInt(coords[0]);
                int col = Integer.parseInt(coords[1]);

                handleMove(row, col);
            }
        });

        ui.setResetListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetGame();
            }
        });
    }

    private void handleMove(int row, int col) {
        Move move = new Move(row, col, currentPlayer);

        if (!board.placeMove(move)) {
            return;
        }
        
        ui.markCell(move);

        if (board.checkWin(move)) {
            gameOver = true;
            ui.setStatus(currentPlayer.getName() + " WINS!");
            ui.showMessage("Congratulations! " + currentPlayer.getName() + " wins!");
            
            currentPlayer.addWin();
            ui.showScores(roster, playerX, playerO);
            
            restartGame();
            return;
        }

        if (board.isFull()) {
            gameOver = true;
            ui.setStatus("Draw!");
            ui.showMessage("The board is full and Redraw!");
            restartGame();
            return;
        }

        currentPlayer = (currentPlayer == playerX) ? playerO : playerX;
        ui.setStatus("Turn: " + currentPlayer.getName() + " (" + currentPlayer.getSymbol() + ")");
    }

    public void restartGame() {
        board.reset();
        ui.resetBoardUI();
        currentPlayer = playerX;
        gameOver = false;
        ui.setStatus("Turn: " + currentPlayer.getName() + " (" + currentPlayer.getSymbol() + ")");
    }
    
    private void resetGame() {
        for (Player p : roster) {
            p.resetScore();
        }
        restartGame();
        ui.showScores(roster, playerX, playerO);   // cập nhật bảng điểm bên phải
    }

    public static void main(String[] args) {
        new Game();
    }
}