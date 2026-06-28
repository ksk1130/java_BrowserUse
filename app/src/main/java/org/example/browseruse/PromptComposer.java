package org.example.browseruse;

/**
 * LLM に渡すプロンプトを組み立てます。
 */
public final class PromptComposer {
    /**
     * インスタンス化を防止します。
     */
    private PromptComposer() {
    }

    /**
     * 指定されたゴールとページスナップショットに基づいて LLM に渡すプロンプトを組み立てます。
     * 
     * @param goal     ゴール
     * @param snapshot ページスナップショット
     * @return 組み立てられたプロンプト
     */
    public static String compose(String goal, PageSnapshot snapshot) {
        StringBuilder builder = new StringBuilder();
        builder.append("You are a browser automation planner.\n");
        builder.append("Goal: ").append(goal).append('\n');
        builder.append(
                snapshot.modalOpen() ? "A modal or dialog is active. Prefer its elements.\n" : "No modal is active.\n");
        if (snapshot.modalDescription() != null && !snapshot.modalDescription().isBlank()) {
            builder.append("Modal description: ").append(snapshot.modalDescription()).append('\n');
        }
        builder.append("Visible interactive elements:\n");
        for (InteractiveElement element : snapshot.elements()) {
            builder.append(element.label()).append(" selector=").append(element.selector());
            if (element.value() != null && !element.value().isBlank()) {
                builder.append(" value=").append(element.value());
            }
            builder.append('\n');
        }
        builder.append("Return exactly one JSON object with keys action, target, value, note.\n");
        builder.append("Do not return an array. Return only the next single action to perform.\n");
        builder.append("Use action CLICK, TYPE, SELECT, PRESS, or DONE.\n");
        return builder.toString();
    }
}