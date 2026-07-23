import java.util.List;

public class ReportGenerator {

    public static String generateSummaryReport(Student student, GradeManager gradeManager) {
        String studentId = student.getStudentId();
        List<Grade> grades = gradeManager.getGradesForStudent(studentId);
        double overall = gradeManager.calculateOverallAverage(studentId);

        StringBuilder sb = new StringBuilder();
        sb.append("STUDENT GRADE REPORT - SUMMARY\n");
        sb.append("=".repeat(50)).append("\n\n");
        sb.append("Student: ").append(studentId).append(" - ").append(student.getName()).append("\n");
        sb.append("Type: ").append(student.getStudentType()).append(" Student\n");
        sb.append("Passing Grade: ").append((int) student.getPassingGrade()).append("%\n");
        sb.append("Total Grades: ").append(grades.size()).append("\n\n");

        if (grades.isEmpty()) {
            sb.append("No grades recorded for this student.\n");
            return sb.toString();
        }

        sb.append(String.format("Overall Average: %.1f%%%n", overall));
        sb.append("Status: ").append(student.isPassing(overall) ? "PASSING" : "FAILING").append("\n");
        return sb.toString();
    }

    public static String generateDetailedReport(Student student, GradeManager gradeManager) {
        String studentId = student.getStudentId();
        List<Grade> grades = gradeManager.getGradesForStudent(studentId);

        StringBuilder sb = new StringBuilder(generateSummaryReport(student, gradeManager));
        if (grades.isEmpty()) {
            return sb.toString();
        }

        sb.append("\nGRADE HISTORY\n");
        sb.append("-".repeat(65)).append("\n");
        sb.append("GRD ID  | DATE       | SUBJECT          | TYPE      | GRADE\n");
        sb.append("-".repeat(65)).append("\n");
        for (int i = grades.size() - 1; i >= 0; i--) {
            Grade g = grades.get(i);
            sb.append(String.format("%-8s| %-11s| %-17s| %-10s| %.1f%%%n",
                    g.getGradeId(), g.getDate(), g.getSubject().getSubjectName(),
                    g.getSubject().getSubjectType(), g.getGrade()));
        }
        sb.append("-".repeat(65)).append("\n\n");

        double coreAvg = gradeManager.calculateCoreAverage(studentId);
        double electiveAvg = gradeManager.calculateElectiveAverage(studentId);
        sb.append(String.format("Core Subjects Average: %.1f%%%n", coreAvg));
        sb.append(String.format("Elective Subjects Average: %.1f%%%n", electiveAvg));
        return sb.toString();
    }
}