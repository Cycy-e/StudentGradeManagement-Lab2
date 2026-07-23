import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import Exceptions.StudentNotFoundException;
import Interfaces.Searchable;


public class StudentManager implements Searchable<Student> {

    private Student[] students;
    private int studentCount;

    public StudentManager() {
        students = new Student[50];
        studentCount = 0;
    }

    public boolean addStudent(Student student) {
        if (studentCount >= students.length) {
            return false;
        }
        students[studentCount++] = student;
        return true;
    }

    public Student findStudent(String studentId) throws StudentNotFoundException {
        for (int i = 0; i < studentCount; i++) {
            if (students[i].getStudentId().equalsIgnoreCase(studentId)) {
                return students[i];
            }
        }
        throw new StudentNotFoundException(studentId);
    }


    @Override
    public List<Student> search(String query) {
        List<Student> matches = new ArrayList<>();
        String needle = query.toLowerCase();
        for (int i = 0; i < studentCount; i++) {
            if (students[i].getName().toLowerCase().contains(needle)) {
                matches.add(students[i]);
            }
        }
        return matches;
    }


    public List<Student> searchByGradeRange(double min, double max, GradeManager gradeManager) {
        List<Student> matches = new ArrayList<>();
        for (int i = 0; i < studentCount; i++) {
            double avg = students[i].calculateAverageGrade(
                    gradeManager.getGradesForStudent(students[i].getStudentId()));
            if (avg >= min && avg <= max) {
                matches.add(students[i]);
            }
        }
        return matches;
    }


    public List<Student> searchByType(String type) {
        List<Student> matches = new ArrayList<>();
        for (int i = 0; i < studentCount; i++) {
            if (students[i].getStudentType().equalsIgnoreCase(type)) {
                matches.add(students[i]);
            }
        }
        return matches;
    }


    public String listStudentIds() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < studentCount; i++) {
            if (i > 0) sb.append(", ");
            sb.append(students[i].getStudentId());
        }
        return sb.toString();
    }

    public void viewAllStudents(GradeManager gradeManager) {
        System.out.println("STUDENT LISTING");
        System.out.println("-".repeat(76));
        for (int i = 0; i < studentCount; i++) {
            Student s = students[i];
            double avg = s.calculateAverageGrade(gradeManager.getGradesForStudent(s.getStudentId()));
            String status = s.isPassing(avg) ? "Passing" : "Failing";

            System.out.printf("%-8s | %-17s | %-12s | %6.1f%% | %s%n",
                    s.getStudentId(), s.getName(), s.getStudentType(), avg, status);
            s.displayStudentDetails();
            System.out.println("-".repeat(76));
        }
        System.out.println("Total Students: " + studentCount);
        System.out.printf("Average Class Grade: %.1f%%%n", getAverageClassGrade(gradeManager));
    }

    public double getAverageClassGrade(GradeManager gradeManager) {
        if (studentCount == 0) return 0.0;
        double total = 0;
        for (int i = 0; i < studentCount; i++) {
            total += students[i].calculateAverageGrade(
                    gradeManager.getGradesForStudent(students[i].getStudentId()));
        }
        return total / studentCount;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public Student[] getAllStudents() {
        return Arrays.copyOf(students, studentCount);
    }
}