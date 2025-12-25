import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * ゴールオブジェクトを表すクラス。
 */
public class Goal {
    private double x, y;
    /** ゴールのサイズ */
    public static final double SIZE = 22;

    /**
     * ゴールを生成します。
     * 
     * @param x X座標
     * @param y Y座標
     */
    Goal(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * ゴールを描画します。
     * 
     * @param gc      GraphicsContext
     * @param cameraX カメラのX座標
     */
    public void render(GraphicsContext gc, double cameraX) {
        gc.setFill(Color.GREEN);
        gc.fillRect(x - cameraX, y, SIZE, SIZE);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}