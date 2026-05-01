package com.parallel.multithreading.model;

public class Student {
    private int id;
    private String name;
    private double grade;
    private String subject;

    public Student(int id, String name, double grade, String subject) {
        this.id = id;
        this.name = name;
        this.grade = grade;
        this.subject = subject;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getGrade() { return grade; }
    public String getSubject() { return subject; }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "', grade=" + grade + ", subject='" + subject + "'}";
    }
}
