import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import Exceptions.ReportExportException;
import Interfaces.Exportable;


public class FileExporter implements Exportable {

    private static final String REPORTS_DIR = "reports";

    private final String content;

    public FileExporter(String content) {
        this.content = content;
    }

    @Override
    public String exportTo(String fileName) throws ReportExportException {
        try {
            Path reportsDir = Paths.get(REPORTS_DIR);
            Files.createDirectories(reportsDir);

            Path fullPath = reportsDir.resolve(fileName);
            Files.writeString(fullPath, content, StandardCharsets.UTF_8);

            return fullPath.toString();
        } catch (IOException e) {
            throw new ReportExportException(
                    "Could not write report to '" + fileName + "': " + e.getMessage(), e);
        }
    }
}