package com.company.jsonlib;

import com.company.jsonlib.instrospectors.DeserialisationIntrospector;
import com.company.jsonlib.instrospectors.Introspector;
import com.company.jsonlib.instrospectors.SerialisationIntrospector;

import java.util.HashMap;
import java.util.StringTokenizer;

public class JsonTool {

    // Permettra d'éviter d'analyser un type 2x.
    private HashMap<Class<?>, Introspector> introspectorHashMap;

    public JsonTool() {
        introspectorHashMap = new HashMap<>();
    }

    public String toJson(Object o) {
        if (o == null) return "null";

        Class<?> type = o.getClass();
        Introspector cached = introspectorHashMap.get(type);

        SerialisationIntrospector intro;
        if (cached instanceof SerialisationIntrospector) {
            intro = (SerialisationIntrospector) cached;
        } else {
            intro = new SerialisationIntrospector(o);
            introspectorHashMap.put(type, intro);
        }

        return intro.toJson(o);
    }

    /***
     Lire sur java tokenizer
     https://www.geeksforgeeks.org/stringtokenizer-class-in-java/
     ***/
    public <T>  Class<T> toDTO(String jsonString, Class<T> toType) {

        if (jsonString == null) return null;
        jsonString = jsonString.trim();
        if (jsonString.isEmpty() || jsonString.equals("null")) return null;


        StringTokenizer tokenizer = new StringTokenizer(jsonString, " ;,:{}[]");

        if (!tokenizer.hasMoreTokens()) return null;

        Introspector cached = introspectorHashMap.get(toType);
        DeserialisationIntrospector intro;

        try {

            T instance = toType.getDeclaredConstructor().newInstance();

            if (cached instanceof DeserialisationIntrospector) {
                intro = (DeserialisationIntrospector) cached;
            } else {
                intro = new DeserialisationIntrospector(instance);
                introspectorHashMap.put(toType, intro);
            }

            return toType;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Impossible de créer une instance de " + toType.getSimpleName()
                            + " (constructeur vide requis).",
                    e
            );
        }
    }
}
