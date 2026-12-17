package bank;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import web.Http;
import web.Json;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Receives the requests from bank.html.
 *
 *   GET  /api/bank              balances
 *   POST /api/bank/transfer     amount (as text), nocatch=true|false
 *   POST /api/bank/builtin      kind=aio|div0  (built-in exceptions)
 *   POST /api/bank/reset
 */
public class BankApi implements HttpHandler {

    private final Account a = new Account("ACC-1001", 5000);
    private final Account b = new Account("ACC-2002", 1200);

    /** Remembers which blocks of the try / catch / finally code ran, for the web page. */
    static class Trace {
        final Map<String, String> status = new LinkedHashMap<>();
        final Map<String, String> label = new LinkedHashMap<>();
        final List<String> console = new ArrayList<>();
        String last;                                   // last step entered inside a try
        void ran(String step) { status.put(step, "run"); last = step; }
        void fin(String step, String line) { status.put(step, "fin"); console.add(line); }
        void caught(String block, Exception e) {
            status.put(last, "boom");
            label.put(last, "throw " + e.getClass().getSimpleName());
            status.put(block, "boom");
            label.put(block, "caught");
        }
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        Map<String, String> p = Http.params(ex);
        switch (Http.route(ex, "/api/bank")) {
            case "/":         Http.json(ex, 200, balances()); break;
            case "/transfer": transfer(ex, p.getOrDefault("amount", ""), "true".equals(p.get("nocatch"))); break;
            case "/builtin":  builtin(ex, p.getOrDefault("kind", "")); break;
            case "/reset":    a.reset(); b.reset(); Http.json(ex, 200, balances()); break;
            default:          Http.error(ex, 404, "Unknown action");
        }
    }

    private Json.Raw balances() {
        return Json.obj("A", a.balance(), "B", b.balance());
    }

    // ---------------- Exceptions ----------------

