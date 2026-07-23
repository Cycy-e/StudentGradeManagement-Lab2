import java.util.ArrayList;
import java.util.List;

import Exceptions.InvalidFileFormatException;
import Exceptions.InvalidGradeException;
import Exceptions.StudentNotFoundException;


public class BulkImportService {


    public record ImportResult(int successCount, List<String> failures, List<String> logLines) {}

    private final CsvParser parser;
    private final StudentManager studentManager;
    private final GradeManager gradeManager;

    public BulkImportService(CsvParser parser, StudentManager studentManager, GradeManager gradeManager) {
        this.parser = parser;
        this.studentManager = studentManager;
        this.gradeManager = gradeManager;
    }

    public ImportResult importFrom(List<String> lines) {
        int successCount = 0;
        List<String> failures = new ArrayList<>();
        List<String> logLines = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            int rowNumber = i + 1;
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }

            CsvParser.CsvRow row;
            try {
                row = parser.parseLine(rowNumber, line);
            } catch (InvalidFileFormatException e) {
                recordFailure(rowNumber, e.getMessage(), failures, logLines);
                continue;
            }

            try {
                studentManager.findStudent(row.studentId());
                Subject subject = resolveSubject(row.subjectName(), row.subjectType());
                Grade grade = new Grade(row.studentId(), subject, row.grade());
                gradeManager.addGrade(grade);
                successCount++;
                logLines.add(String.format("Row %d: SUCCESS - %s %s %.1f%%",
                        rowNumber, row.studentId(), row.subjectName(), row.grade()));
            } catch (StudentNotFoundException e) {
                recordFailure(rowNumber, "Invalid student ID (" + row.studentId() + ")", failures, logLines);
            } catch (InvalidGradeException e) {
                recordFailure(rowNumber, "Grade out of range (" + (int) row.grade() + ")", failures, logLines);
            }
        }

        return new ImportResult(successCount, failures, logLines);
    }

    private void recordFailure(int rowNumber, String reason, List<String> failures, List<String> logLines) {
        String message = "Row " + rowNumber + ": " + reason;
        failures.add(message);
        logLines.add("Row " + rowNumber + ": FAILED - " + reason);
    }

    /** Builds a Subject from a plain name + type string; generates a simple code since the CSV doesn't supply one. */
    private Subject resolveSubject(String name, String type) {
        String code = name.replaceAll("\\s+", "").toUpperCase();
        code = code.length() > 4 ? code.substring(0, 4) + "1" : code + "101";
        return type.equalsIgnoreCase("Core") ? new CoreSubject(name, code) : new ElectiveSubject(name, code);
    }
}