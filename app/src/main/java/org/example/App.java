package org.example;

import org.example.browseruse.BrowserPlanner;
import org.example.browseruse.BrowserPlannerFactory;
import org.example.browseruse.BrowserUseConfig;
import org.example.browseruse.BrowserUseRunner;

public final class App {
    /**
     * アプリケーションの起点です。
     *
     * @param args URL と目的、任意の実行オプション
     */
    public static void main(String[] args) {
        BrowserUseConfig config = BrowserUseConfig.fromArgs(args);
        if (config == null) {
            printUsage();
            return;
        }

        BrowserPlanner planner = BrowserPlannerFactory.create(config);
        new BrowserUseRunner(config, planner).run();
    }

    /**
     * コマンドライン引数の使い方を表示します。
     */
    private static void printUsage() {
        System.out.println("Usage: java -jar app.jar <url> <goal> [--steps=3] [--headless=true|false]");
        System.out.println("Example: java -jar app.jar https://example.com \"click the login button\"");
    }
}
