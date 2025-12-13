package com.company.test;

public class ProgramDTO {
    private String name;
    private String code;
    private int domain;
    private boolean limited;
    private CoursDTO[] composition;

    // ✅ obligatoire pour la désérialisation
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
        StringBuilder sb = new StringBuilder("ProgramDTO{");
        sb.append("name='").append(name).append('\'');
        sb.append(", code='").append(code).append('\'');
        sb.append(", domain=").append(domain);
        sb.append(", limited=").append(limited);
        sb.append(", composition=");
        if (composition == null) sb.append("null");
        else {
            sb.append("[");
            for (int i = 0; i < composition.length; i++) {
                if (i > 0) sb.append(", ");
                sb.append(composition[i]);
            }
            sb.append("]");
        }
        sb.append("}");
        return sb.toString();
    }
}
