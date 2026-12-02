import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import common.Coordinate;
import shape.Shape;
import shape.SShape;
import shape.TShape;
import shape.LShape;
import shape.IShape;
import shape.JShape;
import shape.OShape;
import shape.ZShape;
import common.GameState;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GamePanel extends JPanel {

    GameModel model;

    public GamePanel() {
        setPreferredSize(new Dimension(400, 800));
        setOpaque(true);
        this.model = new GameModel();
    }

    public void start() {
        Timer timer = new Timer(10, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                model.tick();
                repaint();
            }
        });

        timer.start();
    }

    public synchronized void moveUp() {
        model.rotate();
        repaint();

    }

    public synchronized void moveLeft() {
        model.moveLeft();
        repaint();

    }

    public synchronized void moveRight() {
        model.moveRight();
        repaint();

    }

    public synchronized void hardDrop() {
        model.hardDrop();
        model.selectAndLoadARandomShape();
        repaint();
    }

    @Override
    synchronized protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.BLACK);

        Drawer drawer = new Drawer(g2);
        drawer.drawBoard(this.model.board);
        drawer.drawGrid();
        Toolkit.getDefaultToolkit().sync();
    }

}