package org.example.browseruse;

/**
 * 実行環境に応じて最適なプランナーを選びます。
 */
public final class BrowserPlannerFactory {
    private BrowserPlannerFactory() {
    }

    /**
     * 指定された設定に基づいて BrowserPlanner を生成します。
     * 
     * @param config ブラウザ操作の設定
     * @return BrowserPlanner のインスタンス
     */
    public static BrowserPlanner create(BrowserUseConfig config) {
        if (config.hasApiKey()) {
            System.out.println("Using LLM planner with model: " + config.modelName());
            return new OpenAiCompatibleBrowserPlanner(config.apiKey(), config.modelName());
        }
        throw new IllegalStateException("OPENAI_API_KEY is not set. LLM planner is required.");
    }
}