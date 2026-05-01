package com.parallel.multithreading.service;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

public class CsvGeneratorService {

    private static final String[] NAMES = {
            "Ahmed", "Mohamed", "Sara", "Fatima", "Omar",
            "Ali", "Nour", "Hassan", "Mona", "Youssef",
            "Layla", "Karim", "Dina", "Tariq", "Rania"
    };

    private static final String[] SUBJECTS = {
            "Parallel Computing", "Data Structures", "Algorithms",
            "Database", "Networks", "Operating Systems"
    };

    public void generateLargeFile(String filePath, int numberOfRecords) throws IOException {
        System.out.println("Generating " + numberOfRecords + " records...");

        Random random = new Random();
        long startTime = System.currentTimeMillis();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("id,name,grade,subject");
            writer.newLine();

            for (int i = 1; i <= numberOfRecords; i++) {
                String name = NAMES[random.nextInt(NAMES.length)] + "_" + i;
                double grade = 30 + (random.nextDouble() * 70);
                String subject = SUBJECTS[random.nextInt(SUBJECTS.length)];

                writer.write(i + "," + name + "," + String.format("%.1f", grade) + "," + subject);
                writer.newLine();
            }
        }

        long elapsed = System.currentTimeMillis() - startTime;
        System.out.println("File ready in " + elapsed + "ms -> " + filePath);
    }
}
