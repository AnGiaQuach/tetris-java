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

    // private static final int SIZE = 40;

    // private double x = 100, y = 100;
    // private double vx = 220, vy = 180;
    // private long lastTime = System.nanoTime();

    final int BLOCK_WIDTH = 40;
    GameModel model;
    volatile long lockLastTime = 0;
    volatile long dropLastTime = 0;
    volatile Boolean lockDelay = false;
    volatile Boolean lockDrop = false;
    long lastTime;

    final int INTERVAL = 250;
    final int TIME_BEFORE_HARD_DROP = 1000;
    final int TIME_DROP = 250;

    public GamePanel() {
        setPreferredSize(new Dimension(400, 800));
        setOpaque(true);
        this.model = new GameModel();
    }

    public void start() {
        lastTime = System.nanoTime();
        while (true) {
            long now = System.nanoTime();

            if ((now - lastTime) / 1_000_000 >= this.INTERVAL) {
                Boolean isMoved = this.model.moveDown();
                if (isMoved) {
                    lastTime = now;
                    repaint();
                } else {

                    lockLastTime = System.nanoTime();
                    dropLastTime = System.nanoTime();
                    lockDelay = true;
                    lockDrop = false;
                    while (true) {

                        long interval = (System.nanoTime() - lockLastTime) / 1_000_000;
                        long intervalDrop = (System.nanoTime() - dropLastTime) / 1_000_000;

                        // if (lockDrop) {
                        // System.out.println("drop: " + intervalDrop);
                        // } else if (lockDelay) {
                        // // System.out.println("delay: " + interval);
                        // }
                        if (!lockDelay) {
                            break;
                        } else if (lockDrop && intervalDrop >= this.TIME_BEFORE_HARD_DROP) {
                            this.model.moveDown();
                            System.out.println("DROP AT:" + (System.nanoTime() - dropLastTime) / 1_000_000);
                            lastTime = System.nanoTime();
                            repaint();
                            break;
                        } else if (!lockDrop && interval >= this.TIME_BEFORE_HARD_DROP) {
                            System.out.println("HARD DROP\n");
                            this.model.hardDrop();
                            lockDelay = false;
                            lockDrop = false;
                            this.model.selectAndLoadARandomShape();
                            lastTime = System.nanoTime();
                            repaint();
                            break;

                        }

                    }
                    lockDelay = false;
                    lockDrop = false;
                    lastTime = System.nanoTime();
                }
            }

        }
    }

    public void moveUp() {

        Boolean isRotated = this.model.rotate();
        if (isRotated) {
            repaint();
            if (!this.model.canMoveDown() && lockDrop) {
                lockDrop = false;
                System.out.println("INTERCEPT LOCKED DROP!");
                lockLastTime = System.nanoTime();
                dropLastTime = System.nanoTime();
            }
            lockLastTime = System.nanoTime();
            System.out.println("reset lockLastTime:" + this.lockLastTime);

            if (lockDelay && this.model.canMoveDown() && !lockDrop) {
                System.out.println("LOCKED FOR DROP");
                dropLastTime = System.nanoTime();
                lockDrop = true;
            }
        }

    }

    public void moveLeft() {

        Boolean isMoved = this.model.moveLeft();
        if (isMoved) {

            if (!this.model.canMoveDown() && lockDrop) {
                lockDrop = false;
                System.out.println("INTERCEPT LOCKED DROP!");
            }
            lockLastTime = System.nanoTime();

            System.out.println("reset lockLastTime:" + this.lockLastTime);

            if (lockDelay && this.model.canMoveDown() && !lockDrop) {
                System.out.println("LOCKED FOR DROP");
                dropLastTime = System.nanoTime();
                lockDrop = true;
            }
        }
        repaint();

    }

    public void moveRight() {

        Boolean isMoved = this.model.moveRight();
        if (isMoved) {
            repaint();
            if (!this.model.canMoveDown() && lockDrop) {
                lockDrop = false;
                System.out.println("INTERCEPT LOCKED DROP!");
            }
            lockLastTime = System.nanoTime();
            System.out.println("reset lockLastTime:" + this.lockLastTime);

            if (lockDelay && this.model.canMoveDown() && !lockDrop) {
                System.out.println("LOCKED FOR DROP");
                dropLastTime = System.nanoTime();
                lockDrop = true;
            }
        }
        repaint();

    }

    public void hardDrop() {

        this.model.hardDrop();
        repaint();

        this.model.selectAndLoadARandomShape();
        lastTime = System.nanoTime();
        lockDelay = false;

        repaint();

    }

    @Override
    protected void paintComponent(Graphics g) {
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