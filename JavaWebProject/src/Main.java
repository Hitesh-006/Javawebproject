import bank.BankApi;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import fleet.FleetApi;
import quiz.QuizApi;
import shop.ShopApi;
import students.StudentApi;
import web.Http;
import web.Json;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Starts the web server. The browser pages in /public only show the screens;
 * every button sends a request here, and the Java classes do the work.
 *
 *   Module 1: quiz.*   Module 2: students.*   Module 3: fleet.*   Module 4: bank.*   Module 5: shop.*
 */
public class Main {

    static final int PORT = 8080;
    static final Path PUBLIC = findPublicFolder();

    /**
     * Finds the "public" folder with the web pages. It looks in the folder the program
     * was started from and in the folders above it, so it works from run.bat, from a
     * terminal and from the Run button in VS Code or Eclipse.
     */
    static Path findPublicFolder() {
        Path start = Paths.get("").toAbsolutePath();
        for (Path dir = start; dir != null; dir = dir.getParent()) {
            if (Files.isRegularFile(dir.resolve("public").resolve("index.html"))) return dir.resolve("public");
            Path inner = dir.resolve("JavaWebProject").resolve("public");
            if (Files.isRegularFile(inner.resolve("index.html"))) return inner;
        }
        return start.resolve("public");
    }

    public static void main(String[] args) throws IOException {
        // Port: from the command line, else from the PORT setting a hosting site gives, else 8080
        String envPort = System.getenv("PORT");
        int port = args.length > 0 ? Integer.parseInt(args[0])
                 : envPort != null ? Integer.parseInt(envPort) : PORT;
        // Listen on every network address, so a hosting site can reach the server
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Each URL prefix is handled by one Java object (an HttpHandler)
        server.createContext("/api/quiz", new QuizApi());
        server.createContext("/api/students", new StudentApi());
        server.createContext("/api/fleet", new FleetApi());
        server.createContext("/api/bank", new BankApi());
        server.createContext("/api/shop", new ShopApi());
        server.createContext("/api/info", ex -> Http.json(ex, 200, Json.obj(
                "java", System.getProperty("java.version"),
                "mainThread", "main")));
        server.createContext("/", Main::serveFile);   // HTML, CSS and JS files

        server.start();
        if (!Files.isDirectory(PUBLIC)) {
            System.out.println("WARNING: web pages not found. Start the program from the JavaWebProject folder.");
        }
        System.out.println("Web pages folder: " + PUBLIC);
        System.out.println("Server running in thread: " + Thread.currentThread().getName());
        System.out.println("Java version: " + System.getProperty("java.version"));
        System.out.println("Open http://localhost:" + port + " in your browser.  (Ctrl+C to stop)");
    }

    /** Sends a file from the public folder, e.g. /students.html */
    private static void serveFile(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";
        Path file = PUBLIC.resolve(path.substring(1)).normalize();
        if (!file.startsWith(PUBLIC) || !Files.isRegularFile(file)) {
            Http.send(ex, 404, "text/plain", "Not found".getBytes());
            return;
        }
        String name = file.getFileName().toString();
        String type = name.endsWith(".html") ? "text/html; charset=utf-8"
                    : name.endsWith(".css") ? "text/css"
                    : name.endsWith(".js") ? "text/javascript"
                    : "application/octet-stream";
        Http.send(ex, 200, type, Files.readAllBytes(file));
    }
}
