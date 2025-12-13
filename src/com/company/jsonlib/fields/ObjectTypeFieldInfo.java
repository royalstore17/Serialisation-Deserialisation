package com.company.jsonlib.fields;

import com.company.jsonlib.instrospectors.SerialisationIntrospector;

import java.lang.reflect.Field;

public class ObjectTypeFieldInfo extends FieldInfo {

    public ObjectTypeFieldInfo(Field field){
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

        // Sérialisation récursive du DTO imbriqué
        SerialisationIntrospector nested = new SerialisationIntrospector(value);
        String nestedJson = nested.toJson(value);

        return "\"" + getJsonName() + "\":" + nestedJson;
    }

}
