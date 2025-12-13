package com.company.jsonlib;

import com.company.jsonlib.instrospectors.DeserialisationIntrospector;
import com.company.jsonlib.instrospectors.Introspector;
import com.company.jsonlib.instrospectors.SerialisationIntrospector;

import java.util.HashMap;
import java.util.StringTokenizer;

/**
 * Rôle
 *   Point d’entrée de la librairie JSON
 *   Expose les méthodes :
 *      toJson (Object o) : sérialisation DTO → String JSON
 *      toDTO (String jsonString, Class<T> toType) : désérialisation JSON → DTO
 */
public class JsonTool {

    private HashMap<Class<?>, Introspector> introspectorHashMap;

    /** Initialise le cache. */
    public JsonTool() {
        introspectorHashMap = new HashMap<>();
    }

    /**
     * Sérialise un objet en JSON.
     */
    public String toJson(Object o) {
        if (o == null) return "null";

        Class<?> type = o.getClass();
        Introspector cached = introspectorHashMap.get(type);

        // On veut un introspecteur de sérialisation
        SerialisationIntrospector intro;
        if (cached instanceof SerialisationIntrospector) {
            intro = (SerialisationIntrospector) cached;
        } else {
            intro = new SerialisationIntrospector(o);
            introspectorHashMap.put(type, intro);
        }

        return intro.toJson(o);
    }

    public <T> Class<T> toDTO(String json, Class<T> toType) {

        if (json == null) return null;
        json = json.trim();
        if (json.isEmpty() || json.equals("null")) return null;

        // Validation simple : présence de tokens
        StringTokenizer tokenizer = new StringTokenizer(json, " ;,:{}[]");
        if (!tokenizer.hasMoreTokens()) return null;

        Introspector cached = introspectorHashMap.get(toType);
        DeserialisationIntrospector intro;

        try {
            // Création d’une instance vide (OBLIGATOIRE pour la réflexion)
            T instance = toType.getDeclaredConstructor().newInstance();

            // Récupération ou création de l’introspecteur
            if (cached instanceof DeserialisationIntrospector) {
                intro = (DeserialisationIntrospector) cached;
            } else {
                intro = new DeserialisationIntrospector(instance);
                introspectorHashMap.put(toType, intro);
            }

            //  Désérialisation réelle
            T reconstructed = intro.toDTO(json, toType);

            // Affichage pour validation (sans retourner l'objet)
            System.out.println("\n--- Objet reconstruit par désérialisation ---");
            System.out.println(reconstructed);

            // Signature respectée : on retourne UNIQUEMENT la classe
            return toType;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Impossible de créer une instance de " + toType.getSimpleName()
                            + " (constructeur vide requis).",
                    e
            );
        }
    }

}
