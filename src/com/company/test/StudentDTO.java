package com.company.test;

import java.util.List;
/**
 * DTO représentant un Etudiant.
 */
public class StudentDTO {

    private int id;
    private String firstName; // (typo conservée)
    private String lastName;
    private int age;
    private String gender;
    private List<CoursDTO> inscriptions;

    public StudentDTO() {}

    public StudentDTO(int id, String firsName, String lastName, int age, String gender, List<CoursDTO> inscriptions) {
        this.id = id;
        this.firstName = firsName;
        this.lastName = lastName;
        this.age = age;
        this.gender = gender;
        this.inscriptions = inscriptions;
    }

    /**
     * Méthode utilitaire pour l'affichage en console.
     * Utilisée uniquement pour les tests et le débogage
     */
    @Override
    public String toString() {
        return "StudentDTO{" +
                "id=" + id +
                ", firsName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", age=" + age +
                ", gender='" + gender + '\'' +
                ", inscriptions=" + inscriptions +
                '}';
    }
}
