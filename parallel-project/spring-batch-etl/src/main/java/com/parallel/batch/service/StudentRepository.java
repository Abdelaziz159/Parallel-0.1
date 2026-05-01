package com.parallel.batch.service;

import com.parallel.batch.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findBySubject(String subject);

    List<Student> findByGradeCategory(String gradeCategory);

    @Query("SELECT s FROM Student s WHERE s.grade >= 60 ORDER BY s.grade DESC")
    List<Student> findPassedStudents();

    @Query("SELECT s FROM Student s WHERE s.grade < 60 ORDER BY s.grade ASC")
    List<Student> findFailedStudents();

    @Query("SELECT s.subject, AVG(s.grade) FROM Student s GROUP BY s.subject")
    List<Object[]> findAverageGradeBySubject();

    @Query("SELECT s.gradeCategory, COUNT(s) FROM Student s GROUP BY s.gradeCategory")
    List<Object[]> countByGradeCategory();
}
