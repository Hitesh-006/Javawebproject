package web;

import java.util.Collection;
import java.util.Iterator;
import java.util.Map;

/**
 * A tiny JSON writer, so the project needs no external library.
 * The browser understands JSON, so every API answer is built with this class.
 */
public final class Json {

    /** Text that is already valid JSON and must not be quoted again. */
    public static final class Raw {
        private final String text;
        public Raw(String text) { this.text = text; }
        @Override public String toString() { return text; }
    }

    private Json() { }   // only static methods: no objects needed

    /** Builds a JSON object from key, value, key, value ... */
    public static Raw obj(Object... keysAndValues) {
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < keysAndValues.length; i += 2) {
            if (i > 0) sb.append(',');
            sb.append(quote(String.valueOf(keysAndValues[i]))).append(':').append(value(keysAndValues[i + 1]));
        }
        return new Raw(sb.append('}').toString());
    }

    /** Converts any supported Java value into JSON text. */
    public static String value(Object v) {
        if (v == null) return "null";
        if (v instanceof Raw) return v.toString();
        if (v instanceof String) return quote((String) v);
        if (v instanceof Number || v instanceof Boolean) return v.toString();
        if (v instanceof int[]) {
            StringBuilder sb = new StringBuilder("[");
            int[] a = (int[]) v;
            for (int i = 0; i < a.length; i++) sb.append(i > 0 ? "," : "").append(a[i]);
            return sb.append(']').toString();
        }
        if (v instanceof Collection) {
            StringBuilder sb = new StringBuilder("[");
            Iterator<?> it = ((Collection<?>) v).iterator();
            while (it.hasNext()) { sb.append(value(it.next())); if (it.hasNext()) sb.append(','); }
            return sb.append(']').toString();
        }
        if (v instanceof Map) {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> e : ((Map<?, ?>) v).entrySet()) {
                if (!first) sb.append(',');
                first = false;
                sb.append(quote(String.valueOf(e.getKey()))).append(':').append(value(e.getValue()));
            }
            return sb.append('}').toString();
        }
        return quote(v.toString());
    }

    /** Puts text in quotes and escapes special characters. */
    public static String quote(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.append('"').toString();
    }
}
