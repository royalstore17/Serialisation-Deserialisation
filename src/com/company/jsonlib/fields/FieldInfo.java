package com.company.jsonlib.fields;

import com.company.jsonlib.annotations.FieldName;
import com.company.jsonlib.annotations.Ignore;
import java.lang.reflect.Field;


public abstract class FieldInfo {

    private String name;
    private FieldName overrideAnnotation;
    private Ignore ignoredAnnotation;

    private Field field;

    public FieldInfo(Field field){
        this.field = field;
        this.field.setAccessible(true);
        this.name = field.getName();
        this.overrideAnnotation = field.getAnnotation(FieldName.class);
        this.ignoredAnnotation = field.getAnnotation(Ignore.class);

    }
    protected Field getField() {
        return field;
    }

    public String getName() {
        return name;
    }

    /** Nom à utiliser dans le JSON : @FieldName sinon nom Java */
    public String getJsonName() {
        return (overrideAnnotation != null) ? overrideAnnotation.value() : name;
    }

    /** Champ ignoré si @Ignore présent */
    public boolean isIgnored() {
        return ignoredAnnotation != null;
    }

    /** Type Java du champ */
    public Class<?> getFieldType() {
        return field.getType();
    }

    /** Lire la valeur du champ sur une instance */
    protected Object readValue(Object instance) {
        try {
            return field.get(instance);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Impossible de lire le champ: " + field.getName(), e);
        }
    }

    // Modifiable
    public   abstract void fillField(Object instance, Object value) ;

    public abstract  String toJson(Object instance);


}
