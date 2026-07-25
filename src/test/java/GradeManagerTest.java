import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GradeManagerTest {

    private GradeManager gradeManager;

    @BeforeEach
    void setUp() {
        gradeManager = new GradeManager();
    }

    @Test
    void addGrade_increasesGradeCount() throws Exception {
        gradeManager.addGrade(new Grade("STU001", new CoreSubject("Mathematics", "MATH101"), 85));
        assertEquals(1, gradeManager.getGradeCount());
    }

    @Test
    void getGradesForStudent_returnsEmptyList_whenNoGradesExist() {
        assertTrue(gradeManager.getGradesForStudent("STU999").isEmpty());
    }

    @Test
    void getGradesForStudent_onlyReturnsMatchingStudent() throws Exception {
        gradeManager.addGrade(new Grade("STU001", new CoreSubject("Mathematics", "MATH101"), 85));
        gradeManager.addGrade(new Grade("STU002", new CoreSubject("Mathematics", "MATH101"), 70));

        List<Grade> result = gradeManager.getGradesForStudent("STU001");

        assertEquals(1, result.size());
        assertEquals("STU001", result.get(0).getStudentId());
    }

    @Test
    void getGradesForStudent_isCaseInsensitiveOnStudentId() throws Exception {
        gradeManager.addGrade(new Grade("STU001", new CoreSubject("Mathematics", "MATH101"), 85));

        assertEquals(1, gradeManager.getGradesForStudent("stu001").size());
    }

    @Test
    void calculateCoreAverage_onlyAveragesCoreGrades() throws Exception {
        gradeManager.addGrade(new Grade("STU001", new CoreSubject("Mathematics", "MATH101"), 80));
        gradeManager.addGrade(new Grade("STU001", new CoreSubject("English", "ENG101"), 90));
        gradeManager.addGrade(new Grade("STU001", new ElectiveSubject("Art", "ART101"), 50));

        assertEquals(85.0, gradeManager.calculateCoreAverage("STU001"), 0.001);
    }

    @Test
    void calculateElectiveAverage_onlyAveragesElectiveGrades() throws Exception {
        gradeManager.addGrade(new Grade("STU001", new CoreSubject("Mathematics", "MATH101"), 80));
        gradeManager.addGrade(new Grade("STU001", new ElectiveSubject("Art", "ART101"), 60));
        gradeManager.addGrade(new Grade("STU001", new ElectiveSubject("Music", "MUS101"), 70));

        assertEquals(65.0, gradeManager.calculateElectiveAverage("STU001"), 0.001);
    }

    @Test
    void calculateCoreAverage_returnsZero_whenNoCoreGradesExist() throws Exception {
        gradeManager.addGrade(new Grade("STU001", new ElectiveSubject("Art", "ART101"), 60));

        assertEquals(0.0, gradeManager.calculateCoreAverage("STU001"));
    }

    @Test
    void calculateOverallAverage_averagesAcrossAllSubjectTypes() throws Exception {
        gradeManager.addGrade(new Grade("STU001", new CoreSubject("Mathematics", "MATH101"), 80));
        gradeManager.addGrade(new Grade("STU001", new ElectiveSubject("Art", "ART101"), 60));

        assertEquals(70.0, gradeManager.calculateOverallAverage("STU001"), 0.001);
    }

    @Test
    void calculateOverallAverage_returnsZero_whenStudentHasNoGrades() {
        assertEquals(0.0, gradeManager.calculateOverallAverage("STU999"));
    }

    @Test
    void getAllGrades_includesGradesAcrossMultipleStudents() throws Exception {
        gradeManager.addGrade(new Grade("STU001", new CoreSubject("Mathematics", "MATH101"), 80));
        gradeManager.addGrade(new Grade("STU002", new CoreSubject("Mathematics", "MATH101"), 90));

        assertEquals(2, gradeManager.getAllGrades().size());
    }

    @Test
    void getGradeCount_startsAtZero() {
        assertEquals(0, gradeManager.getGradeCount());
        assertFalse(gradeManager.getAllGrades().size() > 0);
    }
}