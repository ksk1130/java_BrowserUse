package org.example;

import org.example.browseruse.BrowserPlanner;
import org.example.browseruse.BrowserPlannerFactory;
import org.example.browseruse.BrowserUseConfig;
import org.example.browseruse.BrowserUseRunner;

import java.io.IOException;

public final class App {
    /**
     * アプリケーションの起点です。
     *
     * @param args URL と目的、任意の実行オプション
     */
    public static void main(String[] args) {
        if (args.length > 0 && "--serve-sample".equals(args[0])) {
            try {
                new LocalSampleServer(18080).start();
            } catch (IOException ex) {
                throw new IllegalStateException("Failed to start local sample server", ex);
            }
            return;
        }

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
        System.out.println("Sample server: java -jar app.jar --serve-sample");
        System.out.println("Separate process: .\\gradlew.bat :app:runSampleServer");
    }
}
