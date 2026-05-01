package com.parallel.batch.model;

public class StudentCsvDto {
    private String id;
    private String name;
    private String grade;
    private String subject;
    private String email;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return "StudentCsvDto{id=" + id + ", name='" + name + "', grade='" + grade + "'}";
    }
}
