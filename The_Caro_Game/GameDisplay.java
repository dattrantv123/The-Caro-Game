import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Write a description of class GameDisplay here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class GameDisplay extends JFrame
{
    private JButton[][] buttons;
    private JLabel statusLabel;
    private JButton resetButton;
    private JButton changePlayersButton;
    private DefaultListModel<String> scoreModel;

    public GameDisplay(int size) {
        setTitle("The Caro Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Thanh trạng thái phía trên
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        statusLabel = new JLabel("Turn X");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));

        resetButton = new JButton("Reset");
        resetButton.setFocusPainted(false);

        changePlayersButton = new JButton("Players...");
        changePlayersButton.setFocusPainted(false);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttonPanel.add(changePlayersButton);
        buttonPanel.add(resetButton);

        topPanel.add(statusLabel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);
        
        // Lưới bàn cờ
        JPanel boardPanel = new JPanel(new GridLayout(size, size));
        buttons = new JButton[size][size];

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                JButton btn = new JButton("");
                btn.setFont(new Font("Arial", Font.BOLD, 20));
                btn.setBackground(Color.WHITE);
                btn.setFocusPainted(false);
                btn.setMargin(new Insets(0, 0, 0, 0));
                btn.setActionCommand(r + "," + c);

                buttons[r][c] = btn;
                boardPanel.add(btn);
            }
        }

        boardPanel.setPreferredSize(new Dimension(600, 600));
        add(boardPanel, BorderLayout.CENTER);

        // Danh sách người chơi và điểm số (bên phải)
        scoreModel = new DefaultListModel<String>();
        JList<String> scoreList = new JList<String>(scoreModel);
        scoreList.setFont(new Font("Arial", Font.PLAIN, 14));
        scoreList.setFocusable(false);
        JScrollPane scroll = new JScrollPane(scoreList);
        scroll.setBorder(BorderFactory.createTitledBorder("Players"));
        scroll.setPreferredSize(new Dimension(200, 600));
        add(scroll, BorderLayout.EAST);

        pack();
        setLocationRelativeTo(null);
    }

    public void setCellClickListener(ActionListener listener) {
        for (int r = 0; r < buttons.length; r++) {
            for (int c = 0; c < buttons[r].length; c++) {
                buttons[r][c].addActionListener(listener);
            }
        }
    }

    public void setResetListener(ActionListener listener) {
        resetButton.addActionListener(listener);
    }
    
    public void setChangePlayersListener(ActionListener listener) {
        changePlayersButton.addActionListener(listener);
    }

    // Shows every registered player with their score; marks the two who are playing. */
    public void showScores(List<Player> all, Player playerX, Player playerO) {
        scoreModel.clear();
        for (Player p : all) {
            String side = (p == playerX) ? "[X] " : (p == playerO) ? "[O] " : "      ";
            scoreModel.addElement(side + p.getName() + " : " + p.getScore());
        }
    }

    public void markCell(Move move) {
        int r = move.getRow();
        int c = move.getCol();
        Player p = move.getPlayer();

        buttons[r][c].setText(p.getSymbol());
        buttons[r][c].setForeground(p.getId() == 1 ? Color.RED : Color.BLUE);
    }

    public void setStatus(String text) {
        statusLabel.setText(text);
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Game Over", JOptionPane.INFORMATION_MESSAGE);
    }

    public void resetBoardUI() {
        for (int r = 0; r < buttons.length; r++) {
            for (int c = 0; c < buttons[r].length; c++) {
                buttons[r][c].setText("");
            }
        }
    }

    /**
     * Shows a dialog asking who plays X and who plays O. The user may also add
     * new players, which are appended to the given list.
     * Returns {playerX, playerO}, or null if the user cancelled.
     */
    public Player[] askPlayers(List<Player> roster) {
        final JDialog dialog = new JDialog(this, "Choose players", true);
        final JComboBox<Player> xBox = new JComboBox<Player>();
        final JComboBox<Player> oBox = new JComboBox<Player>();
        final Player[][] result = new Player[1][];

        ListCellRenderer<Object> renderer = new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(list, value, index, sel, focus);
                if (value instanceof Player) {
                    Player p = (Player) value;
                    setText(p.getName() + "  (" + p.getScore() + " pts)");
                }
                return this;
            }
        };
        xBox.setRenderer(renderer);
        oBox.setRenderer(renderer);
        fillCombos(xBox, oBox, roster, null, null);

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        form.add(new JLabel("Plays X:"));
        form.add(xBox);
        form.add(new JLabel("Plays O:"));
        form.add(oBox);

        JButton addBtn = new JButton("Add player...");
        JButton cancelBtn = new JButton("Cancel");
        JButton startBtn = new JButton("Start");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(addBtn);
        buttons.add(cancelBtn);
        buttons.add(startBtn);

        dialog.setLayout(new BorderLayout());
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(startBtn);

        addBtn.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(dialog, "Player name:");
            if (name == null || name.trim().isEmpty()) return;
            name = name.trim();
            Player found = null;
            for (Player p : roster) {
                if (p.getName().equalsIgnoreCase(name)) found = p;
            }
            if (found == null) {
                found = new Player(name);
                roster.add(found);
            }
            Player x = (Player) xBox.getSelectedItem();
            Player o = (Player) oBox.getSelectedItem();
            if (x == null) x = found;
            else if (o == null || o == x) o = found;
            fillCombos(xBox, oBox, roster, x, o);
        });
        cancelBtn.addActionListener(e -> dialog.dispose());
        startBtn.addActionListener(e -> {
            Player x = (Player) xBox.getSelectedItem();
            Player o = (Player) oBox.getSelectedItem();
            if (x == null || o == null || x == o) {
                JOptionPane.showMessageDialog(dialog,
                        "Pick two different players (use \"Add player...\" if needed).");
                return;
            }
            result[0] = new Player[] { x, o };
            dialog.dispose();
        });

        dialog.pack();
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);   // modal: blocks until closed
        return result[0];
    }

    private void fillCombos(JComboBox<Player> xBox, JComboBox<Player> oBox,
                            List<Player> roster, Player selX, Player selO) {
        xBox.removeAllItems();
        oBox.removeAllItems();
        for (Player p : roster) {
            xBox.addItem(p);
            oBox.addItem(p);
        }
        if (selX != null) xBox.setSelectedItem(selX);
        if (selO != null) oBox.setSelectedItem(selO);
        else if (selX == null && roster.size() >= 2) oBox.setSelectedIndex(1);
    }
}