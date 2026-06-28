package org.example.browseruse;

import java.util.Locale;

/**
 * ブラウザ実行の設定です。
 *
 * @param startUrl  初期 URL
 * @param goal      ユーザーの目的
 * @param headless  ヘッドレス実行の有無
 * @param maxSteps  最大ステップ数
 * @param modelName LangChain4j のモデル名
 * @param apiKey    OpenAI 互換 API キー
 */
public record BrowserUseConfig(String startUrl, String goal, boolean headless, int maxSteps, String modelName,
        String apiKey) {

    /**
     * コマンドライン引数から BrowserUseConfig を生成します。
     * 
     * @param args コマンドライン引数
     * @return BrowserUseConfig または null (引数が不正な場合)
     */
    public static BrowserUseConfig fromArgs(String[] args) {
        if (args == null || args.length < 2) {
            return null;
        }

        String startUrl = args[0];
        String goal = args[1];
        boolean headless = false;
        int maxSteps = 5;
        String modelName = System.getenv().getOrDefault("BROWSER_USE_MODEL", "gpt-4o-mini");
        String apiKey = System.getenv().getOrDefault("OPENAI_API_KEY", "");

        for (int index = 2; index < args.length; index++) {
            String argument = args[index];
            if (argument.startsWith("--headless=")) {
                headless = Boolean.parseBoolean(argument.substring("--headless=".length()));
                continue;
            }
            if (argument.startsWith("--steps=")) {
                maxSteps = Integer.parseInt(argument.substring("--steps=".length()));
                continue;
            }
            if (argument.startsWith("--model=")) {
                modelName = argument.substring("--model=".length());
                continue;
            }
            if (argument.startsWith("--api-key=")) {
                apiKey = argument.substring("--api-key=".length());
            }
        }

        return new BrowserUseConfig(startUrl, goal, headless, maxSteps, modelName, apiKey);
    }

    /**
     * API キーが設定されているかどうかを返します。
     * 
     * @return true なら API キーが設定されていることを示します。
     */
    public boolean hasApiKey() {
        return apiKey != null && !apiKey.isBlank();
    }

    /**
     * モデル名を正規化して返します。
     * 
     * @return 正規化されたモデル名
     */
    public String normalizedModelName() {
        return modelName == null ? "gpt-4o-mini" : modelName.toLowerCase(Locale.ROOT);
    }
}