package bank;

/** A thread made by EXTENDING Thread. The constructor calls the base-class constructor with super(name). */
public class NotificationThread extends Thread {
    private final String text;
    private final Timeline timeline;

    public NotificationThread(String channel, String text, Timeline timeline) {
        super(channel);                  // Thread(String name): sets the thread's name
        this.text = text;
        this.timeline = timeline;
    }

    @Override
    public void run() {                  // runs in the NEW thread after start()
        long mark = timeline.now();
        for (int i = 1; i <= 2; i++) {
            timeline.message(getName(), text + " (try " + i + ")");
            timeline.segment(getName(), "run", mark, timeline.now());
            long sleepStart = timeline.now();
            try {
                Thread.sleep(300);       // TIMED_WAITING: other threads get the CPU
            } catch (InterruptedException e) {
                timeline.message(getName(), "interrupted");
                return;
            }
            timeline.segment(getName(), "sleep", sleepStart, timeline.now());
            mark = timeline.now();
        }
        timeline.segment(getName(), "run", mark, timeline.now());
    }
}
