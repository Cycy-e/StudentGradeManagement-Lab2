package Exceptions;


public class GradeManagementException extends Exception {

    public GradeManagementException(String message) {
        super(message);
    }

    public GradeManagementException(String message, Throwable cause) {
        super(message, cause);
    }
}
