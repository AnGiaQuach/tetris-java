import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;
import java.util.*;

import shape.JShape;
import shape.Shape;
import shape.LShape;
import shape.TShape;
import shape.SShape;
import shape.ZShape;
import shape.IShape;
import shape.OShape;
import common.Coordinate;

public class GameModel {
    Shape currentShape;
    Boolean[][] board = new Boolean[50][50];// 0-index

    final int DROP_INTERVAL = 250;
    final int LOCK_TIME_BEFORE_DROP = 1000;
    final int DELAY_TIME_BEFORE_SWITCHING_TO_NEW_BLOCK = 500;
    final int REFRESH_RATE = 10;

    boolean lockForDelay = false;
    boolean lockForDrop = false;
    long lastTime = 0;
    long drop_lastTime = 0;
    long delay_lastTime = 0;

    public GameModel() {
        this.memset();
        this.selectAndLoadARandomShape();
    }

    void memset() {
        for (int i = 0; i < 50; i++) {
            for (int j = 0; j < 50; j++) {
                this.board[j][i] = false;
            }
        }
    }

    Shape getARandomShape() {
        Random random = new Random();
        int shapeCode = random.nextInt(7);

        switch (shapeCode) {
            case 0:
                return new IShape();
            case 1:
                return new JShape();
            case 2:
                return new LShape();
            case 3:
                return new OShape();
            case 4:
                return new SShape();
            case 5:
                return new TShape();
            case 6:
                return new ZShape();
            default:
                return new IShape();
        }

    }

    Boolean isCellOccupied(Coordinate c) {
        return this.board[c.y][c.x];
    }

    Boolean isCellInCurrentShape(Coordinate c) {
        Shape s = this.currentShape;
        Coordinate[] form = s.forms[s.formIndex % 4];

        for (int i = 0; i < form.length; i++) {
            Coordinate boardCoordinate = new Coordinate(s.anchorCoordinate.x + form[i].x,
                    s.anchorCoordinate.y + form[i].y);
            if (c.x == boardCoordinate.x && c.y == boardCoordinate.y) {
                return true;
            }
        }
        return false;
    }

    Boolean isBlockCoordinateValid(Coordinate c) {
        return ((c.x >= 0 && c.x < 10) && (c.y < 20 && c.y >= 0));
    }

    Boolean isShapeFormPositionValid(Shape s, int formIndex) {
        Coordinate[] form = s.forms[formIndex % 4];
        for (int i = 0; i < form.length; i++) {
            Coordinate boardCoordinate = new Coordinate(s.anchorCoordinate.x + form[i].x,
                    s.anchorCoordinate.y + form[i].y);
            if (!isBlockCoordinateValid(boardCoordinate) || isCellOccupied(boardCoordinate)) {
                return false;
            }
        }
        return true;
    }

    ArrayList<Integer> getCompleteLineYCoordinate() {
        ArrayList<Integer> yCoords = new ArrayList<Integer>();
        for (int i = 0; i < 20; i++) {

            Boolean isComplete = true;
            for (int j = 0; j < 10; j++) {
                if (!this.board[i][j]) {
                    isComplete = false;
                    break;
                }
            }
            if (isComplete) {
                yCoords.add(i);
            }
        }
        return yCoords;
    }

    void clearBrick() {
        ArrayList<Integer> completeLineYIndex = getCompleteLineYCoordinate();

        boolean[] isClearLine = new boolean[20];
        for (Integer i : completeLineYIndex) {
            isClearLine[i] = true;
        }

        for (int col = 0; col < 10; col++) {
            int i = 19;
            ArrayList<Boolean> newCol = new ArrayList<Boolean>();
            while (i >= 0) {
                if (!isClearLine[i]) {
                    newCol.add(board[i][col]);
                }
                i--;
            }
            i = 19;
            for (Boolean occupyState : newCol) {
                this.board[i][col] = occupyState;
                i--;
            }
            while (i >= 0) {
                this.board[i][col] = false;
                i--;
            }
        }
    }

    void addShape(Shape s) {
        Coordinate[] form = s.getForm();
        for (int i = 0; i < form.length; i++) {
            Coordinate boardCoordinate = new Coordinate(s.anchorCoordinate.x + form[i].x,
                    s.anchorCoordinate.y + form[i].y);
            this.board[boardCoordinate.y][boardCoordinate.x] = true;
        }
    }

    void removeShape(Shape s) {
        Coordinate[] form = s.getForm();
        for (int i = 0; i < form.length; i++) {
            Coordinate boardCoordinate = new Coordinate(s.anchorCoordinate.x + form[i].x,
                    s.anchorCoordinate.y + form[i].y);
            this.board[boardCoordinate.y][boardCoordinate.x] = false;
        }
    }

    Boolean isPossibleToMoveShape(Shape s, Coordinate newAnchorCoordinate, int newFormIndex) {
        Coordinate currentAnchorCoordinate = new Coordinate(s.anchorCoordinate.x, s.anchorCoordinate.y);
        int currentFormIndex = s.formIndex;
        removeShape(s);

        s.anchorCoordinate = newAnchorCoordinate;
        s.formIndex = newFormIndex % 4;
        if (isShapeFormPositionValid(s, s.formIndex)) {
            s.anchorCoordinate = currentAnchorCoordinate;
            s.formIndex = currentFormIndex;
            addShape(s);
            return true;
        }
        s.formIndex = currentFormIndex;
        s.anchorCoordinate = currentAnchorCoordinate;
        addShape(s);
        return false;

    }

