package com.company.jsonlib.fields;

import com.company.jsonlib.annotations.FieldName;
import com.company.jsonlib.annotations.Ignore;

import java.lang.reflect.Field;

/**
 * Classe abstraite qui représente la "métadonnée" d'un champ Java (Field) dans ton système JSON.
 * Les classes filles (SimpleTypeFieldInfo, ObjectTypeFieldInfo, CollectionTypeFieldInfo)
 * définissent comment :
 *   transformer le champ en JSON (toJson)
 *   remplir le champ lors de la désérialisation (fillField)
 */
public abstract class FieldInfo {

    private String name;

    private FieldName overrideAnnotation;

    private Ignore ignoredAnnotation;

    private Field field;

    /**
     * Constructeur : reçoit le Field Java et extrait les infos nécessaires.
     *  setAccessible(true) permet d'accéder à des champs private
     *  name = field.getName() récupère le nom Java
     *
     */
    public FieldInfo(Field field) {
        this.field = field;
        this.field.setAccessible(true);
        this.name = field.getName();

        // Récupération des annotations si présentes
        this.overrideAnnotation = field.getAnnotation(FieldName.class);
        this.ignoredAnnotation = field.getAnnotation(Ignore.class);
    }

    //Accès interne au Field Java (utile pour les classes enfants).
    protected Field getField() {
        return field;
    }

    //Retourne le nom Java du champ.
    public String getName() {
        return name;
    }

    /**
     * Retourne le nom utilisé dans le JSON.
     *   Si @FieldName est présent, on utilise la valeur de l'annotation
     *   Sinon, on utilise le nom Java du champ
     */
    public String getJsonName() {
        return (overrideAnnotation != null) ? overrideAnnotation.value() : name;
    }

    //Indique si le champ doit être ignoré.
    public boolean isIgnored() {
        return ignoredAnnotation != null;
    }

    //Retourne le type Java du champ (String.class, int.class, List.class, etc.)
    public Class<?> getFieldType() {
        return field.getType();
    }

    //Lit la valeur du champ sur une instance donnée.
    protected Object readValue(Object instance) {
        try {
            return field.get(instance);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Impossible de lire le champ: " + field.getName(), e);
        }
    }

    //Méthode abstraite utilisée surtout en désérialisation

    public abstract void fillField(Object instance, Object value);

    /**
     * Méthode abstraite :
     *   utilisée en sérialisation
     *   doit retourner la représentation JSON du champ sous la forme :
     *   "nomJson":valeurJson
     */
    public abstract String toJson(Object instance);
}
