import org.junit.jupiter.api.Test;

import Exceptions.InvalidFileFormatException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CsvParserTest {

    private final CsvParser parser = new CsvParser();

    @Test
    void parseLine_validCoreRow_parsesCorrectly() throws Exception {
        CsvParser.CsvRow row = parser.parseLine(1, "STU001,Mathematics,Core,85");

        assertEquals("STU001", row.studentId());
        assertEquals("Mathematics", row.subjectName());
        assertEquals("Core", row.subjectType());
        assertEquals(85.0, row.grade());
    }

    @Test
    void parseLine_validElectiveRow_parsesCorrectly() throws Exception {
        CsvParser.CsvRow row = parser.parseLine(1, "STU001,Art,Elective,70");

        assertEquals("Elective", row.subjectType());
        assertEquals(70.0, row.grade());
    }

    @Test
    void parseLine_trimsWhitespaceAroundFields() throws Exception {
        CsvParser.CsvRow row = parser.parseLine(1, " STU001 , Mathematics , Core , 85 ");

        assertEquals("STU001", row.studentId());
        assertEquals("Mathematics", row.subjectName());
    }

    @Test
    void parseLine_subjectTypeIsCaseInsensitive() throws Exception {
        CsvParser.CsvRow row = parser.parseLine(1, "STU001,Mathematics,core,85");
        assertEquals("core", row.subjectType());
    }

    @Test
    void parseLine_throwsInvalidFileFormatException_whenTooFewColumns() {
        InvalidFileFormatException exception = assertThrows(InvalidFileFormatException.class,
                () -> parser.parseLine(7, "STU001,Mathematics,Core"));

        assertEquals(7, exception.getRowNumber());
    }

    @Test
    void parseLine_throwsInvalidFileFormatException_whenTooManyColumns() {
        assertThrows(InvalidFileFormatException.class,
                () -> parser.parseLine(1, "STU001,Mathematics,Core,85,extra"));
    }

    @Test
    void parseLine_throwsInvalidFileFormatException_whenStudentIdEmpty() {
        assertThrows(InvalidFileFormatException.class,
                () -> parser.parseLine(1, ",Mathematics,Core,85"));
    }

    @Test
    void parseLine_throwsInvalidFileFormatException_whenSubjectNameEmpty() {
        assertThrows(InvalidFileFormatException.class,
                () -> parser.parseLine(1, "STU001,,Core,85"));
    }

    @Test
    void parseLine_throwsInvalidFileFormatException_whenSubjectTypeInvalid() {
        assertThrows(InvalidFileFormatException.class,
                () -> parser.parseLine(1, "STU001,Mathematics,Unknown,85"));
    }

    @Test
    void parseLine_throwsInvalidFileFormatException_whenGradeNotANumber() {
        InvalidFileFormatException exception = assertThrows(InvalidFileFormatException.class,
                () -> parser.parseLine(12, "STU001,Mathematics,Core,notanumber"));

        assertEquals(12, exception.getRowNumber());
    }
}