import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class TTTClientsListener implements Runnable
{
    private ObjectInputStream is = null;
    private ObjectOutputStream os = null;
    private TTTFrame frame = null;

    public TTTClientsListener(ObjectInputStream is,
                              ObjectOutputStream os,
                              TTTFrame frame) {
        this.is = is;
        this.os = os;
        this.frame = frame;

    }

    @Override
    public void run() {
        try
        {
            while(true)
            {
                CommandFromServer cfs = (CommandFromServer)is.readObject();

                // processes the received command
                if(cfs.getCommand() == CommandFromServer.B_TURN) {
                    frame.setTurn('B');
                }
                else if(cfs.getCommand() == CommandFromServer.R_TURN) {
                    frame.setTurn('R');
                }
//                else if(cfs.getCommand() == CommandFromServer.DONTSWAP)
//                {
//                    //do i need smth here
//
//                }
                else if(cfs.getCommand() == cfs.MOVE)
                {
                    //System.out.println("recieved in client " + frame.getGameData().squareAdded);
                   // String data = cfs.getData();
                    // pulls data for the move from the data field
//                    int c = data.charAt(0) - '0';
//                    int r = data.charAt(1) - '0';
                    int c = cfs.col;
                    int r = cfs.row;

                    System.out.println(c + " " +r);

                    // changes the board and redraw the screen
                    frame.makeMove(c,r, cfs.player);
                    frame.updateScoreBoard();
                    /*if(frame.getSquareBool()){

                    }*/
                    frame.repaint();
                }
                else if(cfs.getCommand() == CommandFromServer.B_WINS)
                {
                    System.out.println("b received WIN");
                    frame.setText("Blue wins! (Right click to Restart)");
                    //frame.res = true;
                    frame.repaint();
                }
                else if(cfs.getCommand() == CommandFromServer.R_WINS)
                {
                    System.out.println("r received WIN");
                    frame.setText("Red wins! (Right click to Restart)");
                    //frame.res = true;
                    frame.repaint();
                }
                else if(cfs.getCommand()==CommandFromServer.RESTART){
                    frame.restart();
                    frame.res = false;
                }
                else if(cfs.getCommand()==CommandFromServer.DISCONNECT){
                    frame.closing();
                }
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }


}