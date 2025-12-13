package com.company.jsonlib.fields;

import com.company.jsonlib.instrospectors.SerialisationIntrospector;

import java.lang.reflect.Field;

/**
 * FieldInfo spécialisé pour les champs de type OBJET (DTO imbriqué).
 */
public class ObjectTypeFieldInfo extends FieldInfo {

    /**
     * Constructeur :
     * Reçoit le champ Java représentant un objet DTO
     * et le transmet à la classe mère FieldInfo.
     */
    public ObjectTypeFieldInfo(Field field) {
        super(field);
    }

    /**
     * Remplit le champ objet lors de la désérialisation.
     * On assigne directement l'objet reconstruit au champ.
     */
    @Override
    public void fillField(Object instance, Object value) {
        try {
            getField().set(instance, value);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(
                    "Impossible de remplir le champ: " + getField().getName(),
                    e
            );
        }
    }

    /**
     * Sérialise le champ objet en JSON.
     */
    @Override
    public String toJson(Object instance) {
        if (isIgnored()) return null;

        // Lecture de la valeur du champ (objet DTO)
        Object value = readValue(instance);

        // Cas null => JSON null
        if (value == null) {
            return "\"" + getJsonName() + "\":null";
        }

        // Sérialisation récursive du DTO imbriqué
        SerialisationIntrospector imbrique = new SerialisationIntrospector(value);
        String nestedJson = imbrique.toJson(value);

        // Construction de la paire clé/valeur JSON
        return "\"" + getJsonName() + "\":" + nestedJson;
    }
}
