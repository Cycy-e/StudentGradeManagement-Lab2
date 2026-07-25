import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import Exceptions.ReportExportException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileExporterTest {

    private static final String TEST_FILE_NAME = "file_exporter_test_output.txt";
    private static final String TEST_DIR_NAME = "file_exporter_test_directory";

    @AfterEach
    void cleanUp() throws IOException {
        Files.deleteIfExists(Paths.get("reports", TEST_FILE_NAME));
        Files.deleteIfExists(Paths.get("reports", TEST_DIR_NAME));
    }

    @Test
    void exportTo_writesExactContentToDisk() throws Exception {
        FileExporter exporter = new FileExporter("Hello, report!");
        String path = exporter.exportTo(TEST_FILE_NAME);

        assertEquals("Hello, report!", Files.readString(Paths.get(path)));
    }

    @Test
    void exportTo_returnsPathIncludingReportsDirectoryAndFileName() throws Exception {
        FileExporter exporter = new FileExporter("content");
        String path = exporter.exportTo(TEST_FILE_NAME);

        assertTrue(path.contains("reports"));
        assertTrue(path.contains(TEST_FILE_NAME));
    }

    @Test
    void exportTo_createsFileThatActuallyExists() throws Exception {
        FileExporter exporter = new FileExporter("content");
        String path = exporter.exportTo(TEST_FILE_NAME);

        assertTrue(Files.exists(Paths.get(path)));
    }

    @Test
    void exportTo_throwsReportExportException_whenWriteFails() throws Exception {
        Files.createDirectories(Paths.get("reports", TEST_DIR_NAME));
        FileExporter exporter = new FileExporter("content");

        assertThrows(ReportExportException.class, () -> exporter.exportTo(TEST_DIR_NAME));
    }
}