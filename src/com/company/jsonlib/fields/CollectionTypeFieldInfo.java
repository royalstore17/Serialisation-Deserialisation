package com.company.jsonlib.fields;

import com.company.jsonlib.instrospectors.SerialisationIntrospector;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Iterator;

/**
 * FieldInfo spécialisé pour les champs de type "collection" :
 * Rôle :
 *    lire la valeur du champ dans un objet (instance)
 *    transformer cette valeur en JSON sous forme de tableau JSON :
 */
public class CollectionTypeFieldInfo extends FieldInfo {

    /**
     * Constructeur : reçoit le champ Java (Field) et le transmet à la classe mère.
     */
    public CollectionTypeFieldInfo(Field field) {
        super(field);
    }

    /**
     * Remplit le champ de l'objet instance avec la valeur fournie.
     */
    @Override
    public void fillField(Object instance, Object value) {
        try {
            getField().set(instance, value);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Impossible de remplir le champ: " + getField().getName(), e);
        }
    }

    /**
     * - Si le champ est ignoré (@Ignore), on retourne null (le champ ne doit pas apparaître dans le JSON final).
     * - Si la valeur est null, on produit "nom" : null.
     * - Sinon, on construit le tableau JSON.
     */
    @Override
    public String toJson(Object instance) {
        if (isIgnored()) return null;

        //Récupère la valeur du champ dans l'objet "instance"
        Object value = readValue(instance);

        // Si null => on écrit "nom":null
        if (value == null) {
            return "\"" + getJsonName() + "\":null";
        }

        // Convertit le tableau/collection en JSON (ex: [1,2,3] ou [{"a":1}, ...])
        String arrJson = serialiseArrayOrCollection(value);

        // Retourne la paire clé/valeur JSON
        return "\"" + getJsonName() + "\":" + arrJson;
    }

    /**
     * Sérialise une valeur
     * Retour : un JSON array : [ ...]
     */
    private String serialiseArrayOrCollection(Object value) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");

        boolean first = true;

        // Cas 1 : tableau Java
        if (value.getClass().isArray()) {
            int tab = Array.getLength(value);

            for (int i = 0; i < tab; i++) {
                Object element = Array.get(value, i);

                if (!first) sb.append(",");
                first = false;

                // Chaque élément est sérialisé individuellement
                sb.append(serialiseElement(element));
            }
        }
        // Cas 2 : collection Java
        else if (value instanceof Collection<?>) {
            Iterator<?> it = ((Collection<?>) value).iterator();

            while (it.hasNext()) {
                Object elem = it.next();

                if (!first) sb.append(",");
                first = false;

                sb.append(serialiseElement(elem));
            }
        }
        else {
            sb.append(serialiseElement(value));
        }

        sb.append("]");
        return sb.toString();
    }

    /**
     * Sérialise un élément qui se trouve dans une collection/array.
     */
    private String serialiseElement(Object elem) {
        if (elem == null) return "null";

        Class<?> t = elem.getClass();

        // String
        if (t == String.class) {
            return "\"" + escape(elem.toString()) + "\"";
        }

        // Types simples
        if (t.isPrimitive() || Number.class.isAssignableFrom(t) || t == Boolean.class || t == Character.class) {

            if (elem instanceof Character) return "\"" + escape(elem.toString()) + "\"";
            return elem.toString();
        }

        // Sous-collection / sous-tableau imbriqué
        if (t.isArray() || (elem instanceof Collection<?>)) {
            return serialiseArrayOrCollection(elem);
        }

        // Objet DTO
        SerialisationIntrospector imbrique = new SerialisationIntrospector(elem);
        return imbrique.toJson(elem);
    }

    /**
     * Échappe les caractères spéciaux pour éviter de casser le JSON.
     * Exemple : " → \", \ → \\.
     */
    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
