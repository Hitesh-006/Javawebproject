package bank;

/** A thread made by IMPLEMENTING Runnable (the class could still extend something else). */
public class AuditLogger implements Runnable {
    private final Timeline timeline;

    public AuditLogger(Timeline timeline) { this.timeline = timeline; }

    @Override
    public void run() {
        long from = timeline.now();
        String name = Thread.currentThread().getName();
        timeline.message(name, "transaction written to log");
        timeline.segment(name, "run", from, timeline.now());
    }
}
