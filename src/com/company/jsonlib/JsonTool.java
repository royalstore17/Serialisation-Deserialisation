package com.company.jsonlib;
import com.company.jsonlib.instrospectors.Introspector;
import com.company.jsonlib.instrospectors.SerialisationIntrospector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.StringTokenizer;

public class JsonTool {
    //Permettra d'éviter d'analyser un type 2x.
    // stocker ici les type rencontrés
    private HashMap<Class<?>, Introspector> introspectorHashMap;
    public JsonTool(){
        introspectorHashMap = new HashMap<>();
    }
    public String toJson(Object o){

       new SerialisationIntrospector(o);
    }

    /***
    Lire sur java tokenizer
    https://www.geeksforgeeks.org/stringtokenizer-class-in-java/
     ***/
    public <T>  Class<T> toDTO(String jsonString, Class<T> toType){

        StringTokenizer tokenizer = new StringTokenizer(jsonString, " ;,:{}");



    }
}
