import java.util.List;

import Interfaces.Calculable;


public class GPACalculator implements Calculable {

    private final String studentId;
    private final GradeManager gradeManager;

    public GPACalculator(String studentId, GradeManager gradeManager) {
        this.studentId = studentId;
        this.gradeManager = gradeManager;
    }


    @Override
    public double calculate() {
        List<Grade> grades = gradeManager.getGradesForStudent(studentId);
        if (grades.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (Grade g : grades) {
            sum += percentageToGpaPoints(g.getGrade());
        }
        return sum / grades.size();
    }

    @Override
    public String getCalculationType() {
        return "GPA";
    }


    public static double percentageToGpaPoints(double percentage) {
        if (percentage >= 93) return 4.0;
        if (percentage >= 90) return 3.7;
        if (percentage >= 87) return 3.3;
        if (percentage >= 83) return 3.0;
        if (percentage >= 80) return 2.7;
        if (percentage >= 77) return 2.3;
        if (percentage >= 73) return 2.0;
        if (percentage >= 70) return 1.7;
        if (percentage >= 67) return 1.3;
        if (percentage >= 60) return 1.0;
        return 0.0;
    }


    public static String percentageToLetterGrade(double percentage) {
        if (percentage >= 93) return "A";
        if (percentage >= 90) return "A-";
        if (percentage >= 87) return "B+";
        if (percentage >= 83) return "B";
        if (percentage >= 80) return "B-";
        if (percentage >= 77) return "C+";
        if (percentage >= 73) return "C";
        if (percentage >= 70) return "C-";
        if (percentage >= 67) return "D+";
        if (percentage >= 60) return "D";
        return "F";
    }


    public static String gpaToLetterGrade(double gpaPoints) {
        if (gpaPoints >= 4.0) return "A";
        if (gpaPoints >= 3.7) return "A-";
        if (gpaPoints >= 3.3) return "B+";
        if (gpaPoints >= 3.0) return "B";
        if (gpaPoints >= 2.7) return "B-";
        if (gpaPoints >= 2.3) return "C+";
        if (gpaPoints >= 2.0) return "C";
        if (gpaPoints >= 1.7) return "C-";
        if (gpaPoints >= 1.3) return "D+";
        if (gpaPoints >= 1.0) return "D";
        return "F";
    }


    public static int calculateClassRank(String studentId, StudentManager studentManager, GradeManager gradeManager) {
        double myGpa = new GPACalculator(studentId, gradeManager).calculate();
        int rank = 1;
        for (Student s : studentManager.getAllStudents()) {
            double otherGpa = new GPACalculator(s.getStudentId(), gradeManager).calculate();
            if (otherGpa > myGpa) {
                rank++;
            }
        }
        return rank;
    }


    public static double calculateClassAverageGpa(StudentManager studentManager, GradeManager gradeManager) {
        Student[] all = studentManager.getAllStudents();
        if (all.length == 0) {
            return 0.0;
        }
        double sum = 0.0;
        for (Student s : all) {
            sum += new GPACalculator(s.getStudentId(), gradeManager).calculate();
        }
        return sum / all.length;
    }
}