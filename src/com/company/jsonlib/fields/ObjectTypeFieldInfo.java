package com.company.jsonlib.fields;

import com.company.jsonlib.instrospectors.SerialisationIntrospector;

import java.lang.reflect.Field;

public class ObjectTypeFieldInfo extends FieldInfo {

    private SerialisationIntrospector reflector;



    private Field field;

    private ObjectTypeFieldInfo(Field field){
        //....
    }



}
