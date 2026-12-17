package quiz;

import java.util.ArrayList;
import java.util.List;

/**
 * Module 1: one game of the quiz.
 * Shows: arrays (1-D and 2-D), primitive types, casting, operators,
 * if / else-if, switch, for, nested for, for-each with var, while, break, continue, return.
 */
public class QuizSession {

    // ---- Arrays: 1-D for questions and answers, 2-D for options ----
    static final String[] QUESTIONS = {
        "Which keyword creates an object in Java?",
        "What is the size of an int in Java?",
        "Which loop always runs at least once?",
        "What does 7 / 2 give in Java (int division)?",
        "Which operator is the ternary (?) operator?"
    };
    static final String[][] OPTIONS = {
        {"class", "new", "this", "make"},
        {"8 bits", "16 bits", "32 bits", "64 bits"},
        {"for", "while", "do-while", "for-each"},
        {"3.5", "3", "4", "3.0"},
        {"? :", "&&", "==", "+="}
    };
    static final char[] ANSWERS = {'B', 'C', 'C', 'B', 'A'};   // char literals

    static final int MARKS_PER_Q = 4;                          // a constant

    // ---- Primitive types ----
    private int index = 0;              // which question we are on
    private int score = 0;
    private byte skipped = 0;           // small number: byte is enough
    private final long startTime = System.currentTimeMillis();   // 64-bit
    private boolean finished = false;
    private boolean answeredCurrent = false;
    private final boolean[] correct = new boolean[QUESTIONS.length];
    private final char[] given = new char[QUESTIONS.length];   // what was chosen for each question

    /** The current question with its option labels A, B, C, D. */
    public List<String[]> options() {
        List<String[]> list = new ArrayList<>();
        // for loop: one pass per option of the current question
        for (int j = 0; j < OPTIONS[index].length; j++) {
            char label = (char) ('A' + j);                     // int -> char casting
            list.add(new String[]{String.valueOf(label), OPTIONS[index][j]});
        }
        return list;
    }

    /**
     * Handles one key from the player. Returns a short message.
     * Like the console version: S skips (continue), Q quits (break), A-D answers.
     */
    public String answer(char choice) {
        if (finished || answeredCurrent) return "Press Next first.";

        // relational + logical operators: is it a valid key?
        boolean valid = (choice >= 'A' && choice <= 'D') || choice == 'S' || choice == 'Q';
        if (!valid) return "Invalid key '" + choice + "'. Use A-D, S or Q.";

        String message;
        switch (choice) {                                      // traditional switch
            case 'Q':
                finished = true;                               // like break out of the loop
                message = "Quit early.";
                break;
            case 'S':
                skipped++;                                     // increment a byte
                given[index] = 'S';
                message = "Skipped.";
                moveToNext();                                  // like continue
                break;
            default:
                given[index] = choice;
                if (choice == ANSWERS[index]) {                // relational ==
                    score += MARKS_PER_Q;                      // compound assignment
                    correct[index] = true;
                    message = "Correct! +" + MARKS_PER_Q + " marks.";
                } else {
                    message = "Wrong. The answer is " + ANSWERS[index] + ".";
                }
                answeredCurrent = true;
        }
        return message;
    }

    /** Goes to the next question (one more pass of the quiz loop). */
    public void moveToNext() {
        answeredCurrent = false;
        index++;
        if (index >= QUESTIONS.length) finished = true;
    }

    // ---- Method that returns a value: if / else-if ladder ----
    static char grade(double percent) {
        if (percent >= 90) return 'A';
        else if (percent >= 75) return 'B';
        else if (percent >= 50) return 'C';
        return 'F';
    }

    /** Final result: uses for-each, casting, while and the ternary operator. */
    public String[][] result() {
        int right = 0;
        for (var ok : correct) {                               // for-each + var
            if (ok) right++;
        }
        int total = QUESTIONS.length * MARKS_PER_Q;
        double percent = (double) score / total * 100;         // cast avoids int division
        int rounded = (int) (percent + 0.5);                   // double -> int (narrowing)

        StringBuilder bar = new StringBuilder();
        int k = 0;
        while (k < 10) {                                       // while loop draws the bar
            bar.append(k < rounded / 10 ? '#' : '-');
            k++;
        }
        long seconds = (System.currentTimeMillis() - startTime) / 1000;
        boolean passed = percent >= 50;

        return new String[][]{
            {"Correct", right + " / " + QUESTIONS.length},
            {"Skipped", String.valueOf(skipped)},
            {"Score", score + " / " + total},
            {"Percent", rounded + "%  [" + bar + "]"},
            {"Grade", String.valueOf(grade(percent))},
            {"Status", passed ? "PASS" : "FAIL"},                // ternary operator
            {"Time", seconds + " s"}
        };
    }

    // ---- Getters for the web page ----
    public int index() { return index; }
    public int score() { return score; }
    public byte skipped() { return skipped; }
    public boolean finished() { return finished; }
    public boolean answeredCurrent() { return answeredCurrent; }
    public String questionText() { return QUESTIONS[index]; }
    public char correctAnswer() { return ANSWERS[index]; }
    public int total() { return QUESTIONS.length; }
    public long elapsedSeconds() { return (System.currentTimeMillis() - startTime) / 1000; }

    /** Status of each question for the lamps: "ok", "bad", "skip" or "". */
    public List<String> lamps() {
        List<String> list = new ArrayList<>();
        for (int i = 0; i < given.length; i++) {
            if (given[i] == 'S') list.add("skip");
            else if (given[i] == 0) list.add(i == index && !finished ? "now" : "");
            else list.add(correct[i] ? "ok" : "bad");
        }
        return list;
    }

    public int rightCount() {
        int right = 0;
        for (boolean ok : correct) if (ok) right++;
        return right;
    }
}
