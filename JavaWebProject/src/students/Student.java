package students;

import java.util.List;

/**
 * Module 2: one Student object = one ID card on the web page.
 * Shows: class, constructors (overloaded), this, static, final, access control,
 * method overloading, recursion, objects as parameters, returning objects,
 * an inner class and a static nested class.
 */
public class Student {
    // ---- Access control: private fields, hidden from other classes ----
    private final String usn;            // final: set once in the constructor
    private String name;
    private String branch;
    private String phone;
    private int[] marks = new int[0];
    private final int number;            // which object this is: #1, #2 ...

    // ---- static: one shared copy for the whole class ----
    private static int count = 0;
    public static final int MAX_MARKS = 100;

    // ---- Constructor overloading + this ----
    public Student(String usn, String name, String branch, String phone) {
        this.usn = usn;                  // this.usn = field, usn = parameter
        this.name = name;
        this.branch = branch;
        this.phone = phone;
        count++;
        this.number = count;
    }

    public Student(String usn, String name) {
        this(usn, name, "CSE", "N/A");   // calls the 4-argument constructor
    }

    // ---- Getters and setters ----
    public String getUsn()    { return usn; }
    public String getName()   { return name; }
    public String getBranch() { return branch; }
    public String getPhone()  { return phone; }
    public int getNumber()    { return number; }
    public int[] getMarks()   { return marks.clone(); }
    public void setPhone(String phone) { this.phone = phone; }
    public static int getCount() { return count; }

    // ---- Method overloading ----
    public void setMarks(int a, int b, int c) { marks = new int[]{a, b, c}; }
    public void setMarks(int[] all)           { marks = all.clone(); }

    // ---- Recursion: total of marks[i..end] ----
    public int total(int i) {
        if (i == marks.length) return 0;            // base case
        return marks[i] + total(i + 1);             // recursive case
    }

    /** Same recursion, but it also writes down every call so the page can show it. */
    public int totalTraced(int i, List<String> steps) {
        if (i == marks.length) {
            steps.add("total(" + i + ") = 0   <- base case, recursion stops");
            return 0;
        }
        steps.add("total(" + i + ") = " + marks[i] + " + total(" + (i + 1) + ")");
        return marks[i] + totalTraced(i + 1, steps);
    }

    public double average() {
        return marks.length == 0 ? 0 : (double) total(0) / marks.length;
    }

    // ---- Object as a parameter ----
    public boolean sameBranch(Student other) {
        return this.branch.equals(other.branch);
    }

    // ---- Returning an object ----
    public Student topper(Student other) {
        return this.average() >= other.average() ? this : other;
    }

    // ---- Inner class: needs a Student object, can read its private fields ----
    public class ReportCard {
        public String line() {
            return String.format("%-10s %-10s %-5s %-12s %6.1f", usn, name, branch, phone, average());
        }
    }

    // ---- Static nested class: used as Student.Validator, no object needed ----
    public static class Validator {
        public static boolean validUsn(String u) {
            return u != null && u.length() == 10;
        }
    }
}
