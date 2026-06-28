package org.example.browseruse;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

/**
 * Playwright と LLM をつないで 1 連の操作を実行します。
 */
public final class BrowserUseRunner {
    private final BrowserUseConfig config;
    private final BrowserPlanner planner;
    private final InteractiveElementExtractor extractor;
    private final BrowserActionExecutor executor;

    /**
     * ブラウザ操作の設定とプランナーを指定して BrowserUseRunner を生成します。
     * @param config ブラウザ操作の設定
     * @param planner ブラウザ操作のプランナー
     */
    public BrowserUseRunner(BrowserUseConfig config, BrowserPlanner planner) {
        this(config, planner, new InteractiveElementExtractor(), new BrowserActionExecutor());
    }

    /**
     * ブラウザ操作の設定、プランナー、要素抽出器、アクション実行者を指定して BrowserUseRunner を生成します。
     * @param config ブラウザ操作の設定
     * @param planner ブラウザ操作のプランナー
     * @param extractor インタラクティブ要素抽出器
     * @param executor ブラウザアクション実行者
     */
    public BrowserUseRunner(BrowserUseConfig config, BrowserPlanner planner, InteractiveElementExtractor extractor, BrowserActionExecutor executor) {
        this.config = config;
        this.planner = planner;
        this.extractor = extractor;
        this.executor = executor;
    }

    /**
     * ブラウザを起動し、指定された URL にアクセスして、LLMに従って操作を実行します。
     */
    public void run() {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(config.headless()));
            Page page = browser.newPage();
            page.navigate(config.startUrl());

            for (int step = 1; step <= config.maxSteps(); step++) {
                PageSnapshot snapshot = extractor.capture(page);
                System.out.printf("Step %d: %d candidate elements%n", step, snapshot.elements().size());
                BrowserAction action = planner.decide(config.goal(), snapshot);
                System.out.printf("Action: %s target=%d value=%s%n", action.type(), action.target(), action.value());

                if (action.type() == BrowserActionType.DONE) {
                    break;
                }

                executor.execute(page, snapshot, action);
                page.waitForLoadState();
            }

            browser.close();
        }
    }
}