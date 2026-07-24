import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;


class GPACalculatorTest {

    private StudentManager studentManager;
    private GradeManager gradeManager;

    @BeforeEach
    void setUp() {
        studentManager = new StudentManager();
        gradeManager = new GradeManager();
    }

    @Test
    void percentageToGpaPoints_topOfScale() {
        assertEquals(4.0, GPACalculator.percentageToGpaPoints(93));
        assertEquals(4.0, GPACalculator.percentageToGpaPoints(100));
    }

    @Test
    void percentageToGpaPoints_belowSixty_isZero() {
        assertEquals(0.0, GPACalculator.percentageToGpaPoints(59.9));
    }

    @Test
    void percentageToGpaPoints_boundaryIsInclusive() {
        // 83 is the bottom of the "B" bracket (83-86 -> 3.0); 82.9 should fall to B- (2.7)
        assertEquals(3.0, GPACalculator.percentageToGpaPoints(83));
        assertEquals(2.7, GPACalculator.percentageToGpaPoints(82.9));
    }

    @Test
    void percentageToLetterGrade_matchesTable() {
        assertEquals("A", GPACalculator.percentageToLetterGrade(93));
        assertEquals("A-", GPACalculator.percentageToLetterGrade(90));
        assertEquals("F", GPACalculator.percentageToLetterGrade(59));
    }

    @Test
    void calculate_returnsZero_whenStudentHasNoGrades() {
        Student student = new RegularStudent("Test Student", 16, "t@x.com", "1");
        studentManager.addStudent(student);

        GPACalculator calculator = new GPACalculator(student.getStudentId(), gradeManager);

        assertEquals(0.0, calculator.calculate());
    }

    @Test
    void calculate_averagesGpaPointsAcrossGrades() throws Exception {
        Student student = new RegularStudent("Test Student", 16, "t@x.com", "1");
        studentManager.addStudent(student);

        gradeManager.addGrade(new Grade(student.getStudentId(), new CoreSubject("Mathematics", "MATH101"), 95)); // 4.0
        gradeManager.addGrade(new Grade(student.getStudentId(), new CoreSubject("English", "ENG101"), 85));      // 3.0

        GPACalculator calculator = new GPACalculator(student.getStudentId(), gradeManager);

        assertEquals(3.5, calculator.calculate(), 0.001);
    }

    @Test
    void calculateClassRank_ranksHigherGpaFirst() throws Exception {
        Student alice = new RegularStudent("Alice", 16, "a@x.com", "1");
        Student bob = new RegularStudent("Bob", 16, "b@x.com", "2");
        studentManager.addStudent(alice);
        studentManager.addStudent(bob);

        gradeManager.addGrade(new Grade(alice.getStudentId(), new CoreSubject("Mathematics", "MATH101"), 95)); // 4.0
        gradeManager.addGrade(new Grade(bob.getStudentId(), new CoreSubject("Mathematics", "MATH101"), 65));   // 1.0

        int aliceRank = GPACalculator.calculateClassRank(alice.getStudentId(), studentManager, gradeManager);
        int bobRank = GPACalculator.calculateClassRank(bob.getStudentId(), studentManager, gradeManager);

        assertEquals(1, aliceRank);
        assertEquals(2, bobRank);
    }
}