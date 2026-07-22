public class RegularStudent  extends Student{
    private static final double PASSING_GRADE = 50.0;

    public RegularStudent(String name, int age, String email, String phone) {
        super(name, age, email, phone);
    }

    @Override
    public void displayStudentDetails() {
        System.out.printf("         | Passing Grade: %.0f%%%n", getPassingGrade());
    }

    @Override
    public String getStudentType() {
        return "Regular";
    }

    @Override
    public double getPassingGrade() {
        return PASSING_GRADE;
    }
}
