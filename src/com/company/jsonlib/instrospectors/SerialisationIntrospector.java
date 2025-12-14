package com.company.jsonlib.instrospectors;

import com.company.jsonlib.fields.CollectionTypeFieldInfo;
import com.company.jsonlib.fields.FieldInfo;
import com.company.jsonlib.fields.ObjectTypeFieldInfo;
import com.company.jsonlib.fields.SimpleTypeFieldInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;

/**
 * Introspection de sérialisation (DTO → JSON).
 */
public class SerialisationIntrospector extends Introspector {

    /**
     * Constructeur :
     * Reçoit une instance pour connaître le type réel du DTO (dtoType)
     */
    public SerialisationIntrospector(Object instance) {
        // Type du DTO analysé
        dtoType = instance.getClass();

        // Initialisation des listes héritées
        simpleFiels = new ArrayList<>();
        objectFields = new ArrayList<>();
        collectionFields = new ArrayList<>();

        // Analyse de la structure du DTO
        introspect();
    }

    /**
     * Analyse les champs déclarés dans dtoType
     */
    private void introspect() {

        for (Field field : dtoType.getDeclaredFields()) {

            // ignorer les champs static
            if (Modifier.isStatic(field.getModifiers())) {
                continue;
            }

            Class<?> type = field.getType();

            // Types simples : int, double, boolean, String, etc.
            if (isSimpleType(type)) {
                simpleFiels.add(SimpleTypeFieldInfo.of(field));
            }
            // Collections / tableaux : List, Set, T[]...
            else if (type.isArray() || Collection.class.isAssignableFrom(type)) {
                collectionFields.add(new CollectionTypeFieldInfo(field));
            }
            // Objets : tout le reste est traité comme DTO imbriqué
            else {
                objectFields.add(new ObjectTypeFieldInfo(field));
            }
        }
    }

    /**
     * Détermine si un type est considéré "simple" pour la sérialisation.
     */
    private boolean isSimpleType(Class<?> type) {
        return type.isPrimitive()
                || type == String.class
                || Number.class.isAssignableFrom(type)
                || type == Boolean.class
                || type == Character.class;
    }

    /**
     * Méthode principale de sérialisation :
     * - construit un JSON objet { ... }
     * - sérialise successivement :
     *    champs simples
     *    collections
     *    objets imbriqués
     * Chaque champ produit un fragment : "name":value
     * via field.toJson(instance).
     */
    public String toJson(Object instance) {

        // JSON "null" si l'objet est null
        if (instance == null) return "null";

        StringBuilder sb = new StringBuilder();
        sb.append("{");

        boolean first = true;

        // Champs simples
        first = appendFields(sb, instance, simpleFiels, first);

        // Collections
        first = appendFields(sb, instance, collectionFields, first);

        // Objets imbriqués
        appendFields(sb, instance, objectFields, first);

        sb.append("}");
        return sb.toString();
    }

    /**
     * Ajoute au StringBuilder les fragments JSON correspondant à une liste de champs.
     */
    private boolean appendFields(
            StringBuilder sb,
            Object instance,
            Iterable<FieldInfo> fields,
            boolean first
    ) {

        for (FieldInfo field : fields) {

            // Champ ignoré → ne pas inclure dans le JSON
            if (field.isIgnored()) continue;

            // Fragment JSON produit par le FieldInfo spécialisé
            String fragment = field.toJson(instance);

            // Si vide ou null => on saute
            if (fragment == null || fragment.isEmpty()) continue;

            // Gestion de la virgule entre champs
            if (!first) sb.append(",");
            first = false;

            sb.append(fragment);
        }

        return first;
    }
}
