import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * 敵キャラクターを表すクラス。
 */
public class Enemy {
    private double x, y;
    private double vx = 1.5;
    private double vy = 0;
    private static final int SIZE = 30;
    private static final double GRAVITY = 2;

    /**
     * 敵キャラクターを生成します。
     * 
     * @param x 初期X座標
     * @param y 初期Y座標
     */
    public Enemy(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * 敵の状態を更新します。
     * 
     * @param map タイルマップ
     */
    public void update(TileMap map) {
        // 横移動
        x += vx;
        boolean hitWall = map.isWall(x, y) || map.isWall(x + SIZE, y);

        // 崖判定: 接地していて、進行方向の足元に地面がない場合は引き返す
        boolean isCliff = false;
        if (vy == 0) {
            double checkX = (vx > 0) ? x + SIZE : x;
            if (!map.isGround(checkX, y + SIZE + 1)) {
                isCliff = true;
            }
        }

        if (hitWall || isCliff) {
            vx = -vx;
        }

        // 縦移動
        y += vy;

        // 接地判定
        boolean isLanded = map.isGround(x, y) || map.isGround(x + SIZE, y) || map.isGround(x, y + SIZE)
                || map.isGround(x + SIZE, y + SIZE);

        if (isLanded) {
            vy = 0;
        } else {
            vy = GRAVITY;
            x -= vx;
        }
    }

    /**
     * 敵を描画します。
     * 
     * @param gc      GraphicsContext
     * @param cameraX カメラのX座標
     */
    public void render(GraphicsContext gc, double cameraX) {
        gc.setFill(Color.RED);
        gc.fillOval(x - cameraX, y, SIZE, SIZE);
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
}