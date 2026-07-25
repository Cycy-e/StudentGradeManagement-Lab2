import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportGeneratorTest {

    private StudentManager studentManager;
    private GradeManager gradeManager;
    private Student student;

    @BeforeEach
    void setUp() {
        studentManager = new StudentManager();
        gradeManager = new GradeManager();
        student = new RegularStudent("Alice Johnson", 16, "a@x.com", "1");
        studentManager.addStudent(student);
    }

    @Test
    void generateSummaryReport_includesStudentIdentity() {
        String report = ReportGenerator.generateSummaryReport(student, gradeManager);

        assertTrue(report.contains(student.getStudentId()));
        assertTrue(report.contains("Alice Johnson"));
        assertTrue(report.contains("Regular"));
    }

    @Test
    void generateSummaryReport_showsNoGradesMessage_whenStudentHasNoGrades() {
        String report = ReportGenerator.generateSummaryReport(student, gradeManager);

        assertTrue(report.contains("No grades recorded"));
        assertFalse(report.contains("Overall Average"));
    }

    @Test
    void generateSummaryReport_showsAverageAndStatus_whenGradesExist() throws Exception {
        gradeManager.addGrade(new Grade(student.getStudentId(), new CoreSubject("Mathematics", "MATH101"), 80));

        String report = ReportGenerator.generateSummaryReport(student, gradeManager);

        assertTrue(report.contains("Overall Average: 80.0%"));
        assertTrue(report.contains("Status: PASSING"));
    }

    @Test
    void generateSummaryReport_showsFailingStatus_whenBelowPassingGrade() throws Exception {
        gradeManager.addGrade(new Grade(student.getStudentId(), new CoreSubject("Mathematics", "MATH101"), 30));

        String report = ReportGenerator.generateSummaryReport(student, gradeManager);

        assertTrue(report.contains("Status: FAILING"));
    }

    @Test
    void generateDetailedReport_includesGradeHistoryTable() throws Exception {
        gradeManager.addGrade(new Grade(student.getStudentId(), new CoreSubject("Mathematics", "MATH101"), 85));

        String report = ReportGenerator.generateDetailedReport(student, gradeManager);

        assertTrue(report.contains("GRADE HISTORY"));
        assertTrue(report.contains("Mathematics"));
        assertTrue(report.contains("Core Subjects Average"));
        assertTrue(report.contains("Elective Subjects Average"));
    }

    @Test
    void generateDetailedReport_omitsGradeHistoryTable_whenNoGrades() {
        String report = ReportGenerator.generateDetailedReport(student, gradeManager);

        assertFalse(report.contains("GRADE HISTORY"));
    }
}