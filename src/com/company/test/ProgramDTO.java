package com.company.test;

/**
 * DTO représentant un Program.
 */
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

    /**
     * Affichage lisible en console (multi-lignes)
     * Utilisé UNIQUEMENT pour les tests / débogage
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("ProgramDTO {\n");
        sb.append("  name       : ").append(name).append('\n');
        sb.append("  code       : ").append(code).append('\n');
        sb.append("  domain     : ").append(domain).append('\n');
        sb.append("  limited    : ").append(limited).append('\n');
        sb.append("  composition:\n");

        if (composition == null || composition.length == 0) {
            sb.append("    (aucun cours)\n");
        } else {
            for (int i = 0; i < composition.length; i++) {
                sb.append("    - ").append(composition[i]).append('\n');
            }
        }

        sb.append("}");
        return sb.toString();
    }
}
