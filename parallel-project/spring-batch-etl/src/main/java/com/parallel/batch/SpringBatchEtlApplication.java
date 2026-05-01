package com.parallel.batch;

import com.parallel.batch.service.ReportService;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SpringBatchEtlApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringBatchEtlApplication.class, args);
    }

    @Bean
    public CommandLineRunner run(JobLauncher jobLauncher, Job etlJob, ReportService reportService) {
        return args -> {
            System.out.println("Starting ETL Job...");

            JobParameters params = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())
                    .toJobParameters();

            var execution = jobLauncher.run(etlJob, params);

            System.out.println("Job finished with status: " + execution.getStatus());

            reportService.printFinalReport();
        };
    }
}
