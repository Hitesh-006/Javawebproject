package students;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import web.Http;
import web.Json;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Receives the requests from students.html and answers them using Student objects.
 *
 *   GET  /api/students              all students
 *   POST /api/students/create       new Student(...)
 *   POST /api/students/phone        setPhone(...)
 *   GET  /api/students/recursion    total(0) step by step
 *   POST /api/students/ref          Student refN = sN;
 *   POST /api/students/delete       sN = null; System.gc();
 *   GET  /api/students/compare      sameBranch(), topper()
 *   GET  /api/students/report       inner class ReportCard
 */
public class StudentApi implements HttpHandler {

    private final List<Student> records = new ArrayList<>();
    // extra reference variables, e.g. "ref1" -> the same object as s1
    private final Map<String, Student> refs = new LinkedHashMap<>();
    private final Random random = new Random();
    private static final int MAX_RECORDS = 30;    // limit, so the live site cannot be filled up

    public StudentApi() {
        Student a = new Student("1AM24CS001", "Ananya", "CSE", "9876543210");
        a.setMarks(88, 92, 79);
        Student b = new Student("1AM24IS014", "Rahul", "ISE", "9123456780");
        b.setMarks(new int[]{75, 81, 90});           // the other overloaded setMarks
        Student c = new Student("1AM24CS027", "Kiran");   // 2-argument constructor
        c.setMarks(95, 67, 84);
        records.add(a);
        records.add(b);
        records.add(c);
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        Map<String, String> p = Http.params(ex);
        try {
            switch (Http.route(ex, "/api/students")) {
                case "/":          Http.json(ex, 200, list()); break;
                case "/create":    create(ex, p); break;
                case "/phone":     phone(ex, find(p.get("no"))); break;
                case "/recursion": recursion(ex, find(p.get("no"))); break;
                case "/ref":       ref(ex, find(p.get("no"))); break;
                case "/delete":    delete(ex, find(p.get("no"))); break;
                case "/compare":   compare(ex, find(p.get("a")), find(p.get("b"))); break;
                case "/report":    report(ex); break;
                default:           Http.error(ex, 404, "Unknown action");
            }
        } catch (IllegalArgumentException e) {
            Http.error(ex, 400, e.getMessage());
        }
    }

    private Student find(String no) {
        for (Student s : records) {
            if (String.valueOf(s.getNumber()).equals(no)) return s;
        }
        throw new IllegalArgumentException("No student object #" + no);
    }

    private Json.Raw list() {
        List<Object> cards = new ArrayList<>();
        for (Student s : records) {
            List<String> names = new ArrayList<>();
            names.add("s" + s.getNumber());
            for (Map.Entry<String, Student> e : refs.entrySet()) {
                if (e.getValue() == s) names.add(e.getKey());   // == compares references
            }
            cards.add(Json.obj("no", s.getNumber(), "usn", s.getUsn(), "name", s.getName(),
                    "branch", s.getBranch(), "phone", s.getPhone(), "marks", s.getMarks(),
                    "avg", Math.round(s.average() * 10) / 10.0, "refs", names));
        }
        return Json.obj("count", Student.getCount(), "maxMarks", Student.MAX_MARKS, "students", cards);
    }

