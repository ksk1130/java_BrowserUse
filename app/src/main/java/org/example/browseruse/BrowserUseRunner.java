package org.example.browseruse;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.BrowserType.LaunchOptions;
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
     * 
     * @param config  ブラウザ操作の設定
     * @param planner ブラウザ操作のプランナー
     */
    public BrowserUseRunner(BrowserUseConfig config, BrowserPlanner planner) {
        this(config, planner, new InteractiveElementExtractor(), new BrowserActionExecutor());
    }

    /**
     * ブラウザ操作の設定、プランナー、要素抽出器、アクション実行者を指定して BrowserUseRunner を生成します。
     * 
     * @param config    ブラウザ操作の設定
     * @param planner   ブラウザ操作のプランナー
     * @param extractor インタラクティブ要素抽出器
     * @param executor  ブラウザアクション実行者
     */
    public BrowserUseRunner(BrowserUseConfig config, BrowserPlanner planner, InteractiveElementExtractor extractor,
            BrowserActionExecutor executor) {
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
            BrowserType.LaunchOptions options = getBrowserLaunchOptions();

            // browser も自動クローズの対象にするか、最後に必ず close する
            try (Browser browser = playwright.chromium().launch(options)) {
                Page originalPage = browser.newPage();
                originalPage.navigate(config.startUrl());

                // 現在操作対象としているページを追跡する変数 (再代入可能)
                Page currentPage = originalPage;

                for (int step = 1; step <= config.maxSteps(); step++) {
                    PageSnapshot snapshot = extractor.capture(currentPage);
                    System.out.printf("Step %d: %d candidate elements%n", step, snapshot.elements().size());
                    BrowserAction action = planner.decide(config.goal(), snapshot);
                    System.out.printf("Action: %s target=%d value=%s%n", action.type(), action.target(),
                            action.value());

                    if (action.type() == BrowserActionType.DONE) {
                        break;
                    }

                    // ラムダ式の中で使うために「確実に値が変わらない変数」をコピーで作る
                    final Page executionPage = currentPage;

                    // ポップアップの検出と切り替え
                    try {
                        Page popup = executionPage.waitForPopup(() -> {
                            // finalな変数である executionPage を使用するのでエラーにならない
                            executor.execute(executionPage, snapshot, action);
                        });
                        if (popup != null) {
                            currentPage = popup; // 次のステップからはポップアップ側を操作
                            System.out.println("Popup detected and switched to popup page");
                        }
                    } catch (RuntimeException e) {
                        // ポップアップがない場合は通常通り実行
                        executor.execute(currentPage, snapshot, action);
                    }
                    currentPage.waitForLoadState();
                }

                // browser は try-with-resources で自動クローズされるため明示的な close は不要になります
            }
        }
    }

    /**
     * ブラウザの起動オプションを取得します。
     * 
     * @return ブラウザの起動オプション
     */
    private LaunchOptions getBrowserLaunchOptions() {
        LaunchOptions options = new LaunchOptions();
        // 既存の Chrome / Edge を使う
        options.setChannel("msedge");
        options.setHeadless(config.headless());
        return options;
    }
}