import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.input.KeyCode;
import java.util.ArrayList;

class GameScreen extends Screen {
    /* ゲームの状態管理 */
    private boolean isGameOver = false;
    private boolean isGameClear = false;

    /* ゲーム内のオブジェクト */
    private TileMap map;
    private Player player;
    private Goal goal;
    private ArrayList<Enemy> enemies;
    private ArrayList<Item> items;

    /* マップデータ */
    private String[] map_str = new String[] {
            "#                                       ",
            "#                                       ",
            "#                                       ",
            "#                                       ",
            "#                                       ",
            "#                                       ",
            "#                                       ",
            "#                                       ",
            "#                 E     E               ",
            "#                                       ",
            "#                                       ",
            "#                                       ",
            "#           ??               G          ",
            "#                                       ",
            "#                                       ",
            "# # P  #   E    E                       ",
            "################################  ######"
    };

    public GameScreen(int width, int height, ScreenSwitcher switcher) {
        super(width, height, switcher);
        initGame();
    }

    // 初期化
    private void initGame() {
        // width/height は親クラスのフィールドを使用
        map = new TileMap(map_str);
        player = new Player(map.getPlayerStartX(), map.getPlayerStartY());
        goal = new Goal(map.getGoalX(), map.getGoalY());
        enemies = map.getEnemies();
        items = map.getItems();
        isGameOver = false;
        isGameClear = false;
    }

    @Override
    public void update() {
        if (!isGameOver && !isGameClear) {
            player.update(map);
            for (Enemy enemy : enemies) {
                enemy.update(map);
            }
            for (Item item : items) {
                item.update(map);
            }
            checkCollisions();
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        /* スクロールの計算 */
        double scrollX = player.getX() - width / 2.0 + Player.getSize() / 2.0;
        double mapWidth = map.getCols() * map.getTileSize();

        /* カメラの移動制限 */
        scrollX = Math.max(scrollX, 0);
        scrollX = Math.min(scrollX, mapWidth - width);

        /* 背景描画 */
        gc.setFill(Color.SKYBLUE);
        gc.fillRect(0, 0, width, height);

        /* 各オブジェクトの描画 */
        map.render(gc, scrollX);
        goal.render(gc, scrollX);
        player.render(gc, scrollX);
        for (Enemy enemy : enemies) {
            enemy.render(gc, scrollX);
        }
        for (Item item : items) {
            item.render(gc, scrollX);
        }

        /* ゲーム終了時/ゲームクリア時 */
        if (isGameOver) {
            drawMessage(gc, "GAME OVER", Color.RED);
            drawSubMessage(gc, "Press ENTER to Retry", 40);
            drawSubMessage(gc, "Press ESC to Menu", 70);
        } else if (isGameClear) {
            drawMessage(gc, "GOAL!!", Color.BLUE);
            drawSubMessage(gc, "Press ENTER to Retry", 40);
            drawSubMessage(gc, "Press ESC to Menu", 70);
        }
    }

    @Override
    public void handleKeyPressed(KeyCode code) {
        /* ゲーム終了時 */
        if (isGameOver || isGameClear) {
            if (code == KeyCode.ENTER) {
                initGame(); /* ゲームをリセット */
            } else if (code == KeyCode.ESCAPE) {
                /* メニュー画面へ切り替え */
                switcher.changeScreen(new MenuScreen(width, height, switcher));
            }
            return;
        }

        /* プレイヤー操作 */
        switch (code) {
            case A:
                player.moveLeft();
                break;
            case D:
                player.moveRight();
                break;
            case SPACE:
                player.jump();
                System.out.println("Jumped!");
                break;
            default:
                break;
        }
    }

    @Override
    public void handleKeyReleased(KeyCode code) {
        if (!isGameOver && !isGameClear) {
            if (code == KeyCode.A || code == KeyCode.D) {
                player.stop();
            }
        }
    }

    /* 内部ロジック */
    private void checkCollisions() {
        /* ゴール判定 */
        if (isColliding(player.getX(), player.getY(), Player.getSize(), Player.getSize(),
                goal.getX(), goal.getY(), Goal.SIZE, Goal.SIZE)) {
            isGameClear = true;
        }

        /* 接地判定 */
        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy e = enemies.get(i);
            if (isColliding(player.getX(), player.getY(), Player.getSize(), Player.getSize(),
                    e.getX(), e.getY(), Enemy.getSize(), Enemy.getSize())) {
                // 踏みつけ判定: 落下中(vy > 0) かつ プレイヤーの足元が敵の上部にある場合
                if (player.getVy() > 0 && player.getY() + Player.getSize() < e.getY() + Enemy.getSize() * 1) {
                    enemies.remove(i);
                    player.bounce();
                } else {
                    isGameOver = true;
                    break;
                }
            }
        }

        /* アイテム取得判定 */
        for (int i = items.size() - 1; i >= 0; i--) {
            Item item = items.get(i);
            if (isColliding(player.getX(), player.getY(), Player.getSize(), Player.getSize(),
                    item.getX(), item.getY(), Item.getSize(), Item.getSize())) {
                items.remove(i);
                System.out.println("Item Get!");
            }
        }

        /* 落下判定 */
        if (player.getY() > height) {
            isGameOver = true;
        }
    }

    private boolean isColliding(double x1, double y1, double w1, double h1,
            double x2, double y2, double w2, double h2) {
        return x1 < x2 + w2 && x1 + w1 > x2 &&
                y1 < y2 + h2 && y1 + h1 > y2;
    }

    /* メッセージ描画 */
    private void drawMessage(GraphicsContext gc, String text, Color color) {
        gc.setFill(color);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        gc.fillText(text, width / 2.0 - 15 * text.length(), height / 2.0);
    }

    private void drawSubMessage(GraphicsContext gc, String text, int yOffset) {
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Arial", FontWeight.NORMAL, 20));
        gc.fillText(text, width / 2.0 - 5 * text.length(), height / 2.0 + yOffset);
    }
}