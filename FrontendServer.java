import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.concurrent.Executors;

public class FrontendServer {
    static final String ROOT = "e:\\AI Railway Complaint System\\frontend";
    static final int PORT = 5500;

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/", new StaticHandler());
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        System.out.println("===================================================");
        System.out.println(" Frontend Server running at: http://localhost:" + PORT);
        System.out.println(" Open your browser at:       http://localhost:" + PORT + "/index.html");
        System.out.println("===================================================");
    }

    static class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String uriPath = exchange.getRequestURI().getPath();
            if (uriPath.equals("/")) uriPath = "/index.html";

            File file = new File(ROOT + uriPath);
            if (!file.exists() || file.isDirectory()) {
                // Try index.html fallback
                file = new File(ROOT + uriPath + "/index.html");
                if (!file.exists()) {
                    String msg = "404 Not Found: " + uriPath;
                    exchange.sendResponseHeaders(404, msg.length());
                    exchange.getResponseBody().write(msg.getBytes());
                    exchange.close();
                    return;
                }
            }

            String mime = getMime(file.getName());
            byte[] bytes = Files.readAllBytes(file.toPath());
            exchange.getResponseHeaders().set("Content-Type", mime);
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        }

        String getMime(String name) {
            if (name.endsWith(".html")) return "text/html; charset=utf-8";
            if (name.endsWith(".css"))  return "text/css";
            if (name.endsWith(".js"))   return "application/javascript";
            if (name.endsWith(".json")) return "application/json";
            if (name.endsWith(".png"))  return "image/png";
            if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return "image/jpeg";
            if (name.endsWith(".svg"))  return "image/svg+xml";
            if (name.endsWith(".ico"))  return "image/x-icon";
            return "application/octet-stream";
        }
    }
}