    private void create(HttpExchange ex, Map<String, String> p) throws IOException {
        String usn = p.getOrDefault("usn", "").trim().toUpperCase();
        String name = p.getOrDefault("name", "").trim();
        if (!Student.Validator.validUsn(usn)) {
            Http.error(ex, 400, "Student.Validator.validUsn(\"" + usn + "\") returned false: USN must be exactly 10 characters.");
            return;
        }
        for (Student s : records) {
            if (s.getUsn().equals(usn)) { Http.error(ex, 400, "A student with USN " + usn + " already exists."); return; }
        }
        if (name.isEmpty()) { Http.error(ex, 400, "Enter a name."); return; }
        if (name.length() > 30) { Http.error(ex, 400, "Name must be 30 characters or fewer."); return; }
        if (records.size() >= MAX_RECORDS) {
            Http.error(ex, 400, "The register is full (" + MAX_RECORDS + " students). Delete one first.");
            return;
        }

        int[] marks = new int[3];
        for (int i = 0; i < 3; i++) {
            try {
                marks[i] = Integer.parseInt(p.getOrDefault("m" + (i + 1), "").trim());
            } catch (NumberFormatException e) {
                Http.error(ex, 400, "Mark " + (i + 1) + " is not a whole number.");
                return;
            }
            if (marks[i] < 0 || marks[i] > Student.MAX_MARKS) {
                Http.error(ex, 400, "Marks must be from 0 to " + Student.MAX_MARKS + " (Student.MAX_MARKS).");
                return;
            }
        }

        Student s;
        if ("2".equals(p.get("mode"))) {
            s = new Student(usn, name);                          // overloaded constructor
        } else {
            String phone = p.getOrDefault("phone", "").trim();
            String branch = p.getOrDefault("branch", "CSE").trim();
            if (phone.length() > 15 || branch.isEmpty() || branch.length() > 10) {
                Http.error(ex, 400, "Phone must be at most 15 characters and branch at most 10.");
                return;
            }
            s = new Student(usn, name, branch, phone.isEmpty() ? "N/A" : phone);
        }
        s.setMarks(marks[0], marks[1], marks[2]);
        records.add(s);
        Http.json(ex, 200, Json.obj("message", "new Student(...) created object #" + s.getNumber()
                + ". Static count is now " + Student.getCount() + ".", "data", list()));
    }

    private void phone(HttpExchange ex, Student s) throws IOException {
        String old = s.getPhone();
        String fresh = "9" + String.format("%09d", random.nextInt(1_000_000_000));
        s.setPhone(fresh);                                       // setter changes a private field
        Http.json(ex, 200, Json.obj("message", "s" + s.getNumber() + ".setPhone(\"" + fresh + "\")  (was " + old
                + "). The USN cannot change: it is final.", "data", list()));
    }

    private void recursion(HttpExchange ex, Student s) throws IOException {
        List<String> steps = new ArrayList<>();
        int total = s.totalTraced(0, steps);
        Http.json(ex, 200, Json.obj("name", s.getName(), "steps", steps, "total", total));
    }

    private void ref(HttpExchange ex, Student s) throws IOException {
        String refName = "ref" + s.getNumber();
        Student ref = s;                       // copies the REFERENCE, not the object
        refs.put(refName, ref);
        if (ref.getPhone().equals("N/A")) ref.setPhone("9988776655");   // change through ref ...
        Http.json(ex, 200, Json.obj("message", "Student " + refName + " = s" + s.getNumber()
                + ";  Both names point to ONE object, so a change through " + refName
                + " is seen through s" + s.getNumber() + " too. Same object? " + (ref == s), "data", list()));
    }

    private void delete(HttpExchange ex, Student s) throws IOException {
        int no = s.getNumber();
        records.remove(s);
        refs.values().remove(s);                   // drop the extra reference too
        s = null;                                  // no references left to the object
        System.gc();                               // only a REQUEST: the JVM decides when
        Http.json(ex, 200, Json.obj("message", "s" + no + " = null;  Object #" + no
                + " has no references now, so the garbage collector can free it. Student.count stays "
                + Student.getCount() + ".", "data", list()));
    }

    private void compare(HttpExchange ex, Student a, Student b) throws IOException {
        Student best = a.topper(b);                // returns an object
        Http.json(ex, 200, Json.obj(
                "text", a.getName() + ".sameBranch(" + b.getName() + ") -> " + a.sameBranch(b) + "\n"
                      + a.getName() + ".topper(" + b.getName() + ")     -> " + best.getName()
                      + " (avg " + String.format("%.1f", best.average()) + ")"));
    }

    private void report(HttpExchange ex) throws IOException {
        StringBuilder sb = new StringBuilder(String.format("%-10s %-10s %-5s %-12s %6s%n", "USN", "NAME", "BR", "PHONE", "AVG"));
        sb.append("-".repeat(48));
        for (Student s : records) {
            Student.ReportCard rc = s.new ReportCard();   // creating an inner-class object
            sb.append('\n').append(rc.line());
        }
        Http.json(ex, 200, Json.obj("text", sb.toString()));
    }
}
