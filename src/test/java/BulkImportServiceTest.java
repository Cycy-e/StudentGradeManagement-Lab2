import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import Exceptions.StudentNotFoundException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class BulkImportServiceTest {

    @Mock
    private StudentManager studentManager;

    @Test
    void importFrom_skipsUnknownStudent_butStillImportsRemainingRows() throws Exception {
        GradeManager gradeManager = new GradeManager();


        doThrow(new StudentNotFoundException("STU001")).when(studentManager).findStudent("STU001");

        when(studentManager.findStudent("STU002")).thenReturn(new RegularStudent("Bob", 16, "b@x.com", "2"));

        BulkImportService service = new BulkImportService(new CsvParser(), studentManager, gradeManager);

        List<String> lines = List.of(
                "STU001,Mathematics,Core,85",
                "STU002,English,Core,90"
        );

        BulkImportService.ImportResult result = service.importFrom(lines);

        assertEquals(1, result.successCount());
        assertEquals(1, result.failures().size());
        assertTrue(result.failures().get(0).contains("STU001"));


        assertEquals(1, gradeManager.getGradesForStudent("STU002").size());

        verify(studentManager, times(1)).findStudent("STU001");
        verify(studentManager, times(1)).findStudent("STU002");
    }

    @Test
    void importFrom_malformedRow_neverReachesStudentLookup() throws Exception {
        GradeManager gradeManager = new GradeManager();
        BulkImportService service = new BulkImportService(new CsvParser(), studentManager, gradeManager);

        List<String> lines = List.of("STU001,Mathematics,Core"); // missing the Grade column

        BulkImportService.ImportResult result = service.importFrom(lines);

        assertEquals(0, result.successCount());
        assertEquals(1, result.failures().size());

        verify(studentManager, times(0)).findStudent("STU001");
    }
}