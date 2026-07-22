package Exceptions;


public class InvalidGradeException extends GradeManagementException {

    private final double invalidValue;

    public InvalidGradeException(double invalidValue) {
        super("Grade must be between 0 and 100. You entered: " + invalidValue);
        this.invalidValue = invalidValue;
    }

    public double getInvalidValue() {
        return invalidValue;
    }
}
