package org.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * ローカルの静的 HTML を配信する簡易サーバです。
 */
public final class LocalSampleServer {
    private final int port;

    /**
     * 指定されたポートでローカルサンプルサーバを生成します。
     *
     * @param port サーバが待ち受けるポート番号
     */
    public LocalSampleServer(int port) {
        this.port = port;
    }

    /**
     * サーバを起動します。
     *
     * @throws IOException サーバの起動に失敗した場合
     */
    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", this::serveSamplePage);
        server.createContext("/browser-sample.html", this::serveSamplePage);
        server.createContext("/health", this::serveHealthCheck);
        server.setExecutor(null);
        server.start();
        System.out.printf("Sample page available at http://localhost:%d/%n", port);
    }

    /**
     * サンプル HTML を配信します。
     *
     * @param exchange HTTP リクエストとレスポンスの交換オブジェクト
     * @throws IOException レスポンスの書き込みに失敗した場合
     */
    private void serveSamplePage(HttpExchange exchange) throws IOException {
        byte[] body = readResource("browser-sample.html");
        if (body == null) {
            byte[] notFound = "browser-sample.html not found".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");
            exchange.sendResponseHeaders(404, notFound.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(notFound);
            }
            return;
        }

        exchange.getResponseHeaders().add("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body);
        }
    }

    /**
     * ヘルスチェック用のエンドポイントを処理します。
     *
     * @param exchange HTTP リクエストとレスポンスの交換オブジェクト
     * @throws IOException レスポンスの書き込みに失敗した場合
     */
    private void serveHealthCheck(HttpExchange exchange) throws IOException {
        byte[] body = "ok".getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body);
        }
    }

    /**
     * リソースを読み込みます。
     *
     * @param resourceName リソース名
     * @return リソースの内容、存在しない場合は null
     * @throws IOException リソースの読み込みに失敗した場合
     */
    private byte[] readResource(String resourceName) throws IOException {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(resourceName)) {
            if (stream == null) {
                return null;
            }
            return stream.readAllBytes();
        }
    }
}
