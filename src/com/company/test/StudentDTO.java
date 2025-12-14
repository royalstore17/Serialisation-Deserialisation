package com.company.test;

import java.util.List;

/**
 * DTO représentant un Etudiant.
 */
public class StudentDTO {

    private int id;
    private String firstName;
    private String lastName;
    private int age;
    private String gender;
    private List<CoursDTO> inscriptions;

    public StudentDTO() {}

    public StudentDTO(int id, String firstName, String lastName, int age, String gender, List<CoursDTO> inscriptions) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.gender = gender;
        this.inscriptions = inscriptions;
    }

    /**
     * Affichage lisible en console (multi-lignes)
     * Utilisé UNIQUEMENT pour les tests / débogage
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("StudentDTO{\n");
        sb.append("  id=").append(id).append("\n");
        sb.append("  firstName='").append(firstName).append("'\n");
        sb.append("  lastName='").append(lastName).append("'\n");
        sb.append("  age=").append(age).append("\n");
        sb.append("  gender='").append(gender).append("'\n");
        sb.append("  inscriptions=[\n");

        if (inscriptions != null) {
            for (CoursDTO c : inscriptions) {
                sb.append("    ").append(c).append("\n");
            }
        }

        sb.append("  ]\n");
        sb.append("}");

        return sb.toString();
    }

}
