import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class SimplePOS {

    static final Path DB_FILE = Paths.get("orders_db.txt");
    static final Path HTML_FILE = Paths.get("web", "index.html");

    public static void main(String[] args) throws IOException {
        if (!Files.exists(DB_FILE)) {
            Files.createFile(DB_FILE);
        }

        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // 1. Serve web/index.html
        server.createContext("/", exchange -> {
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                byte[] htmlBytes = Files.readAllBytes(HTML_FILE);
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(200, htmlBytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(htmlBytes);
                }
            }
        });

        // 2. Load all saved bills (GET) or save a new bill (POST)
        server.createContext("/api/orders", exchange -> {
            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                List<String> lines = Files.readAllLines(DB_FILE, StandardCharsets.UTF_8)
                        .stream()
                        .filter(line -> !line.isBlank())
                        .collect(Collectors.toList());
                String jsonArray = "[" + String.join(",", lines) + "]";
                sendJson(exchange, jsonArray);
            } else if ("POST".equalsIgnoreCase(method)) {
                String billJson = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8).trim();
                Files.writeString(DB_FILE, billJson + System.lineSeparator(), StandardCharsets.UTF_8, StandardOpenOption.APPEND);
                System.out.println("\n[NEW BILL SAVED] " + billJson);
                sendJson(exchange, "{\"status\":\"saved\"}");
            }
        });

        server.setExecutor(null);
        server.start();

        System.out.println("====================================================");
        System.out.println("SpiceCraft POS running at http://localhost:" + port);
        System.out.println("Database file: " + DB_FILE.toAbsolutePath());
        System.out.println("Terminal commands: 'show' | 'clear' | 'exit'");
        System.out.println("====================================================");

        if (System.console() != null) {
            try (Scanner scanner = new Scanner(System.in)) {
                while (scanner.hasNextLine()) {
                    String cmd = scanner.nextLine().trim().toLowerCase();
                    if ("show".equals(cmd)) {
                        List<String> rows = Files.readAllLines(DB_FILE, StandardCharsets.UTF_8);
                        System.out.println("\n--- SAVED BILLS (" + rows.size() + ") ---");
                        rows.forEach(r -> System.out.println("• " + r));
                        System.out.println("--------------------------\n");
                    } else if ("clear".equals(cmd)) {
                        Files.writeString(DB_FILE, "", StandardCharsets.UTF_8);
                        System.out.println("Database cleared.");
                    } else if ("exit".equals(cmd)) {
                        server.stop(0);
                        System.out.println("Server stopped.");
                        break;
                    }
                }
            }
        }
    }

    private static void sendJson(HttpExchange exchange, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}