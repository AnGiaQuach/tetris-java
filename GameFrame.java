import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GameFrame extends JFrame implements KeyListener {

    GamePanel gamePanel;

    public GameFrame() {

        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.gamePanel = new GamePanel();
        this.add(this.gamePanel);
        this.pack();
        this.setLocationRelativeTo(null);
        this.setVisible(true);
        this.addKeyListener(this);
    }

    void start() {
        this.gamePanel.start();
    }

    @Override
    public void keyTyped(KeyEvent e) {

        char c = e.getKeyChar();
        if (c == 'a' || c == 'A') {
            gamePanel.moveLeft();
        } else if (c == 'd' || c == 'D') {
            gamePanel.moveRight();
        } else if (c == 'w' || c == 'W') {
            gamePanel.moveUp();
        } else if (c == ' ') {
            gamePanel.hardDrop();
        }

    }

    @Override
    public void keyPressed(KeyEvent e) {
        // System.out.println(e.getKeyChar());
    }

    @Override
    public void keyReleased(KeyEvent e) {
        // System.out.println(e.getKeyChar());
    }

}