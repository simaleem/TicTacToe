import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.ObjectOutputStream;

public class TTTFrame extends JFrame implements MouseListener {
    // Display message
    private String text = "";
    private String score = "";
    // the letter you are playing as
    private char player;
    public boolean res = false;
    // stores all the game data
    private GameData gameData = null;
    // output stream to the server
    ObjectOutputStream os;
    char turn;
    Thread t2 = new Thread();

    public TTTFrame(GameData gameData, ObjectOutputStream os, char player) {
        super("TTT Game");
        // sets the attributes
        this.gameData = gameData;
        this.os = os;
        this.player = player;
        turn = player;

        // adds a KeyListener to the Frame
        addMouseListener(this);

        // makes closing the frame close the program
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        // Set initial frame message
        if (player == 'B')
            setText("Waiting for Player 2 to Connect");

        setSize(900, 900);
        setResizable(false);
        setAlwaysOnTop(true);
        setVisible(true);
    }

    public void paint(Graphics g) {
        // draws the background
        g.setColor(Color.GRAY);
        g.fillRect(0, 0, getWidth(), getHeight());

        // draws the display text to the screen
        g.setColor(Color.BLACK);
        g.setFont(new Font("Times New Roman", Font.BOLD, 30));
        g.drawString(text, 20, 70);

        g.setFont(new Font("Times New Roman", Font.BOLD, 20));
        g.drawString(score,20,110);

        for (int r = 0; r < gameData.getGridRows(); r++) {
            for (int c = 0; c < gameData.getGridCols(); c++) {
                if (gameData.getGrid()[r][c] == '.') {
                    g.setColor(Color.BLACK);
                    g.drawOval((90 + (70 * c)), (150 + (70 * r)), 10, 10);
                    g.fillOval((90 + (70 * c)), (150 + (70 * r)), 10, 10);
                }

            }
        }

        g.setColor(Color.lightGray);
        for (int r = 0; r < gameData.getGridRows(); r += 2) {
            for (int c = 1; c < gameData.getGridCols(); c += 2) {
                g.fillRect(30 + (70 * c), (150 + (70 * r)), 130, 10);
            }
        }
        for (int r = 1; r < gameData.getGridRows(); r += 2) {
            for (int c = 0; c < gameData.getGridCols(); c += 2) {
                g.fillRect(90 + (70 * c), (90 + (70 * r)), 10, 130);
            }
        }


        //horiz
        g.setColor(Color.BLACK);
        for (int r = 0; r < gameData.getGridRows(); r += 2) {
            for (int c = 1; c < gameData.getGridCols(); c += 2) {
                if (gameData.getGrid()[r][c] != ' ') {
                    g.fillRect(30 + (70 * c), (150 + (70 * r)), 130, 10);
                }
            }
        }

        //vert
        g.setColor(Color.BLACK);
        for (int r = 1; r < gameData.getGridRows(); r += 2) {
            for (int c = 0; c < gameData.getGridCols(); c += 2) {
                if (gameData.getGrid()[r][c] != ' ') {
                    g.fillRect(90 + (70 * c), (90 + (70 * r)), 10, 130);
                }
            }
        }

        for(int r = 0; r< gameData.getGridRows(); r++){
            for(int c = 0; c< gameData.getGridCols(); c++){
                if(gameData.getGrid()[r][c] == 'C')
                {
                    g.setColor(Color.BLUE);
                    g.fillRect(c*70 + 30,r*70 + 90,130,130);
                    //gameData.numBlueSquares++;
                }
                else if(gameData.getGrid()[r][c] == 'D')
                {
                    g.setColor(Color.RED);
                    g.fillRect(c*70 + 30,r*70 + 90,130,130);
                    //gameData.setBox(r, c, 'R');
                    //gameData.numRedSquares++;
                }
            }
        }



        //paint the square to the screen for each turn
        //repaint();
    }

    public boolean getSquareBool(){
        return gameData.squareAdded;
    }

    public void restart(){
        GameData.reset();
        updateScoreBoard();
        repaint();
    }

    public void updateScoreBoard()
    {
        this.score = "Blue squares: " + GameData.numBlueSquares + "          Red squares: " + GameData.numRedSquares;
        repaint();
    }

