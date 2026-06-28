package org.example.browseruse;

/**
 * 画面上で操作対象になりうる要素の軽量表現です。
 *
 * @param index 番号
 * @param tagName HTML タグ名
 * @param role ARIA ロール
 * @param text 要素テキスト
 * @param placeholder プレースホルダー
 * @param value 現在値
 * @param selector Playwright で使うセレクタ
 * @param enabled 有効状態
 * @param visible 表示状態
 */
public record InteractiveElement(
        int index,
        String tagName,
        String role,
        String text,
        String placeholder,
        String value,
        String selector,
        boolean enabled,
        boolean visible) {

    /**
     * 要素のラベルを返します。
     * @return 要素のラベル
     */
    public String label() {
        StringBuilder builder = new StringBuilder();
        builder.append("[").append(index).append("] <").append(tagName).append(">");
        if (text != null && !text.isBlank()) {
            builder.append(' ').append(text);
        }
        if (placeholder != null && !placeholder.isBlank()) {
            builder.append(" placeholder=").append(placeholder);
        }
        if (role != null && !role.isBlank()) {
            builder.append(" role=").append(role);
        }
        return builder.toString();
    }
}