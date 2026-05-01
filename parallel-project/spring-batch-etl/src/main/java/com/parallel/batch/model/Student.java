package com.parallel.batch.model;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id")
    private Integer studentId;

    private String name;
    private Double grade;
    private String subject;
    private String email;

    @Column(name = "grade_category")
    private String gradeCategory;

    private String status;

    public Student() {}

    public Student(Integer studentId, String name, Double grade, String subject, String email) {
        this.studentId = studentId;
        this.name = name;
        this.grade = grade;
        this.subject = subject;
        this.email = email;
        this.status = "VALID";
    }

    public Long getId() { return id; }
    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Double getGrade() { return grade; }
    public void setGrade(Double grade) { this.grade = grade; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getGradeCategory() { return gradeCategory; }
    public void setGradeCategory(String gradeCategory) { this.gradeCategory = gradeCategory; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Student{id=" + studentId + ", name='" + name + "', grade=" + grade + ", category='" + gradeCategory + "'}";
    }
}
