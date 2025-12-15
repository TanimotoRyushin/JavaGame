import java.util.ArrayList;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class TileMap {
    private int rows;
    private int cols;
    private int[][] map;
    private static double tileSize;

    private ArrayList<Enemy> enemies = new ArrayList<>();
    private ArrayList<Item> items = new ArrayList<>();
    private double playerStartX;
    private double playerStartY;
    private double goalX, goalY;

    public TileMap(String[] mapStr) {
        rows = mapStr.length;
        cols = mapStr[0].length();
        tileSize = 35;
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
    }

    public void render(GraphicsContext gc, double cameraX) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int t = map[r][c];

                double drawX = c * tileSize - cameraX;
                if (drawX < -tileSize || drawX > 800)
                    continue;

                switch (t) {
                    case Tile.GROUND:
                        gc.setFill(Color.BROWN);
                        gc.fillRect(drawX, r * tileSize, tileSize, tileSize);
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

                // if (t == Tile.GROUND) {
                // gc.setFill(Color.BROWN);
                // gc.fillRect(drawX, r * tileSize, tileSize, tileSize);
                // }
                // if (t == Tile.BLOCK) {
                // gc.setFill(Color.GOLD);
                // gc.fillRect(drawX, r * tileSize, tileSize, tileSize);
                // }
                // if (t == Tile.USED) {
                // gc.setFill(Color.BROWN);
                // gc.fillRect(drawX, r * tileSize, tileSize, tileSize);
                // }
            }
        }
    }

    public boolean isGround(double x, double y) {
        int tx = (int) (x / tileSize);
        int ty = (int) (y / tileSize);
        if (tx < 0 || tx >= cols || ty < 0 || ty >= rows)
            return false;
        int t = map[ty][tx];
        return t == Tile.GROUND || t == Tile.BLOCK || t == Tile.USED;
    }

    public boolean isWall(double x, double y) {
        int tx = (int) (x / tileSize);
        int ty = (int) (y / tileSize);
        if (tx < 0 || tx >= cols || ty < 0 || ty >= rows)
            return true;
        int t = map[ty][tx];
        return t == Tile.GROUND || t == Tile.BLOCK || t == Tile.USED;
    }

    public void hitBlock(double x, double y) {
        int tx = (int) (x / tileSize);
        int ty = (int) (y / tileSize);

        if (tx >= 0 && tx < cols && ty >= 0 && ty < rows) {
            if (map[ty][tx] == Tile.BLOCK) {
                map[ty][tx] = Tile.USED;
                // ブロックの上にアイテムを出現させる
                items.add(new Item(tx * tileSize, (ty - 1) * tileSize));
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
}