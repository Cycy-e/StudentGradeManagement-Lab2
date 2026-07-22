import java.text.SimpleDateFormat;
import java.util.Date;


public class Grade implements Gradable {

    private static int gradeCounter = 0;

    private final String gradeId;
    private final String studentId;
    private final Subject subject;
    private double grade;
    private final String date;

    public Grade(String studentId, Subject subject, double grade) {
        gradeCounter++;
        this.gradeId = String.format("GRD%03d", gradeCounter);
        this.studentId = studentId;
        this.subject = subject;
        this.date = new SimpleDateFormat("dd-MM-yyyy").format(new Date());

        if (!recordGrade(grade)) {
            throw new IllegalArgumentException(
                    "Grade must be between 0 and 100. Received: " + grade);
        }
    }

    @Override
    public boolean validateGrade(double grade) {
        return grade >= 0 && grade <= 100;
    }

    @Override
    public boolean recordGrade(double grade) {
        if (validateGrade(grade)) {
            this.grade = grade;
            return true;
        }
        return false;
    }

    public String getGradeId() { return gradeId; }
    public String getStudentId() { return studentId; }
    public Subject getSubject() { return subject; }
    public double getGrade() { return grade; }
    public String getDate() { return date; }

    public void displayGradeDetails() {
        System.out.printf("%-8s| %-11s| %-17s| %-10s| %.1f%%%n",
                gradeId, date, subject.getSubjectName(), subject.getSubjectType(), grade);
    }

    public String getLetterGrade() {
        if (grade >= 90) return "A";
        if (grade >= 80) return "B";
        if (grade >= 70) return "C";
        if (grade >= 60) return "D";
        return "F";
    }
}