import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * ゲーム内のアイテムを表すクラス。
 */
public class Item {
    private double x, y;
    private double vx = 2.0;
    private double vy = 0;
    private static final int SIZE = 30;
    private static final double GRAVITY = 2;
    private Image image;

    /**
     * アイテムを生成します。
     * 
     * @param x 初期X座標
     * @param y 初期Y座標
     */
    public Item(double x, double y) {
        this.x = x;
        this.y = y;
        image = new Image("img/item.png");
    }

    /**
     * アイテムの状態を更新します。
     * 
     * @param map タイルマップ
     */
    public void update(TileMap map) {
        // 横移動
        x += vx;
        if (map.isWall(x, y) || map.isWall(x + SIZE, y)) {
            vx = -vx;
        }

        // 縦移動
        y += vy;

        // 接地判定
        boolean isLanded = map.isGround(x, y + SIZE) || map.isGround(x + SIZE, y + SIZE);

        if (isLanded) {
            vy = 0;
            // 地面にめり込まないように補正
            y = ((int) ((y + SIZE) / map.getTileSize())) * map.getTileSize() - SIZE;
        } else {
            vy = GRAVITY;
        }
    }

    /**
     * アイテムを描画します。
     * 
     * @param gc      GraphicsContext
     * @param cameraX カメラのX座標
     */
    public void render(GraphicsContext gc, double cameraX) {
        gc.drawImage(image, x - cameraX, y, SIZE, SIZE);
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