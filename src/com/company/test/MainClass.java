package com.company.test;

import com.company.jsonlib.JsonTool;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Classe de test console pour la librairie JsonTool.
 * Objectif :
 *  - Sérialisation (Objet → JSON)
 *  - Désérialisation (JSON → Objet)
 * DTO testés :
 *  - StudentDTO (avec List<CoursDTO>)
 *  - ProgramDTO (avec CoursDTO[])
 */
public class MainClass {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        JsonTool jsonTool = new JsonTool();

        int choix;
        do {
            System.out.println("\n==============================");
            System.out.println("          MENU PRINCIPAL");
            System.out.println("==============================");
            System.out.println("1. Sérialisation (Objet -> JSON)");
            System.out.println("2. Désérialisation (JSON -> Objet)");
            System.out.println("0. Quitter");

            choix = readInt(scanner, "Votre choix : ");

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


    private static void serialisationMenu(Scanner scanner, JsonTool jsonTool) {

        System.out.println("\n--- SÉRIALISATION ---");
        System.out.println("1. Sérialiser StudentDTO");
        System.out.println("2. Sérialiser ProgramDTO");

        int choix = readInt(scanner, "Votre choix : ");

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

    private static void deserialisationMenu(Scanner scanner, JsonTool jsonTool) {

        System.out.println("\n--- DÉSÉRIALISATION ---");
        System.out.println("1. Désérialiser StudentDTO");
        System.out.println("2. Désérialiser ProgramDTO");

        int choix = readInt(scanner, "Votre choix : ");

        System.out.println("\nCollez / saisissez le JSON.");
        System.out.println("Astuce : apres avoir saisi ou collé le json appuyez sur ENTRÉE pour un retour a la ligne puis valider.\n");

        String json = readMultilineJson(scanner);

        try {
            if (choix == 1) {
                StudentDTO student = jsonTool.toDTO(json, StudentDTO.class);
                System.out.println("\n--- Objet StudentDTO reconstruit ---");
                System.out.println(student);

            } else if (choix == 2) {
                ProgramDTO program = jsonTool.toDTO(json, ProgramDTO.class);
                System.out.println("\n--- Objet ProgramDTO reconstruit ---");
                System.out.println(program);

            } else {
                System.out.println("Choix invalide.");
            }

        } catch (Exception e) {
            System.out.println("Erreur lors de la désérialisation.");
            System.out.println(e.getMessage());
        }
    }


    private static void serialiserStudent(Scanner scanner, JsonTool jsonTool) {

        System.out.println("\n--- Entrez les informations concernant l'étudiant ---");

        int id = readInt(scanner, "ID : ");
        String firstName = readLine(scanner, "Prénom : ");
        String lastName = readLine(scanner, "Nom : ");
        int age = readInt(scanner, "Âge : ");
        String gender = readLine(scanner, "Genre : ");

        // Liste de cours
        System.out.println("\n--- Entrez les informations concernant les cours ---");
        int nbCours = readInt(scanner, "Nombre de cours : ");

        List<CoursDTO> coursList = new ArrayList<>();
        for (int i = 0; i < nbCours; i++) {
            System.out.println("\nCours " + (i + 1));
            String code = readLine(scanner, "Code : ");
            String name = readLine(scanner, "Nom : ");
            String description = readLine(scanner, "Description : ");
            int max = readInt(scanner, "Max étudiants : ");

            coursList.add(new CoursDTO(code, name, description, max));
        }

        StudentDTO student = new StudentDTO(id, firstName, lastName, age, gender, coursList);

        String json = jsonTool.toJson(student);

        System.out.println("\n--- JSON Généré (une seule ligne) ---");
        System.out.println(json);

        System.out.println("\n--- JSON Généré (plusieurs lignes) ---");
        System.out.println(affichage(json));
    }


    private static void serialiserProgram(Scanner scanner, JsonTool jsonTool) {

        System.out.println("\n--- Entrez les informations concernant le programme ---");

        String name = readLine(scanner, "Nom du programme : ");
        String code = readLine(scanner, "Code du programme : ");
        int domain = readInt(scanner, "Domaine (entier) : ");
        boolean limited = readBoolean(scanner, "Limité ? (true/false) : ");

        int nb = readInt(scanner, "Nombre de cours dans la composition : ");

        CoursDTO[] composition = new CoursDTO[nb];
        for (int i = 0; i < nb; i++) {
            System.out.println("\nCours " + (i + 1));
            String cCode = readLine(scanner, "Code : ");
            String cName = readLine(scanner, "Nom : ");
            String cDesc = readLine(scanner, "Description : ");
            int max = readInt(scanner, "Max étudiants : ");

            composition[i] = new CoursDTO(cCode, cName, cDesc, max);
        }

        ProgramDTO program = new ProgramDTO(name, code, domain, limited, composition);

        String json = jsonTool.toJson(program);

        System.out.println("\n--- JSON Généré (une seule ligne) ---");
        System.out.println(json);

        System.out.println("\n--- JSON Généré (plusieurs lignes) ---");
        System.out.println(affichage(json));
    }


    private static int readInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Veuillez entrer un nombre : ");
            scanner.nextLine();
        }
        int v = scanner.nextInt();
        scanner.nextLine();
        return v;
    }

    private static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private static boolean readBoolean(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim().toLowerCase();
            if (s.equals("true") || s.equals("t") || s.equals("1") || s.equals("oui") || s.equals("y")) return true;
            if (s.equals("false") || s.equals("f") || s.equals("0") || s.equals("non") || s.equals("n")) return false;
            System.out.println("Valeur invalide. Entrez true/false.");
        }
    }

    /**
     * Permet de coller un JSON sur UNE ou PLUSIEURS lignes.
     * L'utilisateur termine en entrant une ligne vide.
     */
    private static String readMultilineJson(Scanner scanner) {
        StringBuilder sb = new StringBuilder();
        while (true) {
            String line = scanner.nextLine();
            if (line.trim().isEmpty()) break;
            sb.append(line.trim());
        }
        return sb.toString();
    }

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

    private static void indent(StringBuilder sb, int level) {
        for (int i = 0; i < level; i++) {
            sb.append("  ");
        }
    }
}
