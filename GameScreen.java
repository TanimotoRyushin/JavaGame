import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import java.util.ArrayList;

/**
 * ゲームプレイ画面クラス。
 */
class GameScreen extends Screen {
    /** ゲームの状態管理 */
    private boolean isGameOver = false;
    private boolean isGameClear = false;
    private double waitTimer = 0;
    private double timeLeft;
    private static final double TIME_LIMIT = 200.0;
    private static final int scorePerItem = 100;
    private static final int scorePerEnemy = 500;
    private static final int scorePerSecond = 10;
    private static final int scorePenalty = 500;

    /** ゲーム内のオブジェクト */
    private TileMap map;
    private Player player;
    private Goal goal;
    private ArrayList<Enemy> enemies;
    private ArrayList<Item> items;

    /**
     * ゲーム画面を生成します。
     * 
     * @param width    画面幅
     * @param height   画面高さ
     * @param switcher 画面切り替え用インターフェース
     */
    public GameScreen(int width, int height, ScreenSwitcher switcher) {
        super(width, height, switcher);
        initGame();
    }

    /**
     * ゲームの初期化を行います。
     */
    private void initGame() {
        // width/height は親クラスのフィールドを使用
        if (map == null) {
            map = switcher.getTileMap();
        }
        map.resetMap();
        player = new Player(map.getPlayerStartX(), map.getPlayerStartY());
        goal = new Goal(map.getGoalX(), map.getGoalY());
        enemies = new ArrayList<>(map.getEnemies());
        items = new ArrayList<>(map.getItems());
        isGameOver = false;
        isGameClear = false;
        timeLeft = TIME_LIMIT;
        waitTimer = 0;
        switcher.getScoreManager().reset();
    }

    @Override
    public void update() {
        if (isGameClear) {
            waitTimer += 1.0 / 60.0;
            if (waitTimer > 3.0) {
                switcher.changeScreen(new MenuScreen(width, height, switcher));
            }
            return;
        }

        if (!isGameOver) {
            timeLeft -= 1.0 / 60.0;
            if (timeLeft <= 0) {
                timeLeft = 0;
                gameOver();
            }
            player.update(map, items);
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
        scrollX = Math.min(scrollX, mapWidth - width) + map.getTileSize();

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

        /* UI描画 */
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        gc.fillText("TIME: " + (int) timeLeft, 20, 30);

        /* ゲーム終了時/ゲームクリア時 */
        if (isGameOver) {
            drawMessage(gc, "GAME OVER", Color.RED);
            drawSubMessage(gc, "Press ENTER to Edit", 40);
            drawSubMessage(gc, "Press SPACE to Retry", 70);
            drawSubMessage(gc, "Press ESC to Menu", 100);
        } else if (isGameClear) {
            drawMessage(gc, "GOAL!!", Color.BLUE);
        }
    }

    @Override
    public void handleKeyPressed(KeyCode code) {
        if (isGameClear)
            return;

        /* ゲーム終了時 */
        if (isGameOver) {
            if (code == KeyCode.ENTER) {
                map.resetMap();
                switcher.changeScreen(new MakingScreen(width, height, switcher));
            } else if (code == KeyCode.SPACE) {
                if (isGameOver) {
                    switcher.changeScreen(new GameScreen(width, height, switcher));
                }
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
                System.out.println("player index:" + (int) (player.getX() / map.getTileSize()));
                System.out.println("player pixel:" + player.getX());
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

    /**
     * 衝突判定などの内部ロジックを実行します。
     */
    private void checkCollisions() {
        /* ゴール判定 */
        if (isColliding(player.getX(), player.getY(), Player.getSize(), Player.getSize(),
                goal.getX(), goal.getY(), Goal.SIZE, Goal.SIZE)) {
            int timeBonus = (int) timeLeft * scorePerSecond;
            switcher.getScoreManager().addScore(timeBonus);
            if (switcher.getScoreManager().getScore() > 0) {
                isGameClear = true;
            } else {
                isGameOver = true;
            }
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
                    switcher.getScoreManager().addScore(scorePerEnemy);
                } else {
                    gameOver();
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
                switcher.getScoreManager().addScore(scorePerItem);
            }
        }

        /* 落下判定 */
        if (player.getY() > height) {
            gameOver();
        }
    }

    /**
     * 矩形同士の衝突判定を行います。
     */
    private boolean isColliding(double x1, double y1, double w1, double h1,
            double x2, double y2, double w2, double h2) {
        return x1 < x2 + w2 && x1 + w1 > x2 &&
                y1 < y2 + h2 && y1 + h1 > y2;
    }

    /**
     * メッセージを描画します。
     * 
     * @param gc    GraphicsContext
     * @param text  表示するテキスト
     * @param color テキストの色
     */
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

    private void gameOver() {
        if (isGameOver)
            return;
        isGameOver = true;
        switcher.getScoreManager().addScore(-scorePenalty);
        switcher.getScoreManager().setInitialScore(-scorePenalty);
    }
}