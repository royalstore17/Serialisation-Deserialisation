package com.company.test;

import com.company.jsonlib.JsonTool;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Classe de test console pour la librairie JsonTool.
 * Objectif
 * Permettre à l'utilisateur de tester :
 *     Sérialisation (Objet → JSON)
 *     Désérialisation (JSON → Objet)
 * Ici, on teste deux DTO :
 *   StudentDTO (avec une liste de CoursDTO)
 *   ProgramDTO (avec un tableau de CoursDTO)
 */
public class MainClass {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        JsonTool jsonTool = new JsonTool();

        int choix;

        // Boucle principale du menu
        do {
            System.out.println("\n==============================");
            System.out.println("      MENU PRINCIPAL");
            System.out.println("==============================");
            System.out.println("1. Sérialisation (Objet -> JSON)");
            System.out.println("2. Désérialisation (JSON -> Objet)");
            System.out.println("0. Quitter");
            System.out.print("Votre choix : ");

            // Validation pour éviter crash si l'utilisateur tape une lettre
            while (!scanner.hasNextInt()) {
                System.out.print("Veuillez entrer un nombre : ");
                scanner.nextLine();
            }
            choix = scanner.nextInt();
            scanner.nextLine(); // consomme le \n

            switch (choix) {
                case 1:
                    serialisationMenu(scanner, jsonTool);
                    break;

                case 2:
                    deserialisationMenu(scanner, jsonTool);
                    break;

                case 0:
                    System.out.println("Fin du programme.");
                    break;

                default:
                    System.out.println("Choix invalide.");
            }

        } while (choix != 0);

