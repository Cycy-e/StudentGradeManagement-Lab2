import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class StatisticsCalculatorTest {

    private StudentManager studentManager;
    private GradeManager gradeManager;
    private StatisticsCalculator stats;

    @BeforeEach
    void setUp() {
        studentManager = new StudentManager();
        gradeManager = new GradeManager();
        stats = new StatisticsCalculator(studentManager, gradeManager);
    }

    private void seedFiveGrades() throws Exception {
        Student student = new RegularStudent("Test Student", 16, "t@x.com", "1");
        studentManager.addStudent(student);
        String id = student.getStudentId();

        gradeManager.addGrade(new Grade(id, new CoreSubject("Mathematics", "MATH101"), 60));
        gradeManager.addGrade(new Grade(id, new CoreSubject("English", "ENG101"), 70));
        gradeManager.addGrade(new Grade(id, new CoreSubject("Science", "SCI101"), 80));
        gradeManager.addGrade(new Grade(id, new ElectiveSubject("Art", "ART101"), 90));
        gradeManager.addGrade(new Grade(id, new ElectiveSubject("Music", "MUS101"), 90));
    }

    @Test
    void calculate_delegatesToCalculateMean() throws Exception {
        seedFiveGrades();
        assertEquals(stats.calculateMean(), stats.calculate(), 0.001);
    }

    @Test
    void getCalculationType_returnsExpectedLabel() {
        assertEquals("Class Statistics (Mean)", stats.getCalculationType());
    }

    @Test
    void calculateMean_returnsZero_whenNoGradesExist() {
        assertEquals(0.0, stats.calculateMean());
    }

    @Test
    void calculateMean_averagesAllGrades() throws Exception {
        seedFiveGrades();
        assertEquals(78.0, stats.calculateMean(), 0.001);
    }

    @Test
    void calculateMedian_oddCount_returnsMiddleValue() throws Exception {
        seedFiveGrades();
        assertEquals(80.0, stats.calculateMedian(), 0.001);
    }

    @Test
    void calculateMedian_evenCount_averagesTwoMiddleValues() throws Exception {
        Student student = new RegularStudent("Test Student", 16, "t@x.com", "1");
        studentManager.addStudent(student);
        String id = student.getStudentId();

        gradeManager.addGrade(new Grade(id, new CoreSubject("Mathematics", "MATH101"), 60));
        gradeManager.addGrade(new Grade(id, new CoreSubject("English", "ENG101"), 70));
        gradeManager.addGrade(new Grade(id, new CoreSubject("Science", "SCI101"), 80));
        gradeManager.addGrade(new Grade(id, new ElectiveSubject("Art", "ART101"), 90));

        assertEquals(75.0, stats.calculateMedian(), 0.001);
    }

    @Test
    void calculateMode_returnsMostFrequentValue() throws Exception {
        seedFiveGrades();
        assertEquals(90.0, stats.calculateMode(), 0.001);
    }

    @Test
    void calculateStandardDeviation_matchesExpectedValue() throws Exception {
        seedFiveGrades();
        assertEquals(11.66, stats.calculateStandardDeviation(), 0.01);
    }

    @Test
    void getRange_isDifferenceBetweenHighestAndLowest() throws Exception {
        seedFiveGrades();
        assertEquals(30.0, stats.getRange(), 0.001);
    }

    @Test
    void getHighestGrade_returnsNull_whenNoGradesExist() {
        assertNull(stats.getHighestGrade());
    }

    @Test
    void getHighestGrade_returnsCorrectGrade() throws Exception {
        seedFiveGrades();
        assertEquals(90.0, stats.getHighestGrade().getGrade(), 0.001);
    }

    @Test
    void getLowestGrade_returnsCorrectGrade() throws Exception {
        seedFiveGrades();
        assertEquals(60.0, stats.getLowestGrade().getGrade(), 0.001);
    }

    @Test
    void getGradeDistribution_bucketsGradesCorrectly() throws Exception {
        seedFiveGrades();
        Map<String, Integer> distribution = stats.getGradeDistribution();

        assertEquals(2, distribution.get("A"));
        assertEquals(1, distribution.get("B"));
        assertEquals(1, distribution.get("C"));
        assertEquals(1, distribution.get("D"));
        assertEquals(0, distribution.get("F"));
    }

    @Test
    void getAverageByType_onlyIncludesMatchingSubjectType() throws Exception {
        seedFiveGrades();
        assertEquals(70.0, stats.getAverageByType("Core"), 0.001);
        assertEquals(90.0, stats.getAverageByType("Elective"), 0.001);
    }

    @Test
    void getSubjectAveragesByType_groupsBySubjectName() throws Exception {
        Student student = new RegularStudent("Test Student", 16, "t@x.com", "1");
        studentManager.addStudent(student);
        String id = student.getStudentId();

        gradeManager.addGrade(new Grade(id, new CoreSubject("Mathematics", "MATH101"), 80));
        gradeManager.addGrade(new Grade(id, new CoreSubject("Mathematics", "MATH101"), 90));

        Map<String, Double> averages = stats.getSubjectAveragesByType("Core");

        assertEquals(85.0, averages.get("Mathematics"), 0.001);
    }

    @Test
    void getAverageByStudentType_averagesEachMatchingStudentsOwnAverage() throws Exception {
        Student regular = new RegularStudent("Regular One", 16, "r@x.com", "1");
        Student honors = new HonorsStudent("Honors One", 16, "h@x.com", "2");
        studentManager.addStudent(regular);
        studentManager.addStudent(honors);

        gradeManager.addGrade(new Grade(regular.getStudentId(), new CoreSubject("Mathematics", "MATH101"), 60));
        gradeManager.addGrade(new Grade(honors.getStudentId(), new CoreSubject("Mathematics", "MATH101"), 90));

        assertEquals(60.0, stats.getAverageByStudentType("Regular"), 0.001);
        assertEquals(90.0, stats.getAverageByStudentType("Honors"), 0.001);
    }

    @Test
    void countByStudentType_countsCorrectly() {
        studentManager.addStudent(new RegularStudent("Regular One", 16, "r@x.com", "1"));
        studentManager.addStudent(new RegularStudent("Regular Two", 16, "r2@x.com", "2"));
        studentManager.addStudent(new HonorsStudent("Honors One", 16, "h@x.com", "3"));

        assertEquals(2, stats.countByStudentType("Regular"));
        assertEquals(1, stats.countByStudentType("Honors"));
    }
}