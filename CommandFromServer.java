import java.io.Serializable;

public class CommandFromServer implements Serializable
{
    // The command being sent to the client
    private int command;
    // Text data for the command
    private String data ="";

    // Command list
    public static final int CONNECTED_AS_X=0;
    public static final int CONNECTED_AS_O=1;
    public static final int B_TURN=2;
    public static final int R_TURN=3;
    public static final int MOVE=4;
    public static final int B_WINS=5;
    public static final int R_WINS=6;
    public static final int TIE=7;
    public static final int RESTART=8;
    public static final int DISCONNECT = 9;
    public static final int DONTSWAP = 10;


    public int row;
    public int col;
    public char player;


    public CommandFromServer(int command, String data) {
        this.command = command;
        this.data = data;
    }

    public CommandFromServer(int command, int row, int col, char player) {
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
