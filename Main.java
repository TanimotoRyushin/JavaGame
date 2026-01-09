import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.animation.AnimationTimer;

/**
 * ゲームのメインクラス。アプリケーションのエントリーポイントです。
 */
public class Main extends Application implements ScreenSwitcher {
    private static final int SCENE_WIDTH = 800;
    private static final int SCENE_HEIGHT = 600;

    private Screen currentScreen;
    private GraphicsContext gc;
    private String[] map_str = mapMaker(40, 20, 20, 10, 3);

    private TileMap map = new TileMap(map_str);
    private ScoreManager scoreManager = new ScoreManager();

    @Override
    public void start(Stage st) throws Exception {
        Group root = new Group();
        Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT, Color.WHITE);
        Canvas canvas = new Canvas(SCENE_WIDTH, SCENE_HEIGHT);
        gc = canvas.getGraphicsContext2D();
        root.getChildren().add(canvas);

        // 最初の画面をセット
        changeScreen(new MenuScreen(SCENE_WIDTH, SCENE_HEIGHT, this));

        // 入力イベントを現在の画面に委譲
        scene.setOnKeyPressed(e -> {
            if (currentScreen != null)
                currentScreen.handleKeyPressed(e.getCode());
        });
        scene.setOnKeyReleased(e -> {
            if (currentScreen != null)
                currentScreen.handleKeyReleased(e.getCode());
        });
        scene.setOnMousePressed(e -> {
            if (currentScreen != null)
                currentScreen.handleMousePressed(e.getX(), e.getY());
        });

        // ゲームループ
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (currentScreen != null) {
                    // 1. ロジック更新
                    currentScreen.update();

                    // 2. 画面クリア
                    gc.clearRect(0, 0, SCENE_WIDTH, SCENE_HEIGHT);

                    // 3. 描画更新
                    currentScreen.render(gc);

                    // スコア表示 (ゲーム画面の場合のみ)
                    if (currentScreen instanceof GameScreen || currentScreen instanceof MakingScreen) {
                        scoreManager.render(gc);
                    }
                }
            }
        };
        timer.start();

        st.setTitle("Game Start");
        st.setScene(scene);
        st.show();
    }

    // ScreenSwitcherインターフェースの実装
    @Override
    public void changeScreen(Screen newScreen) {
        this.currentScreen = newScreen;
    }

    @Override
    public TileMap getTileMap() {
        return map;
    }

    @Override
    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    /**
     * ランダムなマップを生成します。
     * 
     * @param width        マップの幅（タイル数）
     * @param height       マップの高さ（タイル数）
     * @param numOfBlocks  ブロックの数
     * @param numOfEnemies 敵の数
     * @param numOfItems   アイテムの数
     * @return マップを表す文字列配列
     */
    private String[] mapMaker(int width, int height, int numOfBlocks, int numOfEnemies, int numOfItems) {
        char[][] grid = new char[height][width];

        // 1. 全体を空白で初期化
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (x == 0)
                    grid[y][x] = '#';
                else
                    grid[y][x] = ' ';
            }
        }

        // 2. 地面を作成
        for (int x = 1; x < 4; x++) {
            grid[height - 1][x] = '#';
        }

        // 3. プレイヤーとゴールの配置
        grid[height - 2][1] = 'P';
        grid[2][width - 2] = 'G';

        // 4. ブロックの配置
        while (numOfBlocks > 0) {
            int x = (int) (Math.random() * (width - 2)) + 1;
            int y = (int) (Math.random() * (height - 3)) + 1;
            if (grid[y][x] == ' ') {
                grid[y][x] = '#';
                numOfBlocks--;
            }
        }

        // 5. 敵の配置 (地面の上に配置)
        while (numOfEnemies > 0) {
            int x = (int) (Math.random() * (width - 2)) + 1;
            int y = (int) (Math.random() * (height - 3)) + 1;
            if (grid[y][x] == ' ' && grid[y + 1][x] == '#') {
                grid[y][x] = 'E';
                numOfEnemies--;
            }
        }

        // 6. アイテムの配置 (空中に配置)
        while (numOfItems > 0) {
            int x = (int) (Math.random() * (width - 2)) + 1;
            int y = (int) (Math.random() * (height - 4)) + 2;
            if (grid[y][x] == ' ' && grid[y + 1][x] != '#') {
                grid[y][x] = '?';
                numOfItems--;
            }
        }

        String[] result = new String[height];
        for (int y = 0; y < height; y++) {
            result[y] = new String(grid[y]);
        }
        return result;
    }

    public static void main(String[] args) {
        launch(args);
    }
}