/**
 * 画面切り替えや共有リソースへのアクセスを提供するインターフェース。
 */
public interface ScreenSwitcher {

    /**
     * 画面を切り替えます。
     * 
     * @param newScreen 新しい画面
     */
    void changeScreen(Screen newScreen);

    /**
     * タイルマップを取得します。
     * 
     * @return タイルマップ
     */
    TileMap getTileMap();

    /**
     * スコアマネージャーを取得します。
     * 
     * @return スコアマネージャー
     */
    ScoreManager getScoreManager();

}