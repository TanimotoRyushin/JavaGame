import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.image.Image;

/**
 * ゴールオブジェクトを表すクラス。
 */
public class Goal {
    private double x, y;
    private Image[] images;
    private int animIndex = 0;
    private double animTimer = 0;
    /** ゴールのサイズ */
    public static final double SIZE = 30;

    /**
     * ゴールを生成します。
     * 
     * @param x X座標
     * @param y Y座標
     */
    Goal(double x, double y) {
        this.x = x;
        this.y = y;
        images = new Image[3];
        images[0] = new Image("img/goal1.png");
        images[1] = new Image("img/goal2.png");
        images[2] = new Image("img/goal3.png");
    }

    /**
     * ゴールを描画します。
     * 
     * @param gc      GraphicsContext
     * @param cameraX カメラのX座標
     */
    public void render(GraphicsContext gc, double cameraX) {
        // アニメーション更新
        animTimer += 1.0 / 60.0;
        if (animTimer > 0.1) {
            animTimer = 0;
            animIndex = (animIndex + 1) % images.length;
        }
        gc.drawImage(images[animIndex], x - cameraX, y, SIZE, SIZE);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}