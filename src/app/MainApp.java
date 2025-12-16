package app;

import java.util.*;
import model.*;
import util.*;
import analyzer.*;
import report.*;
import exception.*;

public class MainApp {

    static Map<Student, Metrics> data = new HashMap<>();
    static Map<String, String> studentCreds = new HashMap<>();
    static boolean isLoaded = false;
    static double correlation = 0;

    static final String TEACHER_USER = "teacher";
    static final String TEACHER_PASS = "teach123";

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            printMenu();
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {

                case 1:
                case 2:
                case 3:
                case 4:
                    if (authenticateTeacher(sc)) {
                        teacherMenu(choice);
                    } else {
                        System.out.println("❌ Invalid Teacher Credentials");
                    }
                    break;

                case 5:
                    studentResult(sc);
                    break;

                case 6:
                    System.out.println("👋 Exiting Dashboard...");
                    break;

                default:
                    System.out.println("⚠️ Invalid choice!");
            }

        } while (choice != 6);

        sc.close();
    }

    // ================= MENU =================

    static void printMenu() {
        System.out.println("\n=========================================");
        System.out.println(" Digital Attendance & Performance Dashboard");
        System.out.println("=========================================");
        System.out.println("1. Load Attendance & Marks Files (Teacher)");
        System.out.println("2. View Correlation (Teacher)");
        System.out.println("3. Generate Correlation Report (Teacher)");
        System.out.println("4. View Defaulters List (Teacher)");
        System.out.println("5. View My Result (Student)");
        System.out.println("6. Exit");
    }

    // ================= TEACHER AUTH =================

    static boolean authenticateTeacher(Scanner sc) {
        System.out.print("Enter teacher username: ");
        String user = sc.next();
        System.out.print("Enter teacher password: ");
        String pass = sc.next();
        return user.equals(TEACHER_USER) && pass.equals(TEACHER_PASS);
    }

    // ================= TEACHER MENU =================

    static void teacherMenu(int choice) {
        try {
            switch (choice) {

                case 1:
                    loadFiles();
                    break;

                case 2:
                    requireLoad();
                    Analyzer analyzer = new CorrelationAnalyzer();
                    correlation = analyzer.analyze(data);
                    System.out.println("📊 Correlation Coefficient: " + correlation);
                    break;

                case 3:
                    requireLoad();
                    generateCorrelationReport();
                    break;

                case 4:
                    requireLoad();
                    viewDefaulters();
                    break;
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    static void requireLoad() {
        if (!isLoaded) {
            throw new RuntimeException("Load files first.");
        }
    }

    // ================= STUDENT RESULT =================

    static void studentResult(Scanner sc) {

        if (!isLoaded) {
            System.out.println("❌ Data not loaded yet. Ask teacher to load files.");
            return;
        }

        System.out.print("Enter Student ID: ");
        String id = sc.next().trim();

        System.out.print("Enter Password: ");
        String pass = sc.next().trim();

        if (!studentCreds.containsKey(id) ||
            !studentCreds.get(id).equals(pass)) {
            System.out.println("❌ Invalid Student Credentials");
            return;
        }

        for (Map.Entry<Student, Metrics> e : data.entrySet()) {
            if (e.getKey().id.equals(id)) {

                Metrics m = e.getValue();

                System.out.println("\n🎓 Student Result");
                System.out.println("--------------------");
                System.out.println("ID         : " + id);
                System.out.println("Name       : " + e.getKey().name);
                System.out.println("Attendance : " + m.attendancePercent + "%");
                System.out.println("Marks      : " + m.marks);
                System.out.println("Status     : " +
                        ((m.attendancePercent >= 75 && m.marks >= 40)
                                ? "PASS" : "AT RISK"));
                return;
            }
        }

        System.out.println("❌ Student record not found.");
    }

    // ================= FILE LOADING =================

    static void loadFiles() throws Exception {

        Map<String, String[]> attendance = CSVReader.read("attendance.csv");
        Map<String, String[]> marks = CSVReader.read("marks.csv");
        Map<String, String[]> students = CSVReader.read("student_credentials.csv");

        data.clear();
        studentCreds.clear();

        // Load student credentials
        for (String id : students.keySet()) {
            if (id != null && !id.trim().isEmpty()) {
                studentCreds.put(id.trim(), students.get(id)[1].trim());
            }
        }

        for (String id : attendance.keySet()) {

            if (id == null || id.trim().isEmpty()) continue;
            id = id.trim();

            if (!marks.containsKey(id))
                throw new DataMismatchException("Missing marks for ID: " + id);

            String name = attendance.get(id)[1];
            double present = Double.parseDouble(attendance.get(id)[2]);
            double total = Double.parseDouble(attendance.get(id)[3]);
            double attendancePercent = (present / total) * 100;

            double score = Double.parseDouble(marks.get(id)[2]);

            Student s = new Student(id, name);
            data.put(s, new Metrics(attendancePercent, score));
        }

        isLoaded = true;
        System.out.println("✅ Files loaded successfully.");
    }

    // ================= REPORT =================

    static void generateCorrelationReport() {

        Analyzer analyzer = new CorrelationAnalyzer();
        correlation = analyzer.analyze(data);

        ReportBuilder builder = new ReportBuilder();
        builder.addLine("Attendance vs Marks Correlation Report")
               .addLine("-----------------------------------")
               .addLine("Correlation Coefficient: " + correlation);

        AbstractReport report =
                new TextReport(builder.build(), "reports/correlation.txt");
        report.generate();

        System.out.println("📄 correlation.txt generated.");
    }

    // ================= DEFAULTERS =================

    static void viewDefaulters() {

        System.out.println("\n📋 Defaulters List");
        System.out.println("----------------------");

        data.entrySet().stream()
            .filter(e -> e.getValue().attendancePercent < 75 ||
                         e.getValue().marks < 40)
            .forEach(e -> System.out.println(
                    e.getKey().id + " | " +
                    e.getKey().name + " | " +
                    e.getValue().attendancePercent + "% | " +
                    e.getValue().marks));
    }
}