    /** Chained exception: wraps the low-level NumberFormatException as the cause. */
    static double parseAmount(String text) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException nfe) {
            IllegalArgumentException e = new IllegalArgumentException("Bad amount entered: " + text);
            e.initCause(nfe);
            throw e;
        }
    }

    static void transfer(Account from, Account to, double amt) throws InsufficientFundsException {
        from.withdraw(amt);
        to.deposit(amt);
    }

    /** The normal version: nested try, three catch blocks and two finally blocks. */
    private Json.Raw transferWithCatch(String text, Trace t) {
        Json.Raw threads = null;
        String kind = "ok";
        t.ran("outerTry");
        try {
            t.ran("parse");
            double amt = parseAmount(text);
            try {                                                    // nested try
                t.ran("innerTry");
                t.ran("withdraw");
                transfer(a, b, amt);
                t.console.add("  Success. " + a.id() + " = Rs " + a.balance());
                t.ran("notify");
                threads = sendNotifications("Rs " + amt + " sent to " + b.id());
            } finally {
                t.fin("innerFin", "  (inner finally: session closed)");
            }
        } catch (InsufficientFundsException e) {                     // custom, checked
            t.caught("c1", e);
            t.console.add("  FAILED: " + e.getMessage());
            kind = "c1";
        } catch (InvalidAmountException e) {                         // custom, unchecked
            t.caught("c2", e);
            t.console.add("  REJECTED: " + e.getMessage());
            kind = "c2";
        } catch (IllegalArgumentException e) {                       // chained
            t.caught("c3", e);
            t.console.add("  ERROR: " + e.getMessage());
            t.console.add("  Caused by: " + e.getCause());
            kind = "c3";
        } finally {
            t.fin("outerFin", "  finally: request logged");
        }
        return Json.obj("kind", kind, "threads", threads);
    }

    /** The same code with the catch blocks removed: exceptions escape this method. */
    private Json.Raw transferNoCatch(String text, Trace t) throws Exception {
        Json.Raw threads;
        t.ran("outerTry");
        try {
            t.ran("parse");
            double amt = parseAmount(text);
            try {
                t.ran("innerTry");
                t.ran("withdraw");
                transfer(a, b, amt);
                t.console.add("  Success. " + a.id() + " = Rs " + a.balance());
                t.ran("notify");
                threads = sendNotifications("Rs " + amt + " sent to " + b.id());
            } finally {
                t.fin("innerFin", "  (inner finally: session closed)");
            }
        } finally {
            t.fin("outerFin", "  finally: request logged");
        }
        return Json.obj("kind", "ok", "threads", threads);
    }

    private void transfer(HttpExchange ex, String text, boolean noCatch) throws IOException {
        Trace t = new Trace();
        t.console.add("Transfer request: Rs " + text);
        Json.Raw result;
        if (!noCatch) {
            result = transferWithCatch(text, t);
        } else {
            try {
                result = transferNoCatch(text, t);
            } catch (Exception e) {
                // No catch block handled it. A real program would now stop, and Java's
                // default handler would print this stack trace:
                t.status.put(t.last, "boom");
                t.label.put(t.last, "throw " + e.getClass().getSimpleName());
                StringBuilder sb = new StringBuilder("Exception in thread \"" + Thread.currentThread().getName() + "\" " + e);
                StackTraceElement[] st = e.getStackTrace();
                for (int i = 0; i < Math.min(4, st.length); i++) sb.append("\n\tat ").append(st[i]);
                if (e.getCause() != null) sb.append("\nCaused by: ").append(e.getCause());
                result = Json.obj("kind", "uncaught", "trace", sb.toString());
            }
        }
        Http.json(ex, 200, Json.obj("status", t.status, "labels", t.label, "console", t.console,
                "result", result, "balances", balances()));
    }

    private void builtin(HttpExchange ex, String kind) throws IOException {
        int[] daily = {2, 4};
        String code, caught;
        if ("aio".equals(kind)) {
            code = "int[] daily = {2, 4};\nSystem.out.println(daily[5]);";
            try {
                System.out.println(daily[5]);
                caught = "no exception";
            } catch (ArrayIndexOutOfBoundsException | ArithmeticException e) {   // multi-catch
                caught = e.toString() + "\ncaught by: catch (ArrayIndexOutOfBoundsException | ArithmeticException e)";
            }
        } else {
            code = "int perDay = 100 / (daily.length - 2);";
            try {
                int perDay = 100 / (daily.length - 2);
                caught = "perDay = " + perDay;
            } catch (ArithmeticException e) {
                caught = e.toString();
            }
        }
        Http.json(ex, 200, Json.obj("text", code + "\n" + caught));
    }

    // ---------------- Threads ----------------

    /** Starts three threads, waits for them with join(), and returns what happened. */
    private Json.Raw sendNotifications(String msg) {
        Timeline tl = new Timeline();
        List<String> states = new ArrayList<>();
        Thread me = Thread.currentThread();

        NotificationThread sms = new NotificationThread("SMS", msg, tl);
        NotificationThread email = new NotificationThread("Email", msg, tl);
        Thread audit = new Thread(new AuditLogger(tl), "Audit");

        sms.setPriority(Thread.MAX_PRIORITY);      // 10
        email.setPriority(Thread.NORM_PRIORITY);   // 5
        audit.setPriority(Thread.MIN_PRIORITY);    // 1

        states.add("sms.getState() before start(): " + sms.getState());
        long startAt = tl.now();
        sms.start();
        email.start();
        audit.start();
        states.add("sms.isAlive() after start(): " + sms.isAlive());
        tl.segment(me.getName(), "run", 0, tl.now());

        long joinAt = tl.now();
        try {
            sms.join();                            // wait until each thread finishes
            email.join();
            audit.join();
        } catch (InterruptedException e) {
            me.interrupt();
        }
        tl.segment(me.getName(), "wait", joinAt, tl.now());
        states.add("sms.getState() after join(): " + sms.getState() + ", isAlive(): " + sms.isAlive());

        List<Object> rows = new ArrayList<>();
        rows.add(Json.obj("name", me.getName(), "info", "request thread · priority " + me.getPriority()));
        rows.add(Json.obj("name", "SMS", "info", "extends Thread · priority " + sms.getPriority()));
        rows.add(Json.obj("name", "Email", "info", "extends Thread · priority " + email.getPriority()));
        rows.add(Json.obj("name", "Audit", "info", "Runnable · priority " + audit.getPriority()));

        List<Object> segs = new ArrayList<>();
        for (Object[] s : tl.segments()) segs.add(Json.obj("who", s[0], "kind", s[1], "from", s[2], "to", s[3]));
        List<Object> msgs = new ArrayList<>();
        for (Object[] m : tl.messages()) msgs.add(Json.obj("at", m[0], "who", m[1], "text", m[2]));

        return Json.obj("rows", rows, "segments", segs, "messages", msgs, "states", states,
                "total", tl.now(), "started", startAt);
    }
}
