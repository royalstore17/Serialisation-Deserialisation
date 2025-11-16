package com.company.jsonlib.instrospectors;

public class SerialisationIntrospector extends Introspector {



    public SerialisationIntrospector(Object instance){
        // fill different inherited fields
        dtoType = instance.getClass();
    }

    public String toJson(Object instance){

    }

}
