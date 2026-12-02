import javax.swing.*;
import java.awt.*;
import common.Coordinate;
import shape.Shape;

public class Drawer {

    final int BLOCK_WIDTH = 40;
    final int SCREEN_WIDTH = 400;
    final int SCREEN_HEIGHT = 800;
    Graphics2D g2;

    public Drawer(Graphics2D g2) {
        this.g2 = g2;

    }

    public void drawSquare(Coordinate coord) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Color.black);
        g2.fillRect(coord.x, coord.y, this.BLOCK_WIDTH, this.BLOCK_WIDTH);
        Toolkit.getDefaultToolkit().sync();
    }

    Coordinate toGraphicCoordinate(Coordinate boardCoordinate) {
        return new Coordinate(boardCoordinate.x * this.BLOCK_WIDTH, boardCoordinate.y * this.BLOCK_WIDTH);
    }

    public void drawShape(Shape s) {

        Coordinate[] form = s.getForm();
        Coordinate[] graphicCoordinates = new Coordinate[form.length];

        for (int i = 0; i < form.length; i++) {
            graphicCoordinates[i] = toGraphicCoordinate(
                    new Coordinate(s.anchorCoordinate.x + form[i].x, s.anchorCoordinate.y + form[i].y));
        }

        for (int i = 0; i < graphicCoordinates.length; i++) {
            this.drawSquare(graphicCoordinates[i]);
        }
    }

    public void drawBoard(Boolean[][] board) {
        for (int j = 0; j < 20; j++) {
            for (int i = 0; i < 10; i++) {
                if (board[j][i]) {
                    this.drawSquare(toGraphicCoordinate(new Coordinate(i, j)));
                }
            }
        }
    }

    public void drawGrid() {
        int x = this.BLOCK_WIDTH;
        while (x < this.SCREEN_WIDTH) {
            this.g2.drawLine(x, 0, x, 800);
            x += this.BLOCK_WIDTH;
        }
        int y = this.BLOCK_WIDTH;
        while (y < this.SCREEN_HEIGHT) {
            this.g2.drawLine(0, y, 400, y);
            y += this.BLOCK_WIDTH;
        }
    }
}