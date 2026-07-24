
import java.util.List;

public abstract class Student {

    private static int studentCounter = 0;

    private final String studentId;
    private String name;
    private int age;
    private String email;
    private String phone;
    private String status;

    public Student(String name, int age, String email, String phone) {
        studentCounter++;
        this.studentId = String.format("STU%03d", studentCounter);
        this.name = name;
        this.age = age;
        this.email = email;
        this.phone = phone;
        this.status = "Active";
    }


    public String getStudentId() { return studentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // ----- Abstract behavior every subclass must define -----
    public abstract void displayStudentDetails();
    public abstract String getStudentType();
    public abstract double getPassingGrade();


    public double calculateAverageGrade(List<Grade> studentGrades) {
        if (studentGrades == null || studentGrades.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (Grade g : studentGrades) {
            sum += g.getGrade();
        }
        return sum / studentGrades.size();
    }

    public boolean isPassing(double average) {
        return average >= getPassingGrade();
    }
}

