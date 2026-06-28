package org.example.browseruse;

/**
 * LLM が返す 1 手分の操作です。
 *
 * @param type 操作種別
 * @param target 番号付き要素のインデックス
 * @param value 入力値や選択値
 * @param note 補足説明
 */
public record BrowserAction(BrowserActionType type, int target, String value, String note) {
    /**
     * DONE 操作を生成します。
     *
     * @param note 補足説明
     * @return DONE 操作
     */
    public static BrowserAction done(String note) {
        return new BrowserAction(BrowserActionType.DONE, -1, "", note);
    }
}