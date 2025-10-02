import java.io.Serializable;

public class CommandFromClient implements Serializable
{
    // The command being sent to the server
    private int command;
    // Text data for the command
    private String data ="";
    public int row;
    public int col;
    public char player;

    // Command list
    public static final int MOVE    =0;
    public static final int RESTART =1;
    public static final int DONTSWAP = 2;

    public CommandFromClient(int command, String data) {
        this.command = command;
        this.data = data;
    }
    public CommandFromClient(int command, int row, int col, char player) {
        this.command = command;
        this.player = player;
        this.row = row;
        this.col = col;
    }

    public int getCommand() {
        return command;
    }

    public String getData() {
        return data;
    }
}
