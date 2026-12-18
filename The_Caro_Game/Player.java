/**
 * One participant: has a name, a running score, and (for the current game)
 * a side: a symbol (X or O) and an id used to mark cells on the board.
 */
public class Player
{
    private String name;
    private String symbol;
    private int id;
    private int score;

    public Player(String name) {
        this.name = name;
        this.symbol = "";
        this.id = 0;
        this.score = 0;
    }

    public Player(String name, String symbol, int id) {
        this(name);
        setSide(symbol, id);
    }

    public void setSide(String symbol, int id) {
        this.symbol = symbol;
        this.id = id;
    }

    public void addWin() {
        score++;
    }

    public String getName() {
        return name;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getId() {
        return id;
    }

    public int getScore() {
        return score;
    }
    
    public void resetScore() {
        score = 0;
    }
}