    public void setText(String text) {
        System.out.println(gameData.winner());
        if(gameData.winner() != -1)
        {
            if(gameData.winner() == 0) {
                this.text = "Red wins! Right click to restart.";
            } else {
                this.text = "Blue wins! Right click to restart.";
            }
            repaint();
            return;
        }
        this.text = text;
        repaint();
    }

    public void closing() {
        try {
            t2.start();
            for (int x = 6; x >= 0; x--) {
                if (x == 0) {
                    System.exit(0);
                }
                this.text = "Closing in " + x + "...";
                t2.sleep(1000);
                repaint();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setTurn(char turn) {
        this.turn = turn;
        String happy = "";
        if(turn == 'B'){
            happy = "Player B";
        }
        if(turn == 'R'){
            happy = "Player R";
        }
        if (turn == player)
            setText("Your turn");
        else {
            setText( happy + "'s turn.");
        }
        repaint();
    }

    public GameData getGameData() {
        return gameData;
    }

    public void makeMove(int col, int row, char letter) {
        gameData.getGrid()[row][col] = letter;

        for (int r = 1; r < gameData.getGridRows(); r+=2) {
            for (int c = 1; c < gameData.getGridRows(); c+=2) {
                if( gameData.getGrid()[r][c] == ' ' && gameData.isSquare(r,c, player))
                {
                    if(turn == 'B'){
                        gameData.setBox(r, c, 'B');
                    }
                    else if(turn == 'R'){
                        gameData.setBox(r, c, 'R');
                    }
                    if(this.turn == player || gameData.winner() != -1) {
                        try {
                            os.writeObject(new CommandFromClient(CommandFromClient.DONTSWAP, null));
                        } catch (Exception h) {
                            h.printStackTrace();
                        }
                    }
                }
            }
        }
        repaint();
    }

    @Override
    public void mouseClicked(MouseEvent arg0) {
    }

    @Override
    public void mousePressed(MouseEvent e) {
        int posx = e.getX();
        int posy = e.getY();
        System.out.println(posx + " , " + posy);
        int gr = 0;
        int gc = 0;


        if (e.getButton() == MouseEvent.BUTTON3 && (gameData.winner() != -1)) {

            try {
                os.writeObject(new CommandFromClient(CommandFromClient.RESTART, null));
            } catch (Exception h) {
                h.printStackTrace();
            }
            return;
        }

        else if(turn == player) {
            for (int r = 150; r < getWidth(); r += 135) {
                for (int c = 100; c < getHeight(); c += 145) {
                    if (posx < c && posy > 150 && posy < r && posx > 100) {
                        for (int row = 0; row < gameData.getGridRows(); row++) {
                            for (int col = 0; col < gameData.getGridCols(); col++) {
                                if (gameData.getGrid()[row][col] != '.') {
                                    gc = (posx - 30) / 70;
                                    gr = (posy - 150) / 70;
                                }
                            }
                        }
                    }
                }
            }
            for (int r = 165; r < getWidth(); r += 130) {
                for (int c = 90; c < getHeight(); c += 145) {
                    if (posx < c && posy > 165 && posy < r && posx > 90) {
                        for (int row = 0; row < gameData.getGridRows(); row++) {
                            for (int col = 0; col < gameData.getGridCols(); col++) {
                                if (gameData.getGrid()[row][col] != '.') {
                                    gc = (posx - 90) / 70;
                                    gr = (posy - 90) / 70;
                                }
                            }
                        }
                    }
                }
            }

            if (gr != -1 && gc != -1 && gameData.getGrid()[gr][gc] == ' ') {
                if (gr % 2 != 0 && gc % 2 != 0) {
                    System.out.println("ERROR SQUARE" + gc + " " + gr);
                    return;
                }
            }
            if (gr != -1 && gc != -1 && gameData.getGrid()[gr][gc] == '.') {
                System.out.println("ERROR DOT " + gc + " " + gr);
                return;
            }

                try {
                    System.out.println("sending " + gc + "," + gr + " " + getSquareBool());
                    os.writeObject(new CommandFromClient(CommandFromClient.MOVE, gr, gc, player));
                } catch (Exception h) {
                    h.printStackTrace();
                }
            }
    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }
}


//changes turn when line not made
//not all squares work
//lines dont register at very right- works now
//dont swap
//check wins and reset
