import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentTest {

    @Test
    void regularStudent_hasFiftyPercentPassingGrade() {
        RegularStudent student = new RegularStudent("Alice Johnson", 16, "a@x.com", "1");
        assertEquals(50.0, student.getPassingGrade());
    }

    @Test
    void regularStudent_studentTypeIsRegular() {
        RegularStudent student = new RegularStudent("Alice Johnson", 16, "a@x.com", "1");
        assertEquals("Regular", student.getStudentType());
    }

    @Test
    void regularStudent_isPassing_atExactlyFiftyPercent() {
        RegularStudent student = new RegularStudent("Alice Johnson", 16, "a@x.com", "1");
        assertTrue(student.isPassing(50.0));
    }

    @Test
    void regularStudent_isFailing_belowFiftyPercent() {
        RegularStudent student = new RegularStudent("Alice Johnson", 16, "a@x.com", "1");
        assertFalse(student.isPassing(49.9));
    }

    @Test
    void honorsStudent_hasSixtyPercentPassingGrade() {
        HonorsStudent student = new HonorsStudent("Bob Smith", 17, "b@x.com", "2");
        assertEquals(60.0, student.getPassingGrade());
    }

    @Test
    void honorsStudent_studentTypeIsHonors() {
        HonorsStudent student = new HonorsStudent("Bob Smith", 17, "b@x.com", "2");
        assertEquals("Honors", student.getStudentType());
    }

    @Test
    void honorsStudent_startsNotEligible() {
        HonorsStudent student = new HonorsStudent("Bob Smith", 17, "b@x.com", "2");
        assertFalse(student.isHonorsEligible());
    }

    @Test
    void honorsStudent_becomesEligible_atEightyFivePercent() {
        HonorsStudent student = new HonorsStudent("Bob Smith", 17, "b@x.com", "2");
        boolean result = student.checkHonorsEligibility(85.0);

        assertTrue(result);
        assertTrue(student.isHonorsEligible());
    }

    @Test
    void honorsStudent_notEligible_belowEightyFivePercent() {
        HonorsStudent student = new HonorsStudent("Bob Smith", 17, "b@x.com", "2");
        boolean result = student.checkHonorsEligibility(84.9);

        assertFalse(result);
        assertFalse(student.isHonorsEligible());
    }

    @Test
    void honorsStudent_eligibilityUpdatesOnRecheck() {
        HonorsStudent student = new HonorsStudent("Bob Smith", 17, "b@x.com", "2");
        student.checkHonorsEligibility(90.0);
        assertTrue(student.isHonorsEligible());

        student.checkHonorsEligibility(70.0);
        assertFalse(student.isHonorsEligible());
    }

    @Test
    void studentIds_areUniqueAcrossSubclasses() {
        Student first = new RegularStudent("Alice Johnson", 16, "a@x.com", "1");
        Student second = new HonorsStudent("Bob Smith", 17, "b@x.com", "2");

        assertFalse(first.getStudentId().equals(second.getStudentId()));
    }

    @Test
    void calculateAverageGrade_returnsZero_forEmptyGradeList() {
        Student student = new RegularStudent("Alice Johnson", 16, "a@x.com", "1");
        assertEquals(0.0, student.calculateAverageGrade(List.of()));
    }

    @Test
    void newStudent_hasActiveStatus() {
        Student student = new RegularStudent("Alice Johnson", 16, "a@x.com", "1");
        assertEquals("Active", student.getStatus());
    }
}