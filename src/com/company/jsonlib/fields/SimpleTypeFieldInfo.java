package com.company.jsonlib.fields;

import java.lang.reflect.Field;

/**
 * FieldInfo spécialisé pour les champs de TYPE SIMPLE.
 * Rôle :
 *   convertir un champ simple Java en valeur JSON
 * convertir une valeur JSON brute vers le type Java attendu (désérialisation)
 */
public class SimpleTypeFieldInfo extends FieldInfo {

    private SimpleTypeFieldInfo(Field field) {
        super(field);
    }

    /**
     * Utilisée par les introspecteurs pour encapsuler un champ simple.
     */
    public static SimpleTypeFieldInfo of(Field field) {
        return new SimpleTypeFieldInfo(field);
    }

    /**
     * Remplit le champ de l'objet lors de la désérialisation.
     */
    @Override
    public void fillField(Object instance, Object value) {
        try {
            Field f = getField();
            Class<?> targetType = f.getType();

            // Conversion vers le type attendu
            Object converted = convert(value, targetType);

            // Affectation au champ
            f.set(instance, converted);

        } catch (IllegalAccessException e) {
            throw new RuntimeException(
                    "Impossible de remplir le champ: " + getField().getName(),
                    e
            );
        }
    }

    /**
     * Sérialise le champ simple en JSON.
     * Format produit :
     *   "nomChamp":valeur
     */
    @Override
    public String toJson(Object instance) {
        if (isIgnored()) return null;

        Object value = readValue(instance);

        // Champ null => JSON null
        if (value == null) {
            return "\"" + getJsonName() + "\":null";
        }

        return "\"" + getJsonName() + "\":" + toJsonValue(value);
    }

    /**
     * Convertit une valeur Java simple en représentation JSON.
     */
    private String toJsonValue(Object value) {
        if (value == null) return "null";

        // String => "texte"
        if (value instanceof String) {
            return "\"" + escape((String) value) + "\"";
        }

        // char => "a"
        if (value instanceof Character) {
            return "\"" + escape(value.toString()) + "\"";
        }

        // boolean / number => true, 42, 3.14
        if (value instanceof Boolean || value instanceof Number) {
            return value.toString();
        }

        // fallback (sécurité)
        return "\"" + escape(value.toString()) + "\"";
    }

    /**
     * Convertit une valeur brute (issue du JSON) vers le type Java cible.
     * Cette méthode est essentielle pour la désérialisation.
     */
    private Object convert(Object value, Class<?> targetType) {

        // Cas valeur null
        if (value == null) {

            // Les types primitifs ne peuvent pas être null
            if (targetType.isPrimitive()) {
                if (targetType == boolean.class)
                    return false;
                if (targetType == char.class)
                    return '\0';
                if (targetType == byte.class)
                    return (byte) 0;
                if (targetType == short.class)
                    return (short) 0;
                if (targetType == int.class)
                    return 0;
                if (targetType == long.class)
                    return 0L;
                if (targetType == float.class)
                    return 0f;
                if (targetType == double.class)
                    return 0d;
            }
            return null;
        }


        if (targetType.isInstance(value)) return value;

        // Conversion vers String
        if (targetType == String.class) return value.toString();


        if (targetType == boolean.class || targetType == Boolean.class) {
            if (value instanceof Boolean) return value;
            return Boolean.parseBoolean(value.toString());
        }

        if (targetType == char.class || targetType == Character.class) {
            String s = value.toString();
            return s.isEmpty() ? '\0' : s.charAt(0);
        }

        if (value instanceof Number) {
            Number n = (Number) value;

            if (targetType == byte.class || targetType == Byte.class)
                return n.byteValue();
            if (targetType == short.class || targetType == Short.class)
                return n.shortValue();
            if (targetType == int.class || targetType == Integer.class)
                return n.intValue();
            if (targetType == long.class || targetType == Long.class)
                return n.longValue();
            if (targetType == float.class || targetType == Float.class)
                return n.floatValue();
            if (targetType == double.class || targetType == Double.class)
                return n.doubleValue();
        }

        String s = value.toString();
        try {
            if (targetType == int.class || targetType == Integer.class)
                return Integer.parseInt(s);
            if (targetType == long.class || targetType == Long.class)
                return Long.parseLong(s);
            if (targetType == double.class || targetType == Double.class)
                return Double.parseDouble(s);
            if (targetType == float.class || targetType == Float.class)
                return Float.parseFloat(s);
            if (targetType == short.class || targetType == Short.class)
                return Short.parseShort(s);
            if (targetType == byte.class || targetType == Byte.class)
                return Byte.parseByte(s);
        } catch (NumberFormatException ignored) {
            // On laisse tomber et on retourne la valeur brute
        }

        return value;
    }

    /**
     * Échappe les caractères spéciaux pour garantir un JSON valide.
     */
    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
