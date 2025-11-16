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

    public   abstract Object getValue(Object instance) ;

    protected abstract  String toJson(Object instance);


}
