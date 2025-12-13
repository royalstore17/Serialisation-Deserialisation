package com.company.test;

public class CoursDTO {

    private String code;
    private String name;
    private String description;
    private int maxStudents;

    public CoursDTO() {}

    public CoursDTO(String code, String name, String description, int maxStudents) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.maxStudents = maxStudents;
    }

    @Override
    public String toString() {
        return "CoursDTO{" +
                "code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", maxStudents=" + maxStudents +
                '}';
    }
}
