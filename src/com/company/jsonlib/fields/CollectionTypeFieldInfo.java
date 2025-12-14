package com.company.jsonlib.fields;

import com.company.jsonlib.instrospectors.SerialisationIntrospector;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Iterator;

/**
 * Spécialisé pour les champs de type Collection.
 */
public class CollectionTypeFieldInfo extends FieldInfo {

    private SerialisationIntrospector reflector;

    public CollectionTypeFieldInfo(Field field) {
        super(field);
        this.reflector = null;
    }

    Object getValue(Object instance) {
        return readValue(instance);
    }

    public String getName() {
        // On retourne le nom JSON (respecte @FieldName)
        return getJsonName();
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

        Object value = getValue(instance);
        if (value == null) {
            return "\"" + getJsonName() + "\":null";
        }

        return "\"" + getJsonName() + "\":" + serialiseArrayOrCollection(value);
    }

    // Sérialisation collection/tableau

    private String serialiseArrayOrCollection(Object value) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");

        boolean first = true;

        // Tableau
        if (value.getClass().isArray()) {
            int len = Array.getLength(value);
            for (int i = 0; i < len; i++) {
                Object elem = Array.get(value, i);
                if (!first) sb.append(",");
                first = false;
                sb.append(serialiseElement(elem));
            }
        }
        // Collection (List/Set...)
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

        // Sous-collection imbriquée
        if (t.isArray() || (elem instanceof Collection<?>)) {
            return serialiseArrayOrCollection(elem);
        }

        // Objet DTO imbriqué (récursif)
        this.reflector = new SerialisationIntrospector(elem);
        return reflector.toJson(elem);
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
