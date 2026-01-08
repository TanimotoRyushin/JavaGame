import java.util.ArrayList;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.image.Image;

/**
 * ゲームのマップ情報を管理するクラス。
 */
public class TileMap {
    private int rows;
    private int cols;
    private int[][] map;
    private int[][] initMap;
    private static double tileSize;
    private Image tileImage;

    private ArrayList<Enemy> enemies = new ArrayList<>();
    private ArrayList<Item> items = new ArrayList<>();
    private double playerStartX;
    private double playerStartY;
    private double goalX, goalY;

    /**
     * 文字列配列からマップを生成します。
     * 
     * @param mapStr マップを表す文字列配列
     */
    public TileMap(String[] mapStr) {
        rows = mapStr.length;
        cols = mapStr[0].length();
        tileSize = 30;
        tileImage = new Image("img/tile.png");
        map = new int[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                char ch = mapStr[r].charAt(c);
                switch (ch) {
                    case '#':
                        map[r][c] = Tile.GROUND;
                        break;
                    case '?':
                        map[r][c] = Tile.BLOCK;
                        break;
                    case 'P':
                        map[r][c] = Tile.PLAYER_START;
                        playerStartX = c * tileSize;
                        playerStartY = r * tileSize;
                        break;
                    case 'G':
                        map[r][c] = Tile.GOAL;
                        goalX = c * tileSize;
                        goalY = r * tileSize;
                        break;
                    case 'E':
                        map[r][c] = Tile.ENEMY;
                        enemies.add(new Enemy(c * tileSize, r * tileSize));
                        break;
                    default:
                        map[r][c] = Tile.EMPTY;
                        break;
                }
            }
        }
        // マップの初期状態を保存
        initMap = new int[rows][cols];
        for (int i = 0; i < rows; i++) {
            initMap[i] = map[i].clone();
        }
    }

    /**
     * マップの状態を初期状態にリセットします。
     */
    public void resetMap() {
        for (int i = 0; i < rows; i++) {
            map[i] = initMap[i].clone();
        }
        enemies.clear();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (map[r][c] == Tile.ENEMY) {
                    enemies.add(new Enemy(c * tileSize, r * tileSize));
                }
            }
        }
        items.clear();
    }

    /**
     * 現在のマップの状態を初期状態として保存します。
     */
    public void updateInitMap() {
        for (int i = 0; i < rows; i++) {
            initMap[i] = map[i].clone();
        }
    }

    /**
     * コースを描画します。
     * 
     * @param gc      GraphicsContext
     * @param cameraX カメラのX座標
     */
    public void render(GraphicsContext gc, double cameraX) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int t = map[r][c];

                double drawX = c * tileSize - cameraX;
                if (drawX < -tileSize || drawX > 800)
                    continue;

                switch (t) {
                    case Tile.GROUND:
                        gc.drawImage(tileImage, drawX, r * tileSize, tileSize, tileSize);
                        break;
                    case Tile.BLOCK:
                        gc.setFill(Color.GOLD);
                        gc.fillRect(drawX, r * tileSize, tileSize, tileSize);
                        break;
                    case Tile.USED:
                        gc.setFill(Color.BROWN);
                        gc.fillRect(drawX, r * tileSize, tileSize, tileSize);
                        break;
                    default:
                        break;
                }
            }
        }
    }

    /**
     * 指定された座標が地面かどうかを判定します。
     * 
     * @param x X座標
     * @param y Y座標
     * @return 地面であればtrue
     */
    public boolean isGround(double x, double y) {
        int tx = (int) (x / tileSize);
        int ty = (int) (y / tileSize);
        if (tx < 0 || tx >= cols || ty < 0 || ty >= rows)
            return false;
        int t = map[ty][tx];
        return t == Tile.GROUND || t == Tile.BLOCK || t == Tile.USED;
    }

    /**
     * 指定された座標が壁（通行不可）かどうかを判定します。
     * 
     * @param x X座標
     * @param y Y座標
     * @return 壁であればtrue
     */
    public boolean isWall(double x, double y) {
        int tx = (int) (x / tileSize);
        int ty = (int) (y / tileSize);
        if (tx < 0 || tx >= cols)
            return true;

        if (ty < 0)
            return false;

        if (ty >= rows)
            return true;

        int t = map[ty][tx];
        return t == Tile.GROUND || t == Tile.BLOCK || t == Tile.USED;
    }

    /**
     * ブロックを叩いた時の処理を行います。
     * 
     * @param x         X座標
     * @param y         Y座標
     * @param gameItems ゲーム内のアイテムリスト
     */
    public void hitBlock(double x, double y, ArrayList<Item> gameItems) {
        int tx = (int) (x / tileSize);
        int ty = (int) (y / tileSize);

        if (tx >= 0 && tx < cols && ty >= 0 && ty < rows) {
            if (map[ty][tx] == Tile.BLOCK) {
                map[ty][tx] = Tile.USED;
                // ブロックの上にアイテムを出現させる
                gameItems.add(new Item(tx * tileSize, (ty - 1) * tileSize));
            }
        }
    }

    // Getter
    public double getPlayerStartX() {
        return playerStartX;
    }

    public double getPlayerStartY() {
        return playerStartY;
    }

    public double getGoalX() {
        return goalX;
    }

    public double getGoalY() {
        return goalY;
    }

    public double getTileSize() {
        return tileSize;
    }

    public ArrayList<Enemy> getEnemies() {
        return enemies;
    }

    public ArrayList<Item> getItems() {
        return items;
    }

    public int getCols() {
        return cols;
    }

    public void setTile(int col, int row, int tileType) {
        if (col >= 0 && col < cols && row >= 0 && row < rows) {
            map[row][col] = tileType;
        }
    }

    public int getTile(int col, int row) {
        if (col >= 0 && col < cols && row >= 0 && row < rows) {
            return map[row][col];
        }
        return Tile.EMPTY;
    }
}