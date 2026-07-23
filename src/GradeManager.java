import java.util.ArrayList;
import java.util.List;


public class GradeManager {

    private Grade[] grades;
    private int gradeCount;

    public GradeManager() {
        grades = new Grade[200];
        gradeCount = 0;
    }

    public boolean addGrade(Grade grade) {
        if (gradeCount >= grades.length) {
            return false;
        }
        grades[gradeCount++] = grade;
        return true;
    }

    public List<Grade> getGradesForStudent(String studentId) {
        List<Grade> result = new ArrayList<>();
        for (int i = 0; i < gradeCount; i++) {
            if (grades[i].getStudentId().equalsIgnoreCase(studentId)) {
                result.add(grades[i]);
            }
        }
        return result;
    }

    public void viewGradesByStudent(String studentId) {
        List<Grade> studentGrades = getGradesForStudent(studentId);
        if (studentGrades.isEmpty()) {
            System.out.println("-".repeat(45));
            System.out.println("No grades recorded for this student.");
            System.out.println("-".repeat(45));
            return;
        }
        System.out.println("GRD ID  | DATE       | SUBJECT          | TYPE      | GRADE");
        System.out.println("-".repeat(73));
        // newest first
        for (int i = studentGrades.size() - 1; i >= 0; i--) {
            studentGrades.get(i).displayGradeDetails();
        }
        System.out.println("-".repeat(73));
    }

    public double calculateCoreAverage(String studentId) {
        return calculateAverageByType(studentId, "Core");
    }

    public double calculateElectiveAverage(String studentId) {
        return calculateAverageByType(studentId, "Elective");
    }

    public double calculateOverallAverage(String studentId) {
        List<Grade> studentGrades = getGradesForStudent(studentId);
        if (studentGrades.isEmpty()) return 0.0;
        double sum = 0;
        for (Grade g : studentGrades) {
            sum += g.getGrade();
        }
        return sum / studentGrades.size();
    }


    public List<Grade> getAllGrades() {
        List<Grade> all = new ArrayList<>();
        for (int i = 0; i < gradeCount; i++) {
            all.add(grades[i]);
        }
        return all;
    }

    public int getGradeCount() {
        return gradeCount;
    }

    private double calculateAverageByType(String studentId, String type) {
        List<Grade> studentGrades = getGradesForStudent(studentId);
        double sum = 0;
        int count = 0;
        for (Grade g : studentGrades) {
            if (g.getSubject().getSubjectType().equals(type)) {
                sum += g.getGrade();
                count++;
            }
        }
        return count == 0 ? 0.0 : sum / count;
    }
}