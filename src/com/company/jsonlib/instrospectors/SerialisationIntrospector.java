package com.company.jsonlib.instrospectors;

import com.company.jsonlib.fields.CollectionTypeFieldInfo;
import com.company.jsonlib.fields.FieldInfo;
import com.company.jsonlib.fields.ObjectTypeFieldInfo;
import com.company.jsonlib.fields.SimpleTypeFieldInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;

public class SerialisationIntrospector extends Introspector {



    public SerialisationIntrospector(Object instance){
        // fill different inherited fields
        dtoType = instance.getClass();
        simpleFiels = new ArrayList<>();
        objectFields = new ArrayList<>();
        collectionFields = new ArrayList<>();

        introspect();
    }
    private void introspect() {

        for (Field field : dtoType.getDeclaredFields()) {

            // ignorer les champs static
            if (Modifier.isStatic(field.getModifiers())) {
                continue;
            }

            Class<?> type = field.getType();

            // Types simples
            if (isSimpleType(type)) {
                simpleFiels.add(SimpleTypeFieldInfo.of(field));
            }
            // Collections / tableaux
            else if (type.isArray() || Collection.class.isAssignableFrom(type)) {
                collectionFields.add(new CollectionTypeFieldInfo(field));
            }
            // Objets DTO
            else {
                objectFields.add(new ObjectTypeFieldInfo(field));
            }
        }
    }
    private boolean isSimpleType(Class<?> type) {
        return type.isPrimitive()
                || type == String.class
                || Number.class.isAssignableFrom(type)
                || type == Boolean.class
                || type == Character.class;
    }


    public String toJson(Object instance){

        if (instance == null) return "null";

        StringBuilder sb = new StringBuilder();
        sb.append("{");

        boolean first = true;

        // 1) Champs simples
        first = appendFields(sb, instance, simpleFiels, first);

        // 2) Collections
        first = appendFields(sb, instance, collectionFields, first);

        // 3) Objets
        appendFields(sb, instance, objectFields, first);

        sb.append("}");
        return sb.toString();
    }

    private boolean appendFields(
            StringBuilder sb,
            Object instance,
            Iterable<FieldInfo> fields,
            boolean first
    ) {

        for (FieldInfo field : fields) {

            if (field.isIgnored()) continue;

            String fragment = field.toJson(instance);
            if (fragment == null || fragment.isEmpty()) continue;

            if (!first) sb.append(",");
            first = false;

            sb.append(fragment);
        }

        return first;

    }

}
