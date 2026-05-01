package com.parallel.batch.service;

import com.parallel.batch.model.Student;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReportService {

    private final StudentRepository studentRepository;

    public ReportService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public void printFinalReport() {
        List<Student> allStudents = studentRepository.findAll();

        System.out.println("\n=== ETL FINAL REPORT ===");
        System.out.println("Total records loaded: " + allStudents.size());

        List<Student> passed = studentRepository.findPassedStudents();
        List<Student> failed = studentRepository.findFailedStudents();
        System.out.println("Passed: " + passed.size());
        System.out.println("Failed: " + failed.size());

        System.out.println("\nGrade Distribution:");
        studentRepository.countByGradeCategory()
                .forEach(row -> System.out.println("  " + row[0] + " -> " + row[1]));

        System.out.println("\nAverage per Subject:");
        studentRepository.findAverageGradeBySubject()
                .forEach(row -> System.out.printf("  %-25s -> %.2f%n", row[0], (Double) row[1]));

        System.out.println("\nTop 3 Students:");
        passed.stream().limit(3).forEach(s ->
            System.out.printf("  %s - %.1f (%s)%n", s.getName(), s.getGrade(), s.getSubject())
        );

        System.out.println("========================");
    }
}
