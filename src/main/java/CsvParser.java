import Exceptions.InvalidFileFormatException;


public class CsvParser {


    public record CsvRow(String studentId, String subjectName, String subjectType, double grade) {}

    public CsvRow parseLine(int rowNumber, String line) throws InvalidFileFormatException {
        String[] parts = line.split(",", -1);
        if (parts.length != 4) {
            throw new InvalidFileFormatException(rowNumber,
                    "Expected 4 columns (StudentID,SubjectName,SubjectType,Grade), found " + parts.length);
        }

        String studentId = parts[0].trim();
        String subjectName = parts[1].trim();
        String subjectType = parts[2].trim();
        String gradeText = parts[3].trim();

        if (studentId.isEmpty() || subjectName.isEmpty()) {
            throw new InvalidFileFormatException(rowNumber, "Student ID and Subject Name cannot be empty");
        }
        if (!subjectType.equalsIgnoreCase("Core") && !subjectType.equalsIgnoreCase("Elective")) {
            throw new InvalidFileFormatException(rowNumber,
                    "Subject type must be 'Core' or 'Elective', found '" + subjectType + "'");
        }

        double grade;
        try {
            grade = Double.parseDouble(gradeText);
        } catch (NumberFormatException e) {
            throw new InvalidFileFormatException(rowNumber, "Grade must be a number, found '" + gradeText + "'");
        }

        return new CsvRow(studentId, subjectName, subjectType, grade);
    }
}