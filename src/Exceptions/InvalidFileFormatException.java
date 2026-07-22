package Exceptions;

public class InvalidFileFormatException extends GradeManagementException {

    private final int rowNumber;

    public InvalidFileFormatException(int rowNumber, String reason) {
        super("Row " + rowNumber + ": " + reason);
        this.rowNumber = rowNumber;
    }

    public int getRowNumber() {
        return rowNumber;
    }
}
