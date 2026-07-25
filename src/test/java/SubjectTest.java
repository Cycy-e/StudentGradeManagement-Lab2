import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SubjectTest {

    @Test
    void coreSubject_isMandatory() {
        CoreSubject subject = new CoreSubject("Mathematics", "MATH101");
        assertTrue(subject.isMandatory());
    }

    @Test
    void coreSubject_typeIsCore() {
        CoreSubject subject = new CoreSubject("Mathematics", "MATH101");
        assertEquals("Core", subject.getSubjectType());
    }

    @Test
    void electiveSubject_isNotMandatory() {
        ElectiveSubject subject = new ElectiveSubject("Art", "ART101");
        assertFalse(subject.isMandatory());
    }

    @Test
    void electiveSubject_typeIsElective() {
        ElectiveSubject subject = new ElectiveSubject("Art", "ART101");
        assertEquals("Elective", subject.getSubjectType());
    }

    @Test
    void subject_storesNameAndCode() {
        CoreSubject subject = new CoreSubject("Mathematics", "MATH101");
        assertEquals("Mathematics", subject.getSubjectName());
        assertEquals("MATH101", subject.getSubjectCode());
    }

    @Test
    void subject_settersUpdateValues() {
        CoreSubject subject = new CoreSubject("Mathematics", "MATH101");
        subject.setSubjectName("Advanced Mathematics");
        subject.setSubjectCode("MATH201");

        assertEquals("Advanced Mathematics", subject.getSubjectName());
        assertEquals("MATH201", subject.getSubjectCode());
    }
}