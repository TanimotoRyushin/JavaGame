import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.input.KeyCode;
import java.util.ArrayList;

/**
 * マップ作成画面クラス。
 */
class MakingScreen extends Screen {
    /** ゲーム内のオブジェクト: マップ */
    private TileMap map;
    private Player player;
    private Goal goal;
    private ArrayList<Enemy> enemies;
    private ArrayList<Item> items;
    private double cameraX = 0;

    /**
     * マップ作成画面を生成します。
     * 
     * @param width    画面幅
     * @param height   画面高さ
     * @param switcher 画面切り替え用インターフェース
     */
    public MakingScreen(int width, int height, ScreenSwitcher switcher) {
        super(width, height, switcher);
        initGame();
    }

    /**
     * ゲームの初期化を行います。
     */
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

        // ゴール描画
        if (goal != null) {
            goal.render(gc, cameraX);
        }

        // ガイド
        gc.setFill(Color.BLACK);
        gc.fillText("Click: Place Ground, Arrows: Scroll, ENTER: Start Game", 10, 20);
    }

    @Override
    public void handleKeyPressed(KeyCode code) {
        if (code == KeyCode.RIGHT)
            cameraX += 35;
        if (code == KeyCode.LEFT)
            cameraX -= 35;
        if (code == KeyCode.ENTER) {
            // 編集したマップを初期状態として保存
            map.updateInitMap();
            switcher.changeScreen(new GameScreen(width, height, switcher));
        }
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
        boolean changed = false;
        if (map.getTile(col, row) == Tile.EMPTY) {
            map.setTile(col, row, Tile.GROUND);
            changed = true;
        } else if (map.getTile(col, row) == Tile.GROUND) {
            map.setTile(col, row, Tile.EMPTY);
            changed = true;
        }

        if (changed) {
            // ゴールとの距離を計算 (ピクセル単位)
            double dist = Math.sqrt(Math.pow(worldX - goal.getX(), 2) + Math.pow(worldY - goal.getY(), 2));
            // 距離が近いほどペナルティを大きくする (例: 距離0で200点減算、離れると減少)
            int penalty = (int) (20000 / (dist + 100));
            switcher.getScoreManager().setInitialScore(-penalty);
            switcher.getScoreManager().addScore(-penalty);
        }
    }
}