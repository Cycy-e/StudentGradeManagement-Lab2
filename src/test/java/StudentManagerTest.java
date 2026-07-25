import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import Exceptions.StudentNotFoundException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentManagerTest {

    private StudentManager studentManager;
    private GradeManager gradeManager;

    @BeforeEach
    void setUp() {
        studentManager = new StudentManager();
        gradeManager = new GradeManager();
    }

    @Test
    void addStudent_increasesStudentCount() {
        studentManager.addStudent(new RegularStudent("Alice Johnson", 16, "a@x.com", "1"));
        assertEquals(1, studentManager.getStudentCount());
    }

    @Test
    void findStudent_returnsMatchingStudent() throws Exception {
        Student student = new RegularStudent("Alice Johnson", 16, "a@x.com", "1");
        studentManager.addStudent(student);

        assertEquals(student, studentManager.findStudent(student.getStudentId()));
    }

    @Test
    void findStudent_isCaseInsensitive() throws Exception {
        Student student = new RegularStudent("Alice Johnson", 16, "a@x.com", "1");
        studentManager.addStudent(student);

        assertEquals(student, studentManager.findStudent(student.getStudentId().toLowerCase()));
    }

    @Test
    void findStudent_throwsStudentNotFoundException_whenNoMatch() {
        StudentNotFoundException exception = assertThrows(StudentNotFoundException.class,
                () -> studentManager.findStudent("STU999"));

        assertEquals("STU999", exception.getStudentId());
    }

    @Test
    void search_findsCaseInsensitivePartialNameMatch() {
        studentManager.addStudent(new RegularStudent("Alice Johnson", 16, "a@x.com", "1"));
        studentManager.addStudent(new HonorsStudent("Bob Johnson", 17, "b@x.com", "2"));
        studentManager.addStudent(new RegularStudent("Carol Martinez", 16, "c@x.com", "3"));

        List<Student> results = studentManager.search("john");

        assertEquals(2, results.size());
    }

    @Test
    void search_returnsEmptyList_whenNoNameMatches() {
        studentManager.addStudent(new RegularStudent("Alice Johnson", 16, "a@x.com", "1"));

        assertTrue(studentManager.search("xyz").isEmpty());
    }

    @Test
    void searchByGradeRange_includesStudentsWithinRangeInclusive() throws Exception {
        Student student = new RegularStudent("Alice Johnson", 16, "a@x.com", "1");
        studentManager.addStudent(student);
        gradeManager.addGrade(new Grade(student.getStudentId(), new CoreSubject("Mathematics", "MATH101"), 80));

        assertEquals(1, studentManager.searchByGradeRange(80, 90, gradeManager).size());
        assertEquals(1, studentManager.searchByGradeRange(70, 80, gradeManager).size());
        assertEquals(0, studentManager.searchByGradeRange(81, 100, gradeManager).size());
    }

    @Test
    void searchByType_isCaseInsensitive() {
        studentManager.addStudent(new RegularStudent("Alice Johnson", 16, "a@x.com", "1"));
        studentManager.addStudent(new HonorsStudent("Bob Smith", 17, "b@x.com", "2"));

        assertEquals(1, studentManager.searchByType("regular").size());
        assertEquals(1, studentManager.searchByType("HONORS").size());
    }

    @Test
    void listStudentIds_joinsAllIdsWithCommas() {
        Student alice = new RegularStudent("Alice Johnson", 16, "a@x.com", "1");
        Student bob = new HonorsStudent("Bob Smith", 17, "b@x.com", "2");
        studentManager.addStudent(alice);
        studentManager.addStudent(bob);

        String expected = alice.getStudentId() + ", " + bob.getStudentId();
        assertEquals(expected, studentManager.listStudentIds());
    }

    @Test
    void listStudentIds_returnsEmptyString_whenNoStudents() {
        assertEquals("", studentManager.listStudentIds());
    }

    @Test
    void getAverageClassGrade_averagesAcrossAllStudents() throws Exception {
        Student alice = new RegularStudent("Alice Johnson", 16, "a@x.com", "1");
        Student bob = new RegularStudent("Bob Smith", 17, "b@x.com", "2");
        studentManager.addStudent(alice);
        studentManager.addStudent(bob);

        gradeManager.addGrade(new Grade(alice.getStudentId(), new CoreSubject("Mathematics", "MATH101"), 80));
        gradeManager.addGrade(new Grade(bob.getStudentId(), new CoreSubject("Mathematics", "MATH101"), 60));

        assertEquals(70.0, studentManager.getAverageClassGrade(gradeManager), 0.001);
    }

    @Test
    void getAverageClassGrade_returnsZero_whenNoStudents() {
        assertEquals(0.0, studentManager.getAverageClassGrade(gradeManager));
    }

    @Test
    void getAllStudents_returnsExactlyAddedStudents() {
        studentManager.addStudent(new RegularStudent("Alice Johnson", 16, "a@x.com", "1"));
        studentManager.addStudent(new HonorsStudent("Bob Smith", 17, "b@x.com", "2"));

        assertEquals(2, studentManager.getAllStudents().length);
    }
}