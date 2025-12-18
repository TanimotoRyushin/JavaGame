import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.input.KeyCode;
import java.util.ArrayList;

class MakingScreen extends Screen {
    /* ゲーム内のオブジェクト */
    private TileMap map;
    private Player player;
    private Goal goal;
    private ArrayList<Enemy> enemies;
    private ArrayList<Item> items;
    private double cameraX = 0;

    public MakingScreen(int width, int height, ScreenSwitcher switcher) {
        super(width, height, switcher);
        initGame();
    }

    // 初期化
    private void initGame() {
        // width/height は親クラスのフィールドを使用
        map = switcher.getTileMap();
        player = new Player(map.getPlayerStartX(), map.getPlayerStartY());
        goal = new Goal(map.getGoalX(), map.getGoalY());
        enemies = map.getEnemies();
        items = map.getItems();
        cameraX = map.getTileSize();
    }

    @Override
    public void update() {
    }

    @Override
    public void render(GraphicsContext gc) {
        // 背景
        gc.setFill(Color.LIGHTGRAY);
        gc.fillRect(0, 0, width, height);

        // マップ描画
        if (map != null) {
            map.render(gc, cameraX);
        }

        // ガイド
        gc.setFill(Color.BLACK);
        gc.fillText("Click: Place Ground, Arrows: Scroll, ESC: Back", 10, 20);
    }

    @Override
    public void handleKeyPressed(KeyCode code) {
        if (code == KeyCode.RIGHT)
            cameraX += 35;
        if (code == KeyCode.LEFT)
            cameraX -= 35;
        if (code == KeyCode.ESCAPE) {
            switcher.changeScreen(new MenuScreen(width, height, switcher));
        }
    }

    @Override
    public void handleKeyReleased(KeyCode code) {
    }

    @Override
    public void handleMousePressed(double x, double y) {
        double worldX = x + cameraX;
        double worldY = y;
        int col = (int) (worldX / map.getTileSize());
        int row = (int) (worldY / map.getTileSize());
        map.setTile(col, row, Tile.GROUND);
    }
}