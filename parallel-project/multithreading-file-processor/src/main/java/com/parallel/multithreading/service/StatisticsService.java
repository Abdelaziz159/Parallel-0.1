package com.parallel.multithreading.service;

import com.parallel.multithreading.model.Student;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StatisticsService {

    public void printStatistics(List<Student> allStudents) {
        if (allStudents.isEmpty()) {
            System.out.println("No data found.");
            return;
        }

        System.out.println("\n========================================");
        System.out.println("           ANALYSIS RESULTS             ");
        System.out.println("========================================");

        System.out.println("Total Students: " + allStudents.size());

        double avgGrade = allStudents.stream()
                .mapToDouble(Student::getGrade)
                .average()
                .orElse(0);
        System.out.printf("Average Grade: %.2f%n", avgGrade);

        Student topStudent = allStudents.stream()
                .max((s1, s2) -> Double.compare(s1.getGrade(), s2.getGrade()))
                .orElse(null);
        if (topStudent != null) {
            System.out.println("Top Student: " + topStudent.getName() + " (" + topStudent.getGrade() + ")");
        }

        Student lowestStudent = allStudents.stream()
                .min((s1, s2) -> Double.compare(s1.getGrade(), s2.getGrade()))
                .orElse(null);
        if (lowestStudent != null) {
            System.out.println("Lowest Grade: " + lowestStudent.getName() + " (" + lowestStudent.getGrade() + ")");
        }

        System.out.println("\nStudents per Subject:");
        Map<String, Long> subjectCount = allStudents.stream()
                .collect(Collectors.groupingBy(Student::getSubject, Collectors.counting()));
        subjectCount.forEach((subject, count) ->
                System.out.println("  " + subject + ": " + count));

        System.out.println("\nAverage Grade per Subject:");
        Map<String, Double> subjectAvg = allStudents.stream()
                .collect(Collectors.groupingBy(Student::getSubject,
                        Collectors.averagingDouble(Student::getGrade)));
        subjectAvg.forEach((subject, avg) ->
                System.out.printf("  %s: %.2f%n", subject, avg));

        long passed = allStudents.stream().filter(s -> s.getGrade() >= 60).count();
        long failed = allStudents.size() - passed;
        System.out.println("\nPass/Fail:");
        System.out.println("  Passed: " + passed + " (" + String.format("%.1f", (passed * 100.0 / allStudents.size())) + "%)");
        System.out.println("  Failed: " + failed + " (" + String.format("%.1f", (failed * 100.0 / allStudents.size())) + "%)");
        System.out.println("========================================");
    }
}
