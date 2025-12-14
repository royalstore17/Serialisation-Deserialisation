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
 *      toDTO (String json, Class<T> toType) : désérialisation JSON → DTO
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

        SerialisationIntrospector intro;
        if (cached instanceof SerialisationIntrospector) {
            intro = (SerialisationIntrospector) cached;
        } else {
            intro = new SerialisationIntrospector(o);
            introspectorHashMap.put(type, intro);
        }

        return intro.toJson(o);
    }

    /**
     * Désérialise un JSON en objet DTO.
     */
    public <T> T toDTO(String jsonString, Class<T> toType) {

        if (jsonString == null) return null;
        jsonString = jsonString.trim();
        if (jsonString.isEmpty() || jsonString.equals("null")) return null;

        // Validation simple : vérifier qu'il y a des "tokens"
        StringTokenizer tokenizer = new StringTokenizer(jsonString, " ;,:{}[]");
        if (!tokenizer.hasMoreTokens()) return null;

        Introspector cached = introspectorHashMap.get(toType);
        DeserialisationIntrospector intro;

        try {
            // Création d’une instance uniquement pour donner le type à l’introspecteur
            T instance = toType.getDeclaredConstructor().newInstance();

            // On récupère / crée l’introspecteur de désérialisation
            if (cached instanceof DeserialisationIntrospector) {
                intro = (DeserialisationIntrospector) cached;
            } else {
                intro = new DeserialisationIntrospector(instance);
                introspectorHashMap.put(toType, intro);
            }

            // IMPORTANT : ici, on doit retourner l'objet reconstruit, pas la Class
            return intro.toDTO(jsonString, toType);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Impossible de créer une instance de " + toType.getSimpleName()
                            + " (constructeur vide requis).",
                    e
            );
        }
    }
}
