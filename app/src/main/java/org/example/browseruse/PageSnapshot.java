package org.example.browseruse;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

/**
 * 1 回の推論に渡すページ状態です。
 *
 * @param screenshot PNG バイト列
 * @param elements 操作対象候補
 * @param modalOpen モーダルが前面にあるかどうか
 * @param modalDescription モーダルの説明文
 */
public record PageSnapshot(byte[] screenshot, List<InteractiveElement> elements, boolean modalOpen, String modalDescription) {
    /**
     * elements を不変リストに変換します。
     */
    public PageSnapshot {
        elements = List.copyOf(elements);
    }

    /**
     * PNG バイト列を Base64 文字列に変換します。
     * @return Base64 文字列
     */
    public String screenshotBase64() {
        return Base64.getEncoder().encodeToString(screenshot);
    }

    /**
     * 指定されたインデックスの要素を返します。
     * @param index インデックス
     * @return 指定されたインデックスの要素
     */
    public Optional<InteractiveElement> findElement(int index) {
        for (InteractiveElement element : elements) {
            if (element.index() == index) {
                return Optional.of(element);
            }
        }
        return Optional.empty();
    }

    /**
     * 有効かつ表示されている要素のリストを返します。
     * @return 有効かつ表示されている要素のリスト
     */
    public List<InteractiveElement> visibleElements() {
        List<InteractiveElement> visible = new ArrayList<>();
        for (InteractiveElement element : elements) {
            if (element.visible() && element.enabled()) {
                visible.add(element);
            }
        }
        return List.copyOf(visible);
    }
}