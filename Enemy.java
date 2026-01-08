import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.image.Image;

/**
 * 敵キャラクターを表すクラス。
 */
public class Enemy {
    private Image[] runImages;
    private int animIndex = 0;
    private double animTimer = 0;
    private double x, y;
    private double vx = 1.5;
    private double vy = 0;
    private static final int SIZE = 22;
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
        runImages = new Image[3];
        runImages[0] = new Image("img/enemy_run1.png");
        runImages[1] = new Image("img/enemy_run2.png");
        runImages[2] = new Image("img/enemy_run3.png");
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

        // アニメーション更新
        animTimer += 1.0 / 60.0;
        if (animTimer > 0.1) {
            animTimer = 0;
            animIndex = (animIndex + 1) % runImages.length;
        }
    }

    /**
     * 敵を描画します。
     * 
     * @param gc      GraphicsContext
     * @param cameraX カメラのX座標
     */
    public void render(GraphicsContext gc, double cameraX) {
        // vx > 0 (右向き) のときはそのまま、vx < 0 (左向き) のときは反転して描画
        if (vx > 0) {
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
}