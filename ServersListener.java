import java.awt.*;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

/*public class ServersListener implements Runnable
{
    private ObjectInputStream is;
    private ObjectOutputStream os;

    // Stores the which player this listener is for
    private char player;

    // static data that is shared between both listeners
    private static char turn = 'B';
    private static GameData gameData = new GameData();
    private static ArrayList<ObjectOutputStream> outs = new ArrayList<>();


    public ServersListener(ObjectInputStream is, ObjectOutputStream os, char player) {
        this.is = is;
        this.os = os;
        this.player = player;
        outs.add(os);
    }

    @Override
    public void run() {
        try
        {
            while(true)
            {
                CommandFromClient cfc = (CommandFromClient) is.readObject();

                if(cfc.getCommand() == CommandFromClient.RESTART)
                {

                    GameData.reset();
                    sendCommand(new CommandFromServer(CommandFromServer.RESTART, ""));
                    sendCommand(new CommandFromServer(CommandFromServer.B_TURN, ""));
                }
                // handle the received command
                if(cfc.getCommand()==CommandFromClient.MOVE &&
                        turn==player && gameData.winner() != 0
                        && gameData.winner() != 1)
                {
                    System.out.println("move sent");
                    // pulls data for the move from the data field
                    String data=cfc.getData();
                    int c = data.charAt(0) - '0';
                    int r = data.charAt(1) - '0';

                    // if the move is invalid it, do not process it
                    if(gameData.getGrid()[r][c]!=' ' || gameData.getGrid()[r][c] == '.') {
                        System.out.println("move invalid");
                        continue;
                    }

                    // changes the server side game board
                    gameData.getGrid()[r][c] = player;

                    // sends the move out to both players
                    sendCommand(new CommandFromServer(CommandFromServer.MOVE,data));

                    //check this idk
                    //  if(!gameData.squareAdded) {
                    changeTurn();
                    // }
                    checkGameOver();
                }
            }
        }
        catch(Exception e)
        {
            sendCommand(new CommandFromServer(CommandFromServer.DISCONNECT, null));
            sendCommand(new CommandFromServer(CommandFromServer.DISCONNECT,""));
            e.printStackTrace();
        }
    }

    public void changeTurn()
    {
        if(turn == 'R')
            turn = 'B';
        else
            turn = 'R';
        for(ObjectOutputStream o:outs)
        {
            try
            {
                if(turn == 'R')
                    o.writeObject(new CommandFromServer(CommandFromServer.R_TURN,null));
                else
                    o.writeObject(new CommandFromServer(CommandFromServer.B_TURN,null));

            }catch (Exception ex)
            {
                ex.printStackTrace();
            }
        }

    }
    public void checkGameOver()
    {
        int command = -1;
        if(gameData.winner() == 0)
        {
            command =  CommandFromServer.R_WINS;
            turn = 'R';
        }
        else if(gameData.winner() == 1)
        {
            command= CommandFromServer.B_WINS;
            turn = 'R';
        }
        if(command != -1)
        {
            for(ObjectOutputStream o:outs)
            {
                try
                {
                    o.writeObject(new CommandFromServer(command,null));

                }catch (Exception ex)
                {
                    ex.printStackTrace();
                }
            }
        }

    }
    public void sendCommand(CommandFromServer cfs)
    {
        // Sends command to both players
        for (ObjectOutputStream o : outs) {
            try {
                o.writeObject(cfs);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}*/

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Arrays;

public class ServersListener implements Runnable
{
    private ObjectInputStream is;
    private ObjectOutputStream os;

    // Stores the which player this listener is for
    private char player;

    // static data that is shared between both listeners
    private static char turn = 'B';
    private static GameData gameData = new GameData();
    private static ArrayList<ObjectOutputStream> outs = new ArrayList<>();


    public ServersListener(ObjectInputStream is, ObjectOutputStream os, char player) {
        this.is = is;
        this.os = os;
        this.player = player;
        outs.add(os);
    }

    @Override
    public void run() {
        try
        {
            while(true)
            {

                CommandFromClient cfc = (CommandFromClient) is.readObject();


                // handle the received command
                if(cfc.getCommand()==CommandFromClient.MOVE &&
                        turn==player && gameData.winner() != 0
                        && gameData.winner() != 1 && cfc.getCommand()!=CommandFromClient.RESTART)
                {
                   // System.out.println("recieved in server");
                    // pulls data for the move from the data field
                    String data=cfc.getData();

//                    if(data.length() > 3)
//                    {
//                        if(data.charAt(0) == '1' && data.charAt(1) == '0')
//                        {
//                            int c = data.charAt(0) - '0';
//                            int r = data.charAt(2) - '0';
//                        }
//                    }
//
//                    int c = data.charAt(0) - '0';
//                    int r = data.charAt(1) - '0';

                    int c = cfc.col;
                    int r = cfc.row;

                    System.out.println(c + " " +r);
                    // if the move is invalid it, do not process it
                    if(gameData.getGrid()[r][c]!=' ' && gameData.getGrid()[r][c]!='.')
                        continue;

                    // changes the server side game board
                    gameData.getGrid()[r][c] = player;

                    // sends the move out to both players
                    sendCommand(new CommandFromServer(CommandFromServer.MOVE, r,c, player));

                    // changes the turn and checks to see if the game is over

                    for (int row = 1; row < gameData.getGridRows(); row+=2) {
                        for (int col = 1; col < gameData.getGridRows(); col+=2) {
                            if( gameData.getGrid()[row][col] == ' ' && gameData.isSquare(row, col, player))
                            {
                                if(turn == 'B'){
                                    gameData.setBox(row, col, 'B');
                                }
                                else if(turn == 'R'){
                                    gameData.setBox(row, col, 'R');
                                }
                            }
                        }
                    }

                    checkGameOver();
                    if(gameData.winner() == -1)
                        changeTurn();

                }
                else if(cfc.getCommand()==CommandFromClient.RESTART){
                    GameData.reset();
                    System.out.println(Arrays.deepToString(gameData.getGrid()));

                    sendCommand(new CommandFromServer(CommandFromServer.RESTART, null));
                    //sendCommand(new CommandFromServer(CommandFromServer.X_TURN, null));
                    if(turn == 'B'){
                        sendCommand(new CommandFromServer(CommandFromServer.B_TURN, null));
                    }
                    else if(turn == 'R'){
                        sendCommand(new CommandFromServer(CommandFromServer.B_TURN, null));
                    }
                }

                else if(cfc.getCommand()==CommandFromClient.DONTSWAP){
                    if(turn == 'B'){
                        sendCommand(new CommandFromServer(CommandFromServer.R_TURN, null));
                        turn = 'R';
                    }
                    else if(turn == 'R'){
                        sendCommand(new CommandFromServer(CommandFromServer.B_TURN, null));
                        turn = 'B';
                    }
                }
            }
        }
        catch(Exception e)
        {
            sendCommand(new CommandFromServer(CommandFromServer.DISCONNECT, null));
            e.printStackTrace();
        }
    }

    public void changeTurn()
    {
        /*boolean blue = false;
        boolean red = false;
        // changes the turn
        for(int r = 0; r< gameData.getGridRows(); r++){
            for(int c = 0; c< gameData.getGridCols(); c++){
                if(gameData.getGrid()[r][c] == 'C')
                {
                    red = false;
                    blue = true;
                }
                else if(gameData.getGrid()[r][c] == 'D')
                {
                    blue = false;
                    red = true;
                }
            }
        }
        if(blue){
            sendCommand(new CommandFromServer(CommandFromServer.B_TURN, null));
        }
        else if(red){
            sendCommand(new CommandFromServer(CommandFromServer.R_TURN, null));
        }*/
        //else{
            if(turn=='B')
                turn = 'R';
            else
                turn ='B';

            // informs both client of the new player turn
            if (turn == 'B')
                sendCommand(new CommandFromServer(CommandFromServer.B_TURN, null));
            else
                sendCommand(new CommandFromServer(CommandFromServer.R_TURN, null));
        //}
    }

    public void checkGameOver()
    {
        int command = -1;
        System.out.println(gameData.winner() + " won");
        if(gameData.winner() == 0){
            command = CommandFromServer.R_WINS;
        }
        else if(gameData.winner() == 1)
            command = CommandFromServer.B_WINS;

        // if the game ended, informs both clients of the game's end state
        if(command!=-1 ) {
            sendCommand(new CommandFromServer(command, null));
        }

    }
    public void sendCommand(CommandFromServer cfs)
    {
        // Sends command to both players
        for (ObjectOutputStream o : outs) {
            try {
                o.writeObject(cfs);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}


