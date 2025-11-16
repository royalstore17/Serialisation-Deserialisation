package com.company.jsonlib.fields;

import com.company.jsonlib.instrospectors.SerialisationIntrospector;

import java.lang.reflect.Field;

public class CollectionTypeFieldInfo extends FieldInfo {

    private SerialisationIntrospector reflector; // may be null for simple types


    public CollectionTypeFieldInfo(Field field){
        //....
    }

    Object getValue(Object instance){
       return null;
    }


    public String getName(){
        return "";
    }



}
