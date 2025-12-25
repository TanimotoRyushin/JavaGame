/**
 * マップ上のタイルの種類を定義するクラス。
 */
public class Tile {
    /** 空白 */
    public static final int EMPTY = 0;
    /** 地面 */
    public static final int GROUND = 1;
    /** ブロック */
    public static final int BLOCK = 2;
    /** プレイヤーの開始位置 */
    public static final int PLAYER_START = 3;
    /** 敵 */
    public static final int ENEMY = 4;
    /** ゴール */
    public static final int GOAL = 5;
    /** 使用済みブロック */
    public static final int USED = 6;
}