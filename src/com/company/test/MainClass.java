package com.company.test;

import com.company.jsonlib.JsonTool;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MainClass {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        JsonTool jsonTool = new JsonTool();

        int choix;

        do {
            System.out.println("\n==============================");
            System.out.println("      MENU PRINCIPAL");
            System.out.println("==============================");
            System.out.println("1. Sérialisation (Objet -> JSON)");
            System.out.println("2. Désérialisation (JSON -> Objet)");
            System.out.println("0. Quitter");
            System.out.print("Votre choix : ");

            while (!scanner.hasNextInt()) {
                System.out.print("Veuillez entrer un nombre : ");
                scanner.nextLine();
            }
            choix = scanner.nextInt();
            scanner.nextLine();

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

        System.out.println("\n--- Sérialisation ---");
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

        // Cours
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

        StudentDTO student = new StudentDTO(
                id,
                firstName,
                lastName,
                age,
                gender,
                coursList
        );

        String json = jsonTool.toJson(student);

        System.out.println("\n--- JSON Généré (une seule ligne) ---");
        System.out.println(json);

        System.out.println("\n--- JSON Généré ( plusieurs lignes) ---");
        System.out.println(prettyPrint(json));
    }

    private static void deserialisationMenu(Scanner scanner, JsonTool jsonTool) {

        System.out.println("\n--- Désérialisation StudentDTO ---");
        System.out.println("Saisissez ou collez le JSON (sur une seule ligne) :");

        String json = scanner.nextLine();

        try {
            Class<StudentDTO> student = jsonTool.toDTO(json, StudentDTO.class);

            System.out.println("\n--- Désérialisation effectuée ---");
            System.out.println(student);

        } catch (Exception e) {
            System.out.println("Erreur lors de la désérialisation.");
            System.out.println(e.getMessage());
        }
    }

    private static String prettyPrint(String json) {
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
