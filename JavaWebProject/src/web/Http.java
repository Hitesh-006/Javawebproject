package web;

import com.sun.net.httpserver.HttpExchange;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Helper methods for reading a browser request and sending an answer. */
public final class Http {

    private Http() { }

    /** Reads parameters from the URL (?a=1&b=2) and from a form-encoded POST body. */
    public static Map<String, String> params(HttpExchange ex) throws IOException {
        Map<String, String> map = new HashMap<>();
        parseInto(map, ex.getRequestURI().getRawQuery());
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            parseInto(map, readAll(ex.getRequestBody()));
        }
        return map;
    }

    private static void parseInto(Map<String, String> map, String text) {
        if (text == null || text.isEmpty()) return;
        for (String pair : text.split("&")) {
            int eq = pair.indexOf('=');
            String key = eq < 0 ? pair : pair.substring(0, eq);
            String val = eq < 0 ? "" : pair.substring(eq + 1);
            map.put(decode(key), decode(val));
        }
    }

    private static String decode(String s) {
        return URLDecoder.decode(s, StandardCharsets.UTF_8);
    }

    private static String readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
        return out.toString(StandardCharsets.UTF_8);
    }

    /** The part of the path after a prefix, e.g. "/api/students/create" minus "/api/students" = "/create". */
    public static String route(HttpExchange ex, String prefix) {
        String p = ex.getRequestURI().getPath().substring(prefix.length());
        return p.isEmpty() ? "/" : p;
    }

    /** Sends JSON back to the browser. */
    public static void json(HttpExchange ex, int status, Object body) throws IOException {
        send(ex, status, "application/json; charset=utf-8", Json.value(body).getBytes(StandardCharsets.UTF_8));
    }

    /** Sends an error message as JSON: {"error": "..."} */
    public static void error(HttpExchange ex, int status, String message) throws IOException {
        json(ex, status, Json.obj("error", message));
    }

    public static void send(HttpExchange ex, int status, String type, byte[] bytes) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {   // try-with-resources closes the stream
            os.write(bytes);
        }
    }
}
