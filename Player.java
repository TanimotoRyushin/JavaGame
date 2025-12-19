import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.ArrayList;

public class Player {
    private double x, y;
    private double vx = 0;
    private double vy = 0;
    private boolean onGround = false;

    private static final double GRAVITY = 0.4;
    private static final double SPEED = 4.0;
    private static final double JUMP = -13;
    private static final int SIZE = 25;

    public Player(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void update(TileMap map, ArrayList<Item> items) {
        vy += GRAVITY;
        x += vx;
        if (map.isWall(x, y) || map.isWall(x + SIZE, y)) {
            if (vx >= 0)
                x = ((int) ((x + SIZE) / map.getTileSize())) * map.getTileSize() - SIZE;
            else
                x = ((int) ((x + SIZE) / map.getTileSize())) * map.getTileSize();
        }
        y += vy;
        if (vy < 0) {
            // 頭上の判定（左上と右上）
            boolean hit = false;
            if (map.isGround(x, y)) {
                map.hitBlock(x, y, items);
                hit = true;
            }
            if (map.isGround(x + SIZE - 0.01, y)) {
                map.hitBlock(x + SIZE - 0.01, y, items);
                hit = true;
            }
            if (hit) {
                vy = 0;
                y = (Math.floor(y / map.getTileSize()) + 1) * map.getTileSize();
            } else {
                onGround = false;
            }
        } else {
            if (map.isGround(x, y + SIZE) || map.isGround(x + SIZE, y + SIZE)) {
                y = Math.floor((y + SIZE) / map.getTileSize()) * map.getTileSize() - SIZE;
                vy = 0;
                onGround = true;
            } else {
                onGround = false;
            }
        }
    }

    public void render(GraphicsContext gc, double cameraX) {
        gc.setFill(Color.BLUE);
        gc.fillRect(x - cameraX, y, SIZE, SIZE);
        System.out.println(cameraX);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public static int getSize() {
        return SIZE;
    }

    public void moveLeft() {
        vx = -SPEED;
    }

    public void moveRight() {
        vx = SPEED;
    }

    public void stop() {
        vx = 0;
    }

    public void jump() {
        if (onGround) {
            vy = JUMP;
            onGround = false;
        }
    }

    public double getVy() {
        return vy;
    }

    public void bounce() {
        vy = -5.0; // 敵を踏んだ時の跳ね返り
        onGround = false;
    }
}