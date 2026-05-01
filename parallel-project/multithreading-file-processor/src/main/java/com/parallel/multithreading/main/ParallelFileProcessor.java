package com.parallel.multithreading.main;

import com.parallel.multithreading.model.Student;
import com.parallel.multithreading.processor.FileChunkProcessor;
import com.parallel.multithreading.service.CsvGeneratorService;
import com.parallel.multithreading.service.StatisticsService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ParallelFileProcessor {

    private static final int NUM_THREADS = Runtime.getRuntime().availableProcessors();
    private static final String FILE_PATH = "students_data.csv";
    private static final int TOTAL_RECORDS = 10_000;

    public static void main(String[] args) throws Exception {

        System.out.println("=== Parallel File Processor ===");
        System.out.println("CPU Cores: " + NUM_THREADS);

        CsvGeneratorService generator = new CsvGeneratorService();
        generator.generateLargeFile(FILE_PATH, TOTAL_RECORDS);

        int totalLines = TOTAL_RECORDS + 1;
        int chunkSize = totalLines / NUM_THREADS;

        System.out.println("Total lines: " + totalLines);
        System.out.println("Lines per thread: " + chunkSize);

        ExecutorService executor = Executors.newFixedThreadPool(NUM_THREADS);
        List<Future<List<Student>>> futures = new ArrayList<>();

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < NUM_THREADS; i++) {
            int startLine = (i * chunkSize) + 1;
            int endLine = (i == NUM_THREADS - 1) ? totalLines : (i + 1) * chunkSize;

            FileChunkProcessor task = new FileChunkProcessor(FILE_PATH, startLine, endLine, i + 1);
            futures.add(executor.submit(task));
        }

        List<Student> allStudents = new ArrayList<>();
        for (Future<List<Student>> future : futures) {
            allStudents.addAll(future.get());
        }

        long elapsed = System.currentTimeMillis() - startTime;
        executor.shutdown();

        System.out.println("All threads done. Time: " + elapsed + "ms");

        StatisticsService stats = new StatisticsService();
        stats.printStatistics(allStudents);
    }
}
