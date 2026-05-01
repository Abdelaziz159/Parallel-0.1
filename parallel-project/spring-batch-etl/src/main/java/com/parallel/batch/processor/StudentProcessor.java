package com.parallel.batch.processor;

import com.parallel.batch.model.Student;
import com.parallel.batch.model.StudentCsvDto;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class StudentProcessor implements ItemProcessor<StudentCsvDto, Student> {

    @Override
    public Student process(StudentCsvDto csvDto) throws Exception {
        double grade;
        try {
            grade = Double.parseDouble(csvDto.getGrade());
        } catch (NumberFormatException e) {
            System.out.println("Skipping invalid record: " + csvDto.getName());
            return null;
        }

        if (grade < 0 || grade > 100) {
            System.out.println("Skipping out-of-range grade: " + csvDto.getName());
            return null;
        }

        Student student = new Student(
                Integer.parseInt(csvDto.getId()),
                formatName(csvDto.getName()),
                grade,
                csvDto.getSubject().trim(),
                csvDto.getEmail().toLowerCase().trim()
        );

        student.setGradeCategory(getCategory(grade));
        student.setStatus("VALID");

        return student;
    }

    private String getCategory(double grade) {
        if (grade >= 90) return "A - Excellent";
        if (grade >= 80) return "B - Very Good";
        if (grade >= 70) return "C - Good";
        if (grade >= 60) return "D - Pass";
        return "F - Fail";
    }

    private String formatName(String name) {
        if (name == null || name.isBlank()) return "Unknown";
        String[] words = name.trim().split("_");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                result.append(Character.toUpperCase(word.charAt(0)))
                      .append(word.substring(1).toLowerCase())
                      .append(" ");
            }
        }
        return result.toString().trim();
    }
}
