package com.company.jsonlib.instrospectors;

import com.company.jsonlib.fields.FieldInfo;

import java.util.List;

/**
 * Classe abstraite de base pour tous les introspecteurs.
 * Rôle :
 *   Définir la structure commune aux introspecteurs de sérialisation
 *   et de désérialisation.
 *   Centraliser les informations sur un type DTO analysé.
 */

public class Introspector  {

    //Type du DTO analysé (exemple : StudentDTO.class).
    protected Class<?> dtoType;
    //Liste des champs de type simple :
    protected List<FieldInfo> simpleFiels;
    //Liste des champs représentant des objets DTO imbriqués.
    protected List<FieldInfo> objectFields;
    //Liste des champs représentant des collections ou tableaux
    protected List<FieldInfo> collectionFields;
}
