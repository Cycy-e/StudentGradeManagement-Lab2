import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import Interfaces.Calculable;


public class StatisticsCalculator implements Calculable {

    private final StudentManager studentManager;
    private final GradeManager gradeManager;

    public StatisticsCalculator(StudentManager studentManager, GradeManager gradeManager) {
        this.studentManager = studentManager;
        this.gradeManager = gradeManager;
    }

    @Override
    public double calculate() {
        return calculateMean();
    }

    @Override
    public String getCalculationType() {
        return "Class Statistics (Mean)";
    }

    public double calculateMean() {
        List<Grade> all = gradeManager.getAllGrades();
        if (all.isEmpty()) return 0.0;
        double sum = 0.0;
        for (Grade g : all) sum += g.getGrade();
        return sum / all.size();
    }

    public double calculateMedian() {
        List<Double> values = extractValues(gradeManager.getAllGrades());
        if (values.isEmpty()) return 0.0;
        Collections.sort(values);
        int n = values.size();
        return (n % 2 == 0)
                ? (values.get(n / 2 - 1) + values.get(n / 2)) / 2.0
                : values.get(n / 2);
    }

    public double calculateMode() {
        List<Grade> all = gradeManager.getAllGrades();
        if (all.isEmpty()) return 0.0;
        Map<Double, Integer> frequency = new LinkedHashMap<>();
        for (Grade g : all) {
            frequency.merge(g.getGrade(), 1, Integer::sum);
        }
        double modeValue = all.get(0).getGrade();
        int maxCount = 0;
        for (Map.Entry<Double, Integer> entry : frequency.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                modeValue = entry.getKey();
            }
        }
        return modeValue;
    }

    public double calculateStandardDeviation() {
        List<Grade> all = gradeManager.getAllGrades();
        if (all.isEmpty()) return 0.0;
        double mean = calculateMean();
        double sumSquaredDiff = 0.0;
        for (Grade g : all) {
            double diff = g.getGrade() - mean;
            sumSquaredDiff += diff * diff;
        }
        return Math.sqrt(sumSquaredDiff / all.size());
    }

    public double getRange() {
        Grade highest = getHighestGrade();
        Grade lowest = getLowestGrade();
        if (highest == null || lowest == null) return 0.0;
        return highest.getGrade() - lowest.getGrade();
    }

    public Grade getHighestGrade() {
        List<Grade> all = gradeManager.getAllGrades();
        Grade highest = null;
        for (Grade g : all) {
            if (highest == null || g.getGrade() > highest.getGrade()) {
                highest = g;
            }
        }
        return highest;
    }

    public Grade getLowestGrade() {
        List<Grade> all = gradeManager.getAllGrades();
        Grade lowest = null;
        for (Grade g : all) {
            if (lowest == null || g.getGrade() < lowest.getGrade()) {
                lowest = g;
            }
        }
        return lowest;
    }


    public Map<String, Integer> getGradeDistribution() {
        Map<String, Integer> distribution = new LinkedHashMap<>();
        distribution.put("A", 0);
        distribution.put("B", 0);
        distribution.put("C", 0);
        distribution.put("D", 0);
        distribution.put("F", 0);

        for (Grade g : gradeManager.getAllGrades()) {
            double v = g.getGrade();
            if (v >= 90) distribution.merge("A", 1, Integer::sum);
            else if (v >= 80) distribution.merge("B", 1, Integer::sum);
            else if (v >= 70) distribution.merge("C", 1, Integer::sum);
            else if (v >= 60) distribution.merge("D", 1, Integer::sum);
            else distribution.merge("F", 1, Integer::sum);
        }
        return distribution;
    }


    public Map<String, Double> getSubjectAveragesByType(String subjectType) {
        Map<String, List<Double>> bySubject = new LinkedHashMap<>();
        for (Grade g : gradeManager.getAllGrades()) {
            if (g.getSubject().getSubjectType().equals(subjectType)) {
                bySubject.computeIfAbsent(g.getSubject().getSubjectName(), k -> new ArrayList<>())
                        .add(g.getGrade());
            }
        }
        Map<String, Double> averages = new LinkedHashMap<>();
        for (Map.Entry<String, List<Double>> entry : bySubject.entrySet()) {
            averages.put(entry.getKey(), average(entry.getValue()));
        }
        return averages;
    }


    public double getAverageByType(String subjectType) {
        List<Double> values = new ArrayList<>();
        for (Grade g : gradeManager.getAllGrades()) {
            if (g.getSubject().getSubjectType().equals(subjectType)) {
                values.add(g.getGrade());
            }
        }
        return average(values);
    }


    public double getAverageByStudentType(String studentType) {
        List<Double> studentAverages = new ArrayList<>();
        for (Student s : studentManager.getAllStudents()) {
            if (s.getStudentType().equalsIgnoreCase(studentType)) {
                studentAverages.add(s.calculateAverageGrade(gradeManager.getGradesForStudent(s.getStudentId())));
            }
        }
        return average(studentAverages);
    }

    public int countByStudentType(String studentType) {
        int count = 0;
        for (Student s : studentManager.getAllStudents()) {
            if (s.getStudentType().equalsIgnoreCase(studentType)) {
                count++;
            }
        }
        return count;
    }

    private List<Double> extractValues(List<Grade> grades) {
        List<Double> values = new ArrayList<>();
        for (Grade g : grades) {
            values.add(g.getGrade());
        }
        return values;
    }

    private double average(List<Double> values) {
        if (values.isEmpty()) return 0.0;
        double sum = 0.0;
        for (double v : values) sum += v;
        return sum / values.size();
    }
}