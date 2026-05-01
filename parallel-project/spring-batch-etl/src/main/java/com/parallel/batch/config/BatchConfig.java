package com.parallel.batch.config;

import com.parallel.batch.model.Student;
import com.parallel.batch.model.StudentCsvDto;
import com.parallel.batch.processor.StudentProcessor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
public class BatchConfig {

    @Bean
    public FlatFileItemReader<StudentCsvDto> csvReader() {
        return new FlatFileItemReaderBuilder<StudentCsvDto>()
                .name("studentCsvReader")
                .resource(new ClassPathResource("students-input.csv"))
                .linesToSkip(1)
                .delimited()
                .names("id", "name", "grade", "subject", "email")
                .fieldSetMapper(new BeanWrapperFieldSetMapper<>() {{
                    setTargetType(StudentCsvDto.class);
                }})
                .build();
    }

    @Bean
    public JdbcBatchItemWriter<Student> databaseWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Student>()
                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
                .sql("INSERT INTO students (student_id, name, grade, subject, email, grade_category, status) " +
                     "VALUES (:studentId, :name, :grade, :subject, :email, :gradeCategory, :status)")
                .dataSource(dataSource)
                .build();
    }

    @Bean
    public TaskExecutor taskExecutor() {
        SimpleAsyncTaskExecutor executor = new SimpleAsyncTaskExecutor("batch-");
        executor.setConcurrencyLimit(4);
        return executor;
    }

    @Bean
    public Step etlStep(JobRepository jobRepository,
                        PlatformTransactionManager transactionManager,
                        FlatFileItemReader<StudentCsvDto> csvReader,
                        StudentProcessor studentProcessor,
                        JdbcBatchItemWriter<Student> databaseWriter) {

        return new StepBuilder("etlStep", jobRepository)
                .<StudentCsvDto, Student>chunk(5, transactionManager)
                .reader(csvReader)
                .processor(studentProcessor)
                .writer(databaseWriter)
                .taskExecutor(taskExecutor())
                .faultTolerant()
                .skip(Exception.class)
                .skipLimit(10)
                .build();
    }

    @Bean
    public Job etlJob(JobRepository jobRepository, Step etlStep) {
        return new JobBuilder("studentEtlJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .flow(etlStep)
                .end()
                .build();
    }
}
