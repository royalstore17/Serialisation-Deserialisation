package com.company.test;

/**
 * DTO représentant un cours.
 */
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

    /**
     * Méthode utilitaire pour l'affichage en console.
     * Utilisée uniquement pour les tests et le débogage
     */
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
