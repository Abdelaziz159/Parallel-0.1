package com.parallel.multithreading.processor;

import com.parallel.multithreading.model.Student;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

public class FileChunkProcessor implements Callable<List<Student>> {

    private final String filePath;
    private final int startLine;
    private final int endLine;
    private final int threadId;

    public FileChunkProcessor(String filePath, int startLine, int endLine, int threadId) {
        this.filePath = filePath;
        this.startLine = startLine;
        this.endLine = endLine;
        this.threadId = threadId;
    }

    @Override
    public List<Student> call() throws Exception {
        List<Student> students = new ArrayList<>();

        System.out.println("[Thread-" + threadId + "] Started: lines " + startLine + " to " + endLine);

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int currentLine = 0;

            while ((line = reader.readLine()) != null) {
                currentLine++;
                if (currentLine < startLine) continue;
                if (currentLine > endLine) break;
                if (line.startsWith("id")) continue;

                Student student = parseLine(line);
                if (student != null) {
                    students.add(student);
                }
            }
        } catch (IOException e) {
            System.err.println("[Thread-" + threadId + "] Error: " + e.getMessage());
        }

        System.out.println("[Thread-" + threadId + "] Finished: " + students.size() + " records");
        return students;
    }

    private Student parseLine(String line) {
        try {
            String[] parts = line.split(",");
            if (parts.length < 4) return null;

            int id = Integer.parseInt(parts[0].trim());
            String name = parts[1].trim();
            double grade = Double.parseDouble(parts[2].trim());
            String subject = parts[3].trim();

            return new Student(id, name, grade, subject);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
