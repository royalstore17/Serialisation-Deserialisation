package com.company.jsonlib.fields;

import java.lang.reflect.Field;

public class SimpleTypeFieldInfo extends FieldInfo {

    private SimpleTypeFieldInfo(Field field){
        super(field);
    }

    // Factory pour créer l’objet malgré le constructeur private
    public static SimpleTypeFieldInfo of(Field field) {
        return new SimpleTypeFieldInfo(field);
    }

    @Override
    public void fillField(Object instance, Object value) {
        try {
            Field f = getField();
            Class<?> targetType = f.getType();
            Object converted = convert(value, targetType);
            f.set(instance, converted);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Impossible de remplir le champ: " + getField().getName(), e);
        }
    }

    @Override
    public String toJson(Object instance) {
        if (isIgnored()) return null;

        Object value = readValue(instance);
        if (value == null) {
            return "\"" + getJsonName() + "\":null";
        }

        return "\"" + getJsonName() + "\":" + toJsonValue(value);
    }

    // -----------------------
    // Helpers
    // -----------------------

    private String toJsonValue(Object value) {
        if (value == null) return "null";

        if (value instanceof String) {
            return "\"" + escape((String) value) + "\"";
        }

        if (value instanceof Character) {
            return "\"" + escape(value.toString()) + "\"";
        }

        if (value instanceof Boolean || value instanceof Number) {
            return value.toString();
        }

        // fallback
        return "\"" + escape(value.toString()) + "\"";
    }

    private Object convert(Object value, Class<?> targetType) {
        if (value == null) {
            if (targetType.isPrimitive()) {
                if (targetType == boolean.class) return false;
                if (targetType == char.class) return '\0';
                if (targetType == byte.class) return (byte) 0;
                if (targetType == short.class) return (short) 0;
                if (targetType == int.class) return 0;
                if (targetType == long.class) return 0L;
                if (targetType == float.class) return 0f;
                if (targetType == double.class) return 0d;
            }
            return null;
        }

        if (targetType.isInstance(value)) return value;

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

            if (targetType == byte.class || targetType == Byte.class) return n.byteValue();
            if (targetType == short.class || targetType == Short.class) return n.shortValue();
            if (targetType == int.class || targetType == Integer.class) return n.intValue();
            if (targetType == long.class || targetType == Long.class) return n.longValue();
            if (targetType == float.class || targetType == Float.class) return n.floatValue();
            if (targetType == double.class || targetType == Double.class) return n.doubleValue();
        }


        String s = value.toString();
        try {
            if (targetType == int.class || targetType == Integer.class) return Integer.parseInt(s);
            if (targetType == long.class || targetType == Long.class) return Long.parseLong(s);
            if (targetType == double.class || targetType == Double.class) return Double.parseDouble(s);
            if (targetType == float.class || targetType == Float.class) return Float.parseFloat(s);
            if (targetType == short.class || targetType == Short.class) return Short.parseShort(s);
            if (targetType == byte.class || targetType == Byte.class) return Byte.parseByte(s);
        } catch (NumberFormatException ignored) {
        }

        return value;
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
