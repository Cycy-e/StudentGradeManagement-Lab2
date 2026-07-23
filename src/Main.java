import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import Exceptions.InvalidGradeException;
import Exceptions.ReportExportException;
import Exceptions.StudentNotFoundException;

public class Main {

    private static final String[] CORE_NAMES = {"Mathematics", "English", "Science"};
    private static final String[] CORE_CODES = {"MATH101", "ENG101", "SCI101"};
    private static final String[] ELECTIVE_NAMES = {"Music", "Art", "Physical Education"};
    private static final String[] ELECTIVE_CODES = {"MUS101", "ART101", "PE101"};

    private static final StudentManager studentManager = new StudentManager();
    private static final GradeManager gradeManager = new GradeManager();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        seedData();

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> addStudent();
                case 2 -> viewStudents();
                case 3 -> recordGrade();
                case 4 -> viewGradeReport();
                case 5 -> exportGradeReport();
                case 6 -> calculateGpa();
                case 7 -> bulkImportGrades();
                case 8 -> viewClassStatistics();
                case 9 -> searchStudents();
                case 10 -> running = false;
                default -> System.out.println("Invalid choice. Please select 1-10.");
            }
        }
        System.out.println("\nThank you for using Student Grade Management System!");
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║   STUDENT GRADE MANAGEMENT - MAIN MENU      ║");
        System.out.println("╚════════════════════════════════════════════╝\n");
        System.out.println("1. Add Student");
        System.out.println("2. View Students");
        System.out.println("3. Record Grade");
        System.out.println("4. View Grade Report");
        System.out.println("5. Export Grade Report");
        System.out.println("6. Calculate Student GPA");
        System.out.println("7. Bulk Import Grades");
        System.out.println("8. View Class Statistics");
        System.out.println("9. Search Students");
        System.out.println("10. Exit\n");
    }


    private static void addStudent() {
        System.out.println("\nADD STUDENT");
        System.out.println("-".repeat(45));

        System.out.print("Enter student name: ");
        String name = scanner.nextLine();
        int age = readInt("Enter student age: ");
        System.out.print("Enter student email: ");
        String email = scanner.nextLine();
        System.out.print("Enter student phone: ");
        String phone = scanner.nextLine();

        System.out.println("\nStudent type:");
        System.out.println("1. Regular Student (Passing grade: 50%)");
        System.out.println("2. Honors Student (Passing grade: 60%, honors recognition)");
        int type = readInt("Select type (1-2): ");

        Student student = (type == 2)
                ? new HonorsStudent(name, age, email, phone)
                : new RegularStudent(name, age, email, phone);

        studentManager.addStudent(student);

        System.out.println("\n✓ Student added successfully!");
        System.out.println("  Student ID: " + student.getStudentId());
        System.out.println("  Name: " + student.getName());
        System.out.println("  Type: " + student.getStudentType());
        System.out.println("  Passing Grade: " + (int) student.getPassingGrade() + "%");
        System.out.println("  Status: " + student.getStatus());
    }


    private static void viewStudents() {
        System.out.println();
        studentManager.viewAllStudents(gradeManager);
    }


    private static Student findStudentOrRetry() {
        while (true) {
            System.out.print("Enter Student ID: ");
            String studentId = scanner.nextLine();
            try {
                return studentManager.findStudent(studentId);
            } catch (StudentNotFoundException e) {
                System.out.println("\n✗ ERROR: StudentNotFoundException");
                System.out.println("  " + e.getMessage());
                System.out.println("\n  Available student IDs: " + studentManager.listStudentIds());

                System.out.print("\n  Try again? (Y/N): ");
                if (!scanner.nextLine().equalsIgnoreCase("Y")) {
                    return null;
                }
                System.out.println();
            }
        }
    }


    private static void recordGrade() {
        System.out.println("\nRECORD GRADE");
        System.out.println("-".repeat(45));

        Student student = findStudentOrRetry();
        if (student == null) {
            return;
        }
        String studentId = student.getStudentId();

        double currentAvg = student.calculateAverageGrade(gradeManager.getGradesForStudent(studentId));
        System.out.println("\nStudent Details:");
        System.out.println("Name: " + student.getName());
        System.out.println("Type: " + student.getStudentType() + " Student");
        System.out.printf("Current Average: %.1f%%%n", currentAvg);

        System.out.println("\nSubject type:");
        System.out.println("1. Core Subject (Mathematics, English, Science)");
        System.out.println("2. Elective Subject (Music, Art, Physical Education)");
        int subjectTypeChoice = readInt("Select type (1-2): ");

        String[] names = (subjectTypeChoice == 2) ? ELECTIVE_NAMES : CORE_NAMES;
        String[] codes = (subjectTypeChoice == 2) ? ELECTIVE_CODES : CORE_CODES;
        String label = (subjectTypeChoice == 2) ? "Elective" : "Core";

        System.out.println("\nAvailable " + label + " Subjects:");
        for (int i = 0; i < names.length; i++) {
            System.out.println((i + 1) + ". " + names[i]);
        }
        int subjectChoice = readInt("Select subject (1-" + names.length + "): ");
        if (subjectChoice < 1 || subjectChoice > names.length) {
            System.out.println("✗ Invalid subject selection.");
            return;
        }

        Subject subject = (subjectTypeChoice == 2)
                ? new ElectiveSubject(names[subjectChoice - 1], codes[subjectChoice - 1])
                : new CoreSubject(names[subjectChoice - 1], codes[subjectChoice - 1]);

        Grade grade = createGradeOrRetry(studentId, subject);
        if (grade == null) {
            System.out.println("Grade entry cancelled.");
            return;
        }

        System.out.println("\nGRADE CONFIRMATION");
        System.out.println("-".repeat(45));
        System.out.println("Grade ID: " + grade.getGradeId());
        System.out.println("Student: " + studentId + " - " + student.getName());
        System.out.println("Subject: " + subject.getSubjectName() + " (" + subject.getSubjectType() + ")");
        System.out.printf("Grade: %.1f%%%n", grade.getGrade());
        System.out.println("Date: " + grade.getDate());
        System.out.println("-".repeat(45));

        System.out.print("Confirm grade? (Y/N): ");
        String confirm = scanner.nextLine();
        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Grade discarded.");
            return;
        }

        gradeManager.addGrade(grade);

        if (student instanceof HonorsStudent honorsStudent) {
            double newAvg = student.calculateAverageGrade(gradeManager.getGradesForStudent(studentId));
            honorsStudent.checkHonorsEligibility(newAvg);
        }

        System.out.println("\n✓ Grade recorded successfully!");
    }


    private static Grade createGradeOrRetry(String studentId, Subject subject) {
        while (true) {
            double value = readDouble("Enter grade (0-100): ");
            try {
                return new Grade(studentId, subject, value);
            } catch (InvalidGradeException e) {
                System.out.println("\n✗ ERROR: InvalidGradeException");
                System.out.println("  " + e.getMessage());

                System.out.print("\n  Try again? (Y/N): ");
                if (!scanner.nextLine().equalsIgnoreCase("Y")) {
                    return null;
                }
            }
        }
    }


    private static void viewGradeReport() {
        System.out.println("\nVIEW GRADE REPORT");
        System.out.println("-".repeat(45));

        Student student = findStudentOrRetry();
        if (student == null) {
            return;
        }
        String studentId = student.getStudentId();

        double overall = gradeManager.calculateOverallAverage(studentId);

        System.out.println("\nStudent: " + studentId + " - " + student.getName());
        System.out.println("Type: " + student.getStudentType() + " Student");

        if (gradeManager.getGradesForStudent(studentId).isEmpty()) {
            System.out.println("Passing Grade: " + (int) student.getPassingGrade() + "%");
            System.out.println("-".repeat(45));
            System.out.println("No grades recorded for this student.");
            System.out.println("-".repeat(45));
            return;
        }

        System.out.printf("Current Average: %.1f%%%n", overall);
        System.out.println("Status: " + (student.isPassing(overall) ? "PASSING ✓" : "FAILING ✗"));

        System.out.println("\nGRADE HISTORY");
        gradeManager.viewGradesByStudent(studentId);

        double coreAvg = gradeManager.calculateCoreAverage(studentId);
        double electiveAvg = gradeManager.calculateElectiveAverage(studentId);

        System.out.println("\nTotal Grades: " + gradeManager.getGradesForStudent(studentId).size());
        System.out.printf("Core Subjects Average: %.1f%%%n", coreAvg);
        System.out.printf("Elective Subjects Average: %.1f%%%n", electiveAvg);
        System.out.printf("Overall Average: %.1f%%%n", overall);

        System.out.println("\nPerformance Summary:");
        System.out.println(student.isPassing(overall)
                ? "✓ Meeting passing grade requirement (" + (int) student.getPassingGrade() + "%)"
                : "✗ Below passing grade requirement (" + (int) student.getPassingGrade() + "%)");
    }


    private static void searchStudents() {
        System.out.println("\nSEARCH STUDENTS");
        System.out.println("-".repeat(45));
        System.out.println("Search options:");
        System.out.println("1. By Student ID");
        System.out.println("2. By Name (partial match)");
        System.out.println("3. By Grade Range");
        System.out.println("4. By Student Type");
        int option = readInt("Select option (1-4): ");

        List<Student> results = new ArrayList<>();

        switch (option) {
            case 1 -> {
                System.out.print("\nEnter Student ID: ");
                String id = scanner.nextLine();
                try {
                    results.add(studentManager.findStudent(id));
                } catch (StudentNotFoundException e) {
                    System.out.println("\n✗ ERROR: StudentNotFoundException");
                    System.out.println("  " + e.getMessage());
                    return;
                }
            }
            case 2 -> {
                System.out.print("\nEnter name (partial or full): ");
                String name = scanner.nextLine();
                results = studentManager.search(name);
            }
            case 3 -> {
                double min = readDouble("\nEnter minimum grade: ");
                double max = readDouble("Enter maximum grade: ");
                results = studentManager.searchByGradeRange(min, max, gradeManager);
            }
            case 4 -> {
                System.out.print("\nEnter student type (Regular/Honors): ");
                String type = scanner.nextLine();
                results = studentManager.searchByType(type);
            }
            default -> {
                System.out.println("✗ Invalid option.");
                return;
            }
        }

        displaySearchResults(results);
    }

    private static void displaySearchResults(List<Student> results) {
        System.out.println("\nSEARCH RESULTS (" + results.size() + " found)");
        System.out.println("-".repeat(47));
        System.out.println("STU ID  | NAME             | TYPE    | AVG");
        System.out.println("-".repeat(47));
        for (Student s : results) {
            double avg = s.calculateAverageGrade(gradeManager.getGradesForStudent(s.getStudentId()));
            System.out.printf("%-8s| %-17s| %-8s| %.1f%%%n",
                    s.getStudentId(), s.getName(), s.getStudentType(), avg);
        }
        System.out.println("-".repeat(47));
    }


    private static void calculateGpa() {
        System.out.println("\nCALCULATE STUDENT GPA");
        System.out.println("-".repeat(45));

        Student student = findStudentOrRetry();
        if (student == null) {
            return;
        }
        String studentId = student.getStudentId();
        List<Grade> grades = gradeManager.getGradesForStudent(studentId);

        System.out.println("\nStudent: " + studentId + " - " + student.getName());
        System.out.println("Type: " + student.getStudentType() + " Student");
        System.out.printf("Overall Average: %.1f%%%n", gradeManager.calculateOverallAverage(studentId));

        if (grades.isEmpty()) {
            System.out.println("\nNo grades recorded for this student -- cannot calculate GPA.");
            return;
        }

        System.out.println("\nGPA CALCULATION (4.0 Scale)");
        System.out.println("-".repeat(51));
        System.out.println("Subject             | Grade  | GPA Points");
        System.out.println("-".repeat(51));
        for (Grade g : grades) {
            double points = GPACalculator.percentageToGpaPoints(g.getGrade());
            String letter = GPACalculator.percentageToLetterGrade(g.getGrade());
            System.out.printf("%-21s| %-7.0f| %.1f (%s)%n",
                    g.getSubject().getSubjectName(), g.getGrade(), points, letter);
        }
        System.out.println("-".repeat(51));

        GPACalculator calculator = new GPACalculator(studentId, gradeManager);
        double cumulativeGpa = calculator.calculate();
        double classAvgGpa = GPACalculator.calculateClassAverageGpa(studentManager, gradeManager);
        int rank = GPACalculator.calculateClassRank(studentId, studentManager, gradeManager);

        System.out.printf("%nCumulative GPA: %.2f / 4.0%n", cumulativeGpa);
        System.out.println("Letter Grade: " + GPACalculator.gpaToLetterGrade(cumulativeGpa));
        System.out.println("Class Rank: " + rank + " of " + studentManager.getStudentCount());

        System.out.println("\nPerformance Analysis:");
        System.out.println(cumulativeGpa >= 3.5
                ? "✓ Excellent performance (3.5+ GPA)"
                : "  Performance below the 3.5 excellence threshold");

        if (student instanceof HonorsStudent honorsStudent) {
            System.out.println(honorsStudent.isHonorsEligible()
                    ? "✓ Honors eligibility maintained"
                    : "✗ Honors eligibility not currently met");
        }

        System.out.println(cumulativeGpa >= classAvgGpa
                ? String.format("✓ Above class average (%.2f GPA)", classAvgGpa)
                : String.format("  Below class average (%.2f GPA)", classAvgGpa));
    }


    private static void viewClassStatistics() {
        System.out.println("\nCLASS STATISTICS");
        System.out.println("-".repeat(45));

        List<Grade> allGrades = gradeManager.getAllGrades();
        System.out.println("Total Students: " + studentManager.getStudentCount());
        System.out.println("Total Grades Recorded: " + allGrades.size());

        if (allGrades.isEmpty()) {
            System.out.println("\nNo grades recorded yet -- nothing to analyze.");
            return;
        }

        StatisticsCalculator stats = new StatisticsCalculator(studentManager, gradeManager);

        System.out.println("\nGRADE DISTRIBUTION");
        System.out.println("-".repeat(45));
        Map<String, Integer> distribution = stats.getGradeDistribution();
        String[] bands = {"A", "B", "C", "D", "F"};
        String[] rangeLabels = {"90-100%", "80-89% ", "70-79% ", "60-69% ", "0-59%  "};
        for (int i = 0; i < bands.length; i++) {
            int count = distribution.get(bands[i]);
            double pct = (double) count / allGrades.size() * 100;
            System.out.printf("%s (%s): %s %4.1f%% (%d grades)%n",
                    rangeLabels[i], bands[i], buildBar(pct), pct, count);
        }

        System.out.println("\nSTATISTICAL ANALYSIS");
        System.out.println("-".repeat(45));
        System.out.printf("Mean (Average):      %.1f%%%n", stats.calculateMean());
        System.out.printf("Median:              %.1f%%%n", stats.calculateMedian());
        System.out.printf("Mode:                %.1f%%%n", stats.calculateMode());
        System.out.printf("Standard Deviation:  %.1f%%%n", stats.calculateStandardDeviation());

        Grade highest = stats.getHighestGrade();
        Grade lowest = stats.getLowestGrade();
        System.out.printf("Range:               %.1f%% (%.0f%% - %.0f%%)%n",
                stats.getRange(), lowest.getGrade(), highest.getGrade());

        System.out.println();
        System.out.printf("Highest Grade:  %.0f%% (%s - %s)%n",
                highest.getGrade(), highest.getStudentId(), highest.getSubject().getSubjectName());
        System.out.printf("Lowest Grade:    %.0f%% (%s - %s)%n",
                lowest.getGrade(), lowest.getStudentId(), lowest.getSubject().getSubjectName());

        System.out.println("\nSUBJECT PERFORMANCE");
        System.out.println("-".repeat(45));
        System.out.printf("Core Subjects:     %.1f%% average%n", stats.getAverageByType("Core"));
        for (Map.Entry<String, Double> e : stats.getSubjectAveragesByType("Core").entrySet()) {
            System.out.printf("  %-16s %.1f%%%n", e.getKey() + ":", e.getValue());
        }
        System.out.printf("%nElective Subjects: %.1f%% average%n", stats.getAverageByType("Elective"));
        for (Map.Entry<String, Double> e : stats.getSubjectAveragesByType("Elective").entrySet()) {
            System.out.printf("  %-16s %.1f%%%n", e.getKey() + ":", e.getValue());
        }

        System.out.println("\nSTUDENT TYPE COMPARISON");
        System.out.println("-".repeat(45));
        System.out.printf("Regular Students:  %.1f%% average (%d students)%n",
                stats.getAverageByStudentType("Regular"), stats.countByStudentType("Regular"));
        System.out.printf("Honors Students:   %.1f%% average (%d students)%n",
                stats.getAverageByStudentType("Honors"), stats.countByStudentType("Honors"));
    }


    private static String buildBar(double percentage) {
        int totalBlocks = 20;
        int filled = (int) Math.round(percentage / 100.0 * totalBlocks);
        filled = Math.min(filled, totalBlocks);
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < totalBlocks; i++) {
            bar.append(i < filled ? '█' : '░');
        }
        return bar.toString();
    }


    private static void exportGradeReport() {
        System.out.println("\nEXPORT GRADE REPORT");
        System.out.println("-".repeat(45));

        Student student = findStudentOrRetry();
        if (student == null) {
            return;
        }
        String studentId = student.getStudentId();
        int gradeCount = gradeManager.getGradesForStudent(studentId).size();

        System.out.println("\nStudent: " + studentId + " - " + student.getName());
        System.out.println("Type: " + student.getStudentType() + " Student");
        System.out.println("Total Grades: " + gradeCount);

        System.out.println("\nExport options:");
        System.out.println("1. Summary Report (overview only)");
        System.out.println("2. Detailed Report (all grades)");
        System.out.println("3. Both");
        int option = readInt("Select option (1-3): ");
        if (option < 1 || option > 3) {
            System.out.println("✗ Invalid option.");
            return;
        }

        System.out.print("\nEnter filename (without extension): ");
        String filename = scanner.nextLine();

        try {
            if (option == 1) {
                exportOneReport(ReportGenerator.generateSummaryReport(student, gradeManager), filename + ".txt");
            } else if (option == 2) {
                exportOneReport(ReportGenerator.generateDetailedReport(student, gradeManager), filename + ".txt");
            } else {
                exportOneReport(ReportGenerator.generateSummaryReport(student, gradeManager), filename + "_summary.txt");
                exportOneReport(ReportGenerator.generateDetailedReport(student, gradeManager), filename + "_detailed.txt");
            }
        } catch (ReportExportException e) {
            System.out.println("\n✗ ERROR: ReportExportException");
            System.out.println("  " + e.getMessage());
        }
    }

    private static void exportOneReport(String content, String fileName) throws ReportExportException {
        FileExporter exporter = new FileExporter(content);
        String fullPath = exporter.exportTo(fileName);
        double sizeKb = content.getBytes(java.nio.charset.StandardCharsets.UTF_8).length / 1024.0;

        System.out.println("\n✓ Report exported successfully!");
        System.out.println("  File: " + fileName);
        System.out.println("  Location: " + fullPath);
        System.out.printf("  Size: %.1f KB%n", sizeKb);
    }


    private static void bulkImportGrades() {
        System.out.println("\nBULK IMPORT GRADES");
        System.out.println("-".repeat(45));
        System.out.println("\nPlace your CSV file in: ./imports/");
        System.out.println("\nCSV Format Required:");
        System.out.println("StudentID,SubjectName,SubjectType,Grade");
        System.out.println("Example: STU001,Mathematics,Core,85");

        System.out.print("\nEnter filename (without extension): ");
        String filename = scanner.nextLine();
        Path importPath = Paths.get("imports", filename + ".csv");

        List<String> lines;
        try {
            lines = Files.readAllLines(importPath);
        } catch (IOException e) {
            System.out.println("\n✗ ERROR: Could not read file '" + importPath + "'");
            System.out.println("  " + e.getMessage());
            return;
        }

        // Skip a header row if the file has one.
        if (!lines.isEmpty() && lines.get(0).trim().equalsIgnoreCase("StudentID,SubjectName,SubjectType,Grade")) {
            lines = lines.subList(1, lines.size());
        }

        System.out.println("\nValidating file... ✓");
        System.out.println("Processing grades...");

        BulkImportService service = new BulkImportService(new CsvParser(), studentManager, gradeManager);
        BulkImportService.ImportResult result = service.importFrom(lines);

        System.out.println("\nIMPORT SUMMARY");
        System.out.println("-".repeat(45));
        System.out.println("Total Rows: " + lines.size());
        System.out.println("Successfully Imported: " + result.successCount());
        System.out.println("Failed: " + result.failures().size());

        if (!result.failures().isEmpty()) {
            System.out.println("\nFailed Records:");
            for (String failure : result.failures()) {
                System.out.println("  " + failure);
            }
        }

        String logFileName = "import_log_" + new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".txt";
        try {
            FileExporter logExporter = new FileExporter(String.join("\n", result.logLines()));
            logExporter.exportTo(logFileName);
            System.out.println("\n✓ Import completed!");
            System.out.println("  " + result.successCount() + " grades added to system");
            System.out.println("  See " + logFileName + " for details");
        } catch (ReportExportException e) {
            System.out.println("\n⚠ Import completed, but the log file could not be written:");
            System.out.println("  " + e.getMessage());
        }
    }


    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("✗ Please enter a whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                return Double.parseDouble(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("✗ Please enter a number.");
            }
        }
    }


    private static void seedData() {
        try {
            seedDataUnchecked();
        } catch (InvalidGradeException e) {


            throw new IllegalStateException("Seed data contains an invalid grade", e);
        }
    }

    private static void seedDataUnchecked() throws InvalidGradeException {
        Student alice = new RegularStudent("Alice Johnson", 16, "alice.johnson@school.edu", "+1-555-1001");
        Student bob = new HonorsStudent("Bob Smith", 17, "bob.smith@school.edu", "+1-555-1002");
        Student carol = new RegularStudent("Carol Martinez", 16, "carol.martinez@school.edu", "+1-555-1003");
        Student david = new HonorsStudent("David Chen", 17, "david.chen@school.edu", "+1-555-1004");
        Student emma = new RegularStudent("Emma Wilson", 16, "emma.wilson@school.edu", "+1-555-1005");

        studentManager.addStudent(alice);
        studentManager.addStudent(bob);
        studentManager.addStudent(carol);
        studentManager.addStudent(david);
        studentManager.addStudent(emma);

        gradeManager.addGrade(new Grade(alice.getStudentId(), new CoreSubject("Mathematics", "MATH101"), 85));
        gradeManager.addGrade(new Grade(alice.getStudentId(), new CoreSubject("English", "ENG101"), 78));
        gradeManager.addGrade(new Grade(alice.getStudentId(), new CoreSubject("Science", "SCI101"), 92));
        gradeManager.addGrade(new Grade(alice.getStudentId(), new ElectiveSubject("Music", "MUS101"), 88));
        gradeManager.addGrade(new Grade(alice.getStudentId(), new ElectiveSubject("Art", "ART101"), 63));

        gradeManager.addGrade(new Grade(bob.getStudentId(), new CoreSubject("Mathematics", "MATH101"), 90));
        gradeManager.addGrade(new Grade(bob.getStudentId(), new CoreSubject("English", "ENG101"), 82));
        gradeManager.addGrade(new Grade(bob.getStudentId(), new CoreSubject("Science", "SCI101"), 88));
        gradeManager.addGrade(new Grade(bob.getStudentId(), new ElectiveSubject("Art", "ART101"), 92));
        gradeManager.addGrade(new Grade(bob.getStudentId(), new ElectiveSubject("Music", "MUS101"), 80));
        gradeManager.addGrade(new Grade(bob.getStudentId(), new ElectiveSubject("Physical Education", "PE101"), 79));

        gradeManager.addGrade(new Grade(carol.getStudentId(), new CoreSubject("Mathematics", "MATH101"), 45));
        gradeManager.addGrade(new Grade(carol.getStudentId(), new CoreSubject("English", "ENG101"), 48));
        gradeManager.addGrade(new Grade(carol.getStudentId(), new CoreSubject("Science", "SCI101"), 40));
        gradeManager.addGrade(new Grade(carol.getStudentId(), new ElectiveSubject("Music", "MUS101"), 47));

        gradeManager.addGrade(new Grade(david.getStudentId(), new CoreSubject("Mathematics", "MATH101"), 95));
        gradeManager.addGrade(new Grade(david.getStudentId(), new CoreSubject("English", "ENG101"), 91));
        gradeManager.addGrade(new Grade(david.getStudentId(), new CoreSubject("Science", "SCI101"), 93));
        gradeManager.addGrade(new Grade(david.getStudentId(), new ElectiveSubject("Art", "ART101"), 90));
        gradeManager.addGrade(new Grade(david.getStudentId(), new ElectiveSubject("Music", "MUS101"), 94));
        gradeManager.addGrade(new Grade(david.getStudentId(), new ElectiveSubject("Physical Education", "PE101"), 94));

        gradeManager.addGrade(new Grade(emma.getStudentId(), new CoreSubject("Mathematics", "MATH101"), 70));
        gradeManager.addGrade(new Grade(emma.getStudentId(), new CoreSubject("English", "ENG101"), 65));
        gradeManager.addGrade(new Grade(emma.getStudentId(), new ElectiveSubject("Music", "MUS101"), 68));
        gradeManager.addGrade(new Grade(emma.getStudentId(), new ElectiveSubject("Art", "ART101"), 66));
        gradeManager.addGrade(new Grade(emma.getStudentId(), new ElectiveSubject("Physical Education", "PE101"), 67));


        for (Student s : studentManager.getAllStudents()) {
            if (s instanceof HonorsStudent honorsStudent) {
                double avg = s.calculateAverageGrade(gradeManager.getGradesForStudent(s.getStudentId()));
                honorsStudent.checkHonorsEligibility(avg);
            }
        }
    }
}