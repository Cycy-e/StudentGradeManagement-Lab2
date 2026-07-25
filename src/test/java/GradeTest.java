import org.junit.jupiter.api.Test;

import Exceptions.InvalidGradeException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GradeTest {

    private final Subject subject = new CoreSubject("Mathematics", "MATH101");

    @Test
    void constructor_acceptsZero() throws Exception {
        Grade grade = new Grade("STU001", subject, 0);
        assertEquals(0.0, grade.getGrade());
    }

    @Test
    void constructor_acceptsOneHundred() throws Exception {
        Grade grade = new Grade("STU001", subject, 100);
        assertEquals(100.0, grade.getGrade());
    }

    @Test
    void constructor_throwsInvalidGradeException_belowZero() {
        assertThrows(InvalidGradeException.class, () -> new Grade("STU001", subject, -1));
    }

    @Test
    void constructor_throwsInvalidGradeException_aboveOneHundred() {
        assertThrows(InvalidGradeException.class, () -> new Grade("STU001", subject, 101));
    }

    @Test
    void constructor_storesStudentIdSubjectAndGrade() throws Exception {
        Grade grade = new Grade("STU001", subject, 85);

        assertEquals("STU001", grade.getStudentId());
        assertEquals(subject, grade.getSubject());
        assertEquals(85.0, grade.getGrade());
    }

    @Test
    void gradeId_matchesExpectedFormat() throws Exception {
        Grade grade = new Grade("STU001", subject, 85);
        assertTrue(grade.getGradeId().matches("GRD\\d{3}"));
    }

    @Test
    void date_matchesExpectedFormat() throws Exception {
        Grade grade = new Grade("STU001", subject, 85);
        assertTrue(grade.getDate().matches("\\d{2}-\\d{2}-\\d{4}"));
    }

    @Test
    void validateGrade_acceptsValuesInRange() throws Exception {
        Grade grade = new Grade("STU001", subject, 85);
        assertTrue(grade.validateGrade(0));
        assertTrue(grade.validateGrade(100));
        assertTrue(grade.validateGrade(50));
    }

    @Test
    void validateGrade_rejectsValuesOutOfRange() throws Exception {
        Grade grade = new Grade("STU001", subject, 85);
        assertFalse(grade.validateGrade(-0.1));
        assertFalse(grade.validateGrade(100.1));
    }

    @Test
    void recordGrade_updatesValue_whenValid() throws Exception {
        Grade grade = new Grade("STU001", subject, 85);
        boolean result = grade.recordGrade(95);

        assertTrue(result);
        assertEquals(95.0, grade.getGrade());
    }

    @Test
    void recordGrade_leavesValueUnchanged_whenInvalid() throws Exception {
        Grade grade = new Grade("STU001", subject, 85);
        boolean result = grade.recordGrade(150);

        assertFalse(result);
        assertEquals(85.0, grade.getGrade());
    }

    @Test
    void getLetterGrade_topBoundary() throws Exception {
        assertEquals("A", new Grade("STU001", subject, 93).getLetterGrade());
        assertEquals("A", new Grade("STU001", subject, 100).getLetterGrade());
    }

    @Test
    void getLetterGrade_bBoundary() throws Exception {
        assertEquals("B", new Grade("STU001", subject, 80).getLetterGrade());
        assertEquals("C", new Grade("STU001", subject, 79.9).getLetterGrade());
    }

    @Test
    void getLetterGrade_cBoundary() throws Exception {
        assertEquals("C", new Grade("STU001", subject, 70).getLetterGrade());
        assertEquals("D", new Grade("STU001", subject, 69.9).getLetterGrade());
    }

    @Test
    void getLetterGrade_dBoundary() throws Exception {
        assertEquals("D", new Grade("STU001", subject, 60).getLetterGrade());
        assertEquals("F", new Grade("STU001", subject, 59.9).getLetterGrade());
    }

    @Test
    void getLetterGrade_bottomBoundary() throws Exception {
        assertEquals("F", new Grade("STU001", subject, 0).getLetterGrade());
    }
}