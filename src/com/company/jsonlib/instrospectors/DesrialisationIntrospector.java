package com.company.jsonlib.instrospectors;

public class DesrialisationIntrospector  extends Introspector  {


    public DesrialisationIntrospector(Object instance){
        // fill different inherited fields  by alysing the object
        dtoType = instance.getClass();
    }

    public<T> T toDTO(String json, Class<T> dtoType){

    }

}