    synchronized void selectAndLoadARandomShape() {
        Shape newShape = getARandomShape();
        if (!isShapeFormPositionValid(newShape, newShape.formIndex)) {
        } else {
            this.currentShape = newShape;
            addShape(newShape);
        }
    }

    synchronized Boolean moveRight() {
        if (isPossibleToMoveShape(this.currentShape,
                new Coordinate(this.currentShape.anchorCoordinate.x + 1, this.currentShape.anchorCoordinate.y),
                this.currentShape.formIndex)) {
            removeShape(this.currentShape);
            this.currentShape.anchorCoordinate.x++;
            addShape(this.currentShape);

            handleAfterMovingShape();
            return true;
        } else {
            return false;
        }
    }

    synchronized Boolean moveLeft() {
        if (isPossibleToMoveShape(this.currentShape,
                new Coordinate(this.currentShape.anchorCoordinate.x - 1, this.currentShape.anchorCoordinate.y),
                this.currentShape.formIndex)) {
            removeShape(this.currentShape);
            this.currentShape.anchorCoordinate.x--;
            addShape(this.currentShape);

            handleAfterMovingShape();
            return true;
        } else {
            return false;
        }
    }

    synchronized Boolean rotate() {
        if (isPossibleToMoveShape(this.currentShape,
                new Coordinate(this.currentShape.anchorCoordinate.x, this.currentShape.anchorCoordinate.y),
                (this.currentShape.formIndex + 1) % 4)) {
            removeShape(this.currentShape);
            this.currentShape.formIndex = (this.currentShape.formIndex + 1) % 4;
            addShape(this.currentShape);

            handleAfterMovingShape();
            return true;
        } else {
            return false;
        }
    }

    Boolean canMoveDown() {
        return (isPossibleToMoveShape(this.currentShape,
                new Coordinate(this.currentShape.anchorCoordinate.x, this.currentShape.anchorCoordinate.y + 1),
                this.currentShape.formIndex));
    }

    synchronized Boolean moveDown() {
        if (canMoveDown()) {
            removeShape(this.currentShape);
            this.currentShape.anchorCoordinate.y++;
            addShape(this.currentShape);

            return true;
        } else {
            return false;
        }
    }

    void hardDrop() {
        while (this.canMoveDown()) {
            this.moveDown();
            handleAfterMovingShape();
        }
        try {
            clearBrick();
        } catch (Error error) {
            throw (error);
        }
    }

    synchronized void handleAfterMovingShape() {

        // reset timer for each case
        if (!lockForDelay) {
            if (!this.canMoveDown()) {
                lockForDelay = true;
                delay_lastTime = System.nanoTime();
            } else {
                lastTime = System.nanoTime();
            }
        } else if (lockForDelay && !lockForDrop) {
            if (this.canMoveDown()) {
                lockForDrop = true;
                drop_lastTime = System.nanoTime();
            } else {
                delay_lastTime = System.nanoTime();
            }
        } else if (lockForDelay && lockForDrop) {
            if (!this.canMoveDown()) {
                lockForDrop = false;
                delay_lastTime = System.nanoTime();
            }
        }
        tick();
    }

    synchronized void tick() {

        if (!lockForDelay) {
            // CASE 1: move the brick down normally for every 250ms
            long interval = (System.nanoTime() - lastTime) / 1_000_000;
            if (interval >= this.DROP_INTERVAL) {
                boolean isMoved = this.moveDown();
                if (!isMoved) {
                    lockForDelay = true;
                    delay_lastTime = System.nanoTime();
                } else {
                    lastTime = System.nanoTime();
                }
            }
        } else if (lockForDelay && lockForDrop) {
            // CASE 3: wait 500ms before unlocking the state and moving the brick down
            long interval = (System.nanoTime() - drop_lastTime) / 1_000_000;

            boolean isAbleToDrop = this.canMoveDown();
            if (interval >= this.LOCK_TIME_BEFORE_DROP && isAbleToDrop) {
                this.moveDown();
                lockForDelay = false;
                lockForDrop = false;
                lastTime = System.nanoTime();
            } else if (!isAbleToDrop) {
                lockForDrop = false;
                lockForDelay = true;
                delay_lastTime = System.nanoTime();
            }

        } else if (lockForDelay) {
            // CASE 2: wait 500ms before switching to a new block when freezed
            // The timer can be reset when users rotate or move left and right.

            long interval = (System.nanoTime() - delay_lastTime) / 1_000_000;
            boolean isAbleToDrop = this.canMoveDown();
            if (interval >= this.DELAY_TIME_BEFORE_SWITCHING_TO_NEW_BLOCK && !isAbleToDrop) {
                this.hardDrop();
                this.selectAndLoadARandomShape();
                lockForDelay = false;
                lastTime = System.nanoTime();
            } else if (isAbleToDrop) {
                lockForDrop = true;
                drop_lastTime = System.nanoTime();
            }
        }
    }

}
