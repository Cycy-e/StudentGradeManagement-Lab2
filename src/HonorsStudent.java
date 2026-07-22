public class HonorsStudent extends Student{

    private static final double PASSING_GRADE = 60.0;
    private static final double HONORS_THRESHOLD = 85.0;

    private boolean honorsEligible;

    public HonorsStudent(String name, int age, String email, String phone) {
        super(name, age, email, phone);
        this.honorsEligible = false;
    }

    @Override
    public void displayStudentDetails() {
        System.out.printf("         | Passing Grade: %.0f%% | Honors Eligible: %s%n",
                getPassingGrade(), honorsEligible ? "Yes" : "No");
    }

    @Override
    public String getStudentType() {
        return "Honors";
    }

    @Override
    public double getPassingGrade() {
        return PASSING_GRADE;
    }


    public boolean checkHonorsEligibility(double average) {
        honorsEligible = average >= HONORS_THRESHOLD;
        return honorsEligible;
    }

    public boolean isHonorsEligible() {
        return honorsEligible;
    }
}
