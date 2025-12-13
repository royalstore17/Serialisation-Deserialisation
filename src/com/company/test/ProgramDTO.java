package com.company.test;

import java.util.Arrays;

public class ProgramDTO {

    private String name;
    private String code;
    private int domain;
    private boolean limited;
    private CoursDTO[] composition;

    public ProgramDTO() {}

    public ProgramDTO(String name, String code, int domain, boolean limited, CoursDTO[] composition) {
        this.name = name;
        this.code = code;
        this.domain = domain;
        this.limited = limited;
        this.composition = composition;
    }

    @Override
    public String toString() {
        return "ProgramDTO{" +
                "name='" + name + '\'' +
                ", code='" + code + '\'' +
                ", domain=" + domain +
                ", limited=" + limited +
                ", composition=" + Arrays.toString(composition) +
                '}';
    }
}