        scanner.close();
    }

    /**
     * Sous-menu de sérialisation
     */
    private static void serialisationMenu(Scanner scanner, JsonTool jsonTool) {

        System.out.println("\n--- SÉRIALISATION ---");
        System.out.println("1. Sérialiser StudentDTO");
        System.out.println("2. Sérialiser ProgramDTO");
        System.out.print("Votre choix : ");

        int choix;
        while (!scanner.hasNextInt()) {
            System.out.print("Veuillez entrer un nombre : ");
            scanner.nextLine();
        }
        choix = scanner.nextInt();
        scanner.nextLine();

        switch (choix) {
            case 1:
                serialiserStudent(scanner, jsonTool);
                break;

            case 2:
                serialiserProgram(scanner, jsonTool);
                break;

            default:
                System.out.println("Choix invalide.");
        }
    }

    /**
     * Sérialisation d'un StudentDTO (saisie utilisateur).
     */
    private static void serialiserStudent(Scanner scanner, JsonTool jsonTool) {

        System.out.println("\n--- Entrez les informations concernant l'étudiant ---");

        System.out.print("ID : ");
        int id = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Prénom : ");
        String firstName = scanner.nextLine();

        System.out.print("Nom : ");
        String lastName = scanner.nextLine();

        System.out.print("Âge : ");
        int age = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Genre : ");
        String gender = scanner.nextLine();

        // Saisie des cours (List<CoursDTO>)
        List<CoursDTO> coursList = new ArrayList<>();
        System.out.println("\n--- Entrez les informations concernant les cours ---");

        System.out.print("Nombre de cours : ");
        int nbCours = scanner.nextInt();
        scanner.nextLine();

        for (int i = 0; i < nbCours; i++) {
            System.out.println("\nCours " + (i + 1));

            System.out.print("Code : ");
            String code = scanner.nextLine();

            System.out.print("Nom : ");
            String name = scanner.nextLine();

            System.out.print("Description : ");
            String description = scanner.nextLine();

            System.out.print("Max étudiants : ");
            int max = scanner.nextInt();
            scanner.nextLine();

            coursList.add(new CoursDTO(code, name, description, max));
        }

        // Création de l'objet StudentDTO
        StudentDTO student = new StudentDTO(
                id, firstName, lastName, age, gender, coursList
        );

        // Sérialisation avec JsonTool
        String json = jsonTool.toJson(student);

        // Affichage JSON compact + pretty
        System.out.println("\n--- JSON Généré (une seule ligne) ---");
        System.out.println(json);

        System.out.println("\n--- JSON Généré (plusieurs lignes) ---");
        System.out.println(affichage(json));
    }

    /**
     * Sérialisation d'un ProgramDTO (saisi utilisateur).
     * ProgramDTO contient un tableau de CoursDTO[] → test pour "COLLECTION".
     */
    private static void serialiserProgram(Scanner scanner, JsonTool jsonTool) {

        System.out.println("\n--- Entrez les informations concernant le programme ---");

        System.out.print("Nom du programme : ");
        String name = scanner.nextLine();

        System.out.print("Code du programme : ");
        String code = scanner.nextLine();

        System.out.print("Domaine (entier) : ");
        int domain = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Limité ? (true/false) : ");
        boolean limited = Boolean.parseBoolean(scanner.nextLine().trim());

        System.out.print("Nombre de cours dans la composition : ");
        int nb = scanner.nextInt();
        scanner.nextLine();

        CoursDTO[] composition = new CoursDTO[nb];
        for (int i = 0; i < nb; i++) {
            System.out.println("\nCours " + (i + 1));

            System.out.print("Code : ");
            String cCode = scanner.nextLine();

            System.out.print("Nom : ");
            String cName = scanner.nextLine();

            System.out.print("Description : ");
            String cDesc = scanner.nextLine();

            System.out.print("Max étudiants : ");
            int max = scanner.nextInt();
            scanner.nextLine();

            composition[i] = new CoursDTO(cCode, cName, cDesc, max);
        }

        // Création ProgramDTO
        ProgramDTO program = new ProgramDTO(name, code, domain, limited, composition);

        // Sérialisation
        String json = jsonTool.toJson(program);

        System.out.println("\n--- JSON Généré (une seule ligne) ---");
        System.out.println(json);

        System.out.println("\n--- JSON Généré (plusieurs lignes) ---");
        System.out.println(affichage(json));
    }

    /**
     * Sous-menu de désérialisation :
     * Propose à l'utilisateur quel type de DTO reconstruire
     */
    private static void deserialisationMenu(Scanner scanner, JsonTool jsonTool) {

        System.out.println("\n--- DÉSÉRIALISATION ---");
        System.out.println("1. Désérialiser StudentDTO");
        System.out.println("2. Désérialiser ProgramDTO");
        System.out.print("Votre choix : ");

        int choix;
        while (!scanner.hasNextInt()) {
            System.out.print("Veuillez entrer un nombre : ");
            scanner.nextLine();
        }
        choix = scanner.nextInt();
        scanner.nextLine();

        System.out.println("\nSaisissez ou collez le JSON (sur une seule ligne) :");
        String json = scanner.nextLine();

        try {
            if (choix == 1) {

                Class<StudentDTO> student = jsonTool.toDTO(json, StudentDTO.class);
                System.out.println("\n---  StudentDTO reconstruit ---");
                System.out.println(student);

            } else if (choix == 2) {

                Class<ProgramDTO> program = jsonTool.toDTO(json, ProgramDTO.class);
                System.out.println("\n--- ProgramDTO reconstruit ---");
                System.out.println(program);

            } else {
                System.out.println("Choix invalide.");
            }

        } catch (Exception e) {
            System.out.println("Erreur lors de la désérialisation.");
            System.out.println(e.getMessage());
        }
    }

    /**
     * Affiche un JSON sur plusieurs lignes avec indentation.
     */
    private static String affichage(String json) {
        StringBuilder out = new StringBuilder();
        int indent = 0;
        boolean inString = false;

        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);

            if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) {
                inString = !inString;
            }

            if (!inString) {
                if (c == '{' || c == '[') {
                    out.append(c).append('\n');
                    indent++;
                    indent(out, indent);
                    continue;
                }
                if (c == '}' || c == ']') {
                    out.append('\n');
                    indent--;
                    indent(out, indent);
                    out.append(c);
                    continue;
                }
                if (c == ',') {
                    out.append(c).append('\n');
                    indent(out, indent);
                    continue;
                }
            }

            out.append(c);
        }
        return out.toString();
    }

    /** Ajoute 2 espaces par niveau d'indentation */
    private static void indent(StringBuilder sb, int level) {
        for (int i = 0; i < level; i++) {
            sb.append("  ");
        }
    }
}
