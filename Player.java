import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import javafx.scene.image.Image;

/**
 * プレイヤーキャラクターを表すクラス。
 */
public class Player {
    private Image[] runImages;
    private int animIndex = 0;
    private double animTimer = 0;
    private boolean isFacingRight = true;

    private double x, y;
    private double vx = 0;
    private double vy = 0;
    private boolean onGround = false;

    private static final double GRAVITY = 0.4;
    private static final double SPEED = 4.0;
    private static final double JUMP = -13;
    private static final int SIZE = 25;

    /**
     * プレイヤーを生成します。
     * 
     * @param x 初期X座標
     * @param y 初期Y座標
     */
    public Player(double x, double y) {
        this.x = x;
        this.y = y;
        runImages = new Image[3];
        runImages[0] = new Image("img/run1.png");
        runImages[1] = new Image("img/run2.png");
        runImages[2] = new Image("img/run3.png");
    }

    /**
     * プレイヤーの状態を更新します。
     * 
     * @param map   タイルマップ
     * @param items アイテムリスト
     */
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

        // アニメーション更新
        if (Math.abs(vx) > 0) {
            animTimer += 1.0 / 60.0;
            if (animTimer > 0.1) {
                animTimer = 0;
                animIndex = (animIndex + 1) % runImages.length;
            }
            isFacingRight = vx > 0;
        } else {
            animIndex = 0;
        }
    }

    /**
     * プレイヤーを描画します。
     * 
     * @param gc      GraphicsContext
     * @param cameraX カメラのX座標
     */
    public void render(GraphicsContext gc, double cameraX) {
        if (isFacingRight) {
            gc.drawImage(runImages[animIndex], x - cameraX, y, SIZE, SIZE);
        } else {
            gc.drawImage(runImages[animIndex], x - cameraX + SIZE, y, -SIZE, SIZE);
        }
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

    /**
     * 左に移動します。
     */
    public void moveLeft() {
        vx = -SPEED;
    }

    /**
     * 右に移動します。
     */
    public void moveRight() {
        vx = SPEED;
    }

    /**
     * 移動を停止します。
     */
    public void stop() {
        vx = 0;
    }

    /**
     * ジャンプします。
     */
    public void jump() {
        if (onGround) {
            vy = JUMP;
            onGround = false;
        }
    }

    public double getVy() {
        return vy;
    }

    /**
     * 敵を踏んだ時に跳ね返ります。
     */
    public void bounce() {
        vy = -5.0; // 敵を踏んだ時の跳ね返り
        onGround = false;
    }

    /**
     * プレイヤーの位置を設定します。
     * 
     * @param x X座標
     * @param y Y座標
     */
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }
}