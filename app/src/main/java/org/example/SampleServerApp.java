package org.example;

import java.io.IOException;

/**
 * サンプル HTML を配信するサーバー専用の起動クラスです。
 */
public final class SampleServerApp {
    /**
     * インスタンス化を防止するためのプライベートコンストラクタです。
     */
    private SampleServerApp() {
    }

    /**
     * サンプル HTML を配信するサーバーを起動します。
     * 
     * @param args コマンドライン引数。最初の引数としてポート番号を指定できます。
     */
    public static void main(String[] args) {
        int port = 18080;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Port must be an integer", ex);
            }
        }

        try {
            new LocalSampleServer(port).start();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to start local sample server", ex);
        }
    }
}
