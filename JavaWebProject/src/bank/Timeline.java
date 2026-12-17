package bank;

import java.util.ArrayList;
import java.util.List;

/**
 * Records what each thread did and when, so the web page can draw it.
 * Several threads write here at the same time, so the methods are synchronized.
 */
public class Timeline {
    private final long start = System.currentTimeMillis();
    private final List<Object[]> segments = new ArrayList<>();   // {thread, kind, from, to}
    private final List<Object[]> messages = new ArrayList<>();   // {at, thread, text}

    public long now() { return System.currentTimeMillis() - start; }

    public synchronized void segment(String thread, String kind, long from, long to) {
        segments.add(new Object[]{thread, kind, from, to});
    }

    public synchronized void message(String thread, String text) {
        messages.add(new Object[]{now(), thread, text});
        System.out.println("    [" + thread + "] " + text);
    }

    public synchronized List<Object[]> segments() { return new ArrayList<>(segments); }
    public synchronized List<Object[]> messages() { return new ArrayList<>(messages); }
}
