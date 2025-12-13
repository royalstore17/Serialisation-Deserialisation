package com.company.jsonlib.fields;

import com.company.jsonlib.instrospectors.SerialisationIntrospector;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Iterator;

public class CollectionTypeFieldInfo extends FieldInfo {

    public CollectionTypeFieldInfo(Field field){
        super(field);
    }

    @Override
    public void fillField(Object instance, Object value) {
        try {
            getField().set(instance, value);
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

        String arrJson = serializeArrayOrCollection(value);
        return "\"" + getJsonName() + "\":" + arrJson;
    }

    private String serializeArrayOrCollection(Object value) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");

        boolean first = true;

        // tableau
        if (value.getClass().isArray()) {
            int len = Array.getLength(value);
            for (int i = 0; i < len; i++) {
                Object elem = Array.get(value, i);
                if (!first) sb.append(",");
                first = false;
                sb.append(serializeElement(elem));
            }
        }
        // collection
        else if (value instanceof Collection<?>) {
            Iterator<?> it = ((Collection<?>) value).iterator();
            while (it.hasNext()) {
                Object elem = it.next();
                if (!first) sb.append(",");
                first = false;
                sb.append(serializeElement(elem));
            }
        }
        // fallback
        else {
            sb.append(serializeElement(value));
        }

        sb.append("]");
        return sb.toString();
    }

    private String serializeElement(Object elem) {
        if (elem == null) return "null";

        Class<?> t = elem.getClass();

        // String
        if (t == String.class) {
            return "\"" + escape(elem.toString()) + "\"";
        }

        // types simples
        if (t.isPrimitive() || Number.class.isAssignableFrom(t) || t == Boolean.class || t == Character.class) {
            // char -> "a"
            if (elem instanceof Character) return "\"" + escape(elem.toString()) + "\"";
            return elem.toString();
        }

        // sous-collection imbriquée
        if (t.isArray() || (elem instanceof Collection<?>)) {
            return serializeArrayOrCollection(elem);
        }

        // objet DTO -> récursif
        SerialisationIntrospector nested = new SerialisationIntrospector(elem);
        return nested.toJson(elem);
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
