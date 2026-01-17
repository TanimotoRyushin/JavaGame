/**
 * 画面切り替えや共有リソースへのアクセスを提供するインターフェース。
 */
public interface ScreenSwitcher {

    /**
     * 画面を切り替えるメソッド。
     */
    void changeScreen(Screen newScreen);

    /**
     * タイルマップを取得
     */
    TileMap getTileMap();

    /**
     * スコアマネージャーを取得
     */
    ScoreManager getScoreManager();

    /**
     * 新しいマップを生成
     */
    void generateNewMap();

}