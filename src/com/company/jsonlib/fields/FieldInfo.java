package com.company.jsonlib.fields;

import com.company.jsonlib.annotations.FieldName;
import com.company.jsonlib.annotations.Ignore; ;import java.lang.reflect.Field;


public abstract class FieldInfo {

    private String name;
    private FieldName overrideAnnotation;
    private Ignore ignoredAnnotation;

    private Field field;

    public FieldInfo(Field field){
        //....
    }
    // Modifiable
    public   abstract void fillField(Object instance, Object value) ;

    protected abstract  String toJson(Object instance);


}
