package com.company.jsonlib.instrospectors;

import com.company.jsonlib.fields.CollectionTypeFieldInfo;
import com.company.jsonlib.fields.FieldInfo;
import com.company.jsonlib.fields.ObjectTypeFieldInfo;
import com.company.jsonlib.fields.SimpleTypeFieldInfo;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;

/**
 * Introspection pour la désérialisation (JSON → DTO).
 * Introspection : analyser les champs d’un DTO et les classer en :
 *     simpleFields (types simples : int, String, boolean, Number...)
 *     objectFields (DTO imbriqués)
 *     collectionFields (tableaux / collections)
 */
public class DeserialisationIntrospector extends Introspector {

    /**
     * Mapping "nomDansLeJSON" -> FieldInfo
     * Utile pour gérer @FieldName (renommage) lors de la désérialisation.
     */
    private final Map<String, FieldInfo> byJsonName = new HashMap<>();


    private String s;  // la chaîne JSON en cours d'analyse
    private int pos;   // index courant dans la chaîne

    /**
     * Constructeur :
     *   reçoit une instance pour connaître le type dtoType
     *   initialise les listes héritées (simple/object/collection)
     *   lance l’introspection des champs du DTO
     */
    public DeserialisationIntrospector(Object instance) {
        dtoType = instance.getClass();

        // Initialisation des listes héritées de Introspector
        simpleFiels = new ArrayList<>();
        objectFields = new ArrayList<>();
        collectionFields = new ArrayList<>();

        // Analyse des champs du DTO
        introspect(dtoType);
    }

    public <T> T toDTO(String json, Class<T> dtoType) {
        if (json == null) return null;

        json = json.trim();
        if (json.isEmpty() || json.equals("null")) return null;

        // Parse JSON -> Map/List/String/Number/Boolean/null
        this.s = json;
        this.pos = 0;
        Object root = parseValue();
        skipSpaces();

        // La racine doit être un objet JSON { ... } pour produire un DTO
        if (!(root instanceof Map)) {
            throw new RuntimeException("Le JSON racine doit être un objet { ... }");
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) root;

        // Construire l'objet + remplir les champs
        return fromMap(map, dtoType);
    }


    /**
     * Analyse les champs déclarés dans une classe DTO :
     *   ignore les champs static
     *   construit un FieldInfo adapté selon le type :
     *    * SimpleTypeFieldInfo pour les types simples
     *    * CollectionTypeFieldInfo pour tableaux/collections
     *    * ObjectTypeFieldInfo pour objets DTO
     */
    private void introspect(Class<?> type) {
        for (Field field : type.getDeclaredFields()) {

            // Champs statiques hors sérialisation/désérialisation
            if (Modifier.isStatic(field.getModifiers())) continue;

            Class<?> ft = field.getType();
            FieldInfo info;

            // Classification selon le type du champ
            if (isSimpleType(ft)) {
                info = SimpleTypeFieldInfo.of(field);
                simpleFiels.add(info);

            } else if (ft.isArray() || Collection.class.isAssignableFrom(ft)) {
                info = new CollectionTypeFieldInfo(field);
                collectionFields.add(info);

            } else {
                info = new ObjectTypeFieldInfo(field);
                objectFields.add(info);
            }

            // associe le nom JSON (gère @FieldName) au FieldInfo
            byJsonName.put(info.getJsonName(), info);
        }
    }

    /**
     * Détermine si un type est considéré "simple"
     */
    private boolean isSimpleType(Class<?> t) {
        return t.isPrimitive()
                || t == String.class
                || Number.class.isAssignableFrom(t)
                || t == Boolean.class
                || t == Character.class;
    }


    /**
     * Convertit une Map (issue du JSON) vers une instance du DTO cible
     */
    private <T> T fromMap(Map<String, Object> map, Class<T> targetType) {
        try {
            // Instanciation via constructeur vide (obligatoire pour ce TP)
            Constructor<T> ctor = targetType.getDeclaredConstructor();
            ctor.setAccessible(true);
            T instance = ctor.newInstance();

            // Si on désérialise un type différent du dtoType principal,
            // on construit un mapping local
            Map<String, FieldInfo> localByName = (this.dtoType == targetType)
                    ? this.byJsonName
                    : buildLocalByJsonName(targetType);

            // Pour chaque paire "clé JSON" → "valeur brute"
            for (Map.Entry<String, Object> e : map.entrySet()) {

                FieldInfo fi = localByName.get(e.getKey());

                // champ absent dans le DTO ou ignoré → on saute
                if (fi == null || fi.isIgnored()) continue;

                // conversion selon le type du champ
                Object converted = convertForField(e.getValue(), fi, targetType);

                // affectation via FieldInfo (réflexion encapsulée)
                fi.fillField(instance, converted);
            }

            return instance;

        } catch (Exception ex) {
            throw new RuntimeException("Erreur toDTO vers " + targetType.getSimpleName(), ex);
        }
    }

    /**
     * Construit un mapping local jsonName→FieldInfo pour un type donné.
     * Utilisé lorsqu’un champ est un DTO imbriqué (ObjectTypeFieldInfo).
     */
    private Map<String, FieldInfo> buildLocalByJsonName(Class<?> type) {
        Map<String, FieldInfo> map = new HashMap<>();

        for (Field field : type.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;

            Class<?> ft = field.getType();
            FieldInfo info;

            if (isSimpleType(ft)) info = SimpleTypeFieldInfo.of(field);
            else if (ft.isArray() || Collection.class.isAssignableFrom(ft)) info = new CollectionTypeFieldInfo(field);
            else info = new ObjectTypeFieldInfo(field);

            map.put(info.getJsonName(), info);
        }

        return map;
    }

    /**
     * Convertit une valeur brute (Map/List/String/Number/Boolean) vers le type du champ fi.
     * - types simples : conversion Number/Boolean/String
     * - tableaux : List -> Array
     * - collections : List -> ArrayList (version simple)
     * - objets DTO : Map -> instance DTO (récursif)
     */
    private Object convertForField(Object raw, FieldInfo fi, Class<?> ownerType) {
        if (raw == null) return null;

        Class<?> ft = fi.getFieldType();

        if (ft == String.class) return raw.toString();

        if (ft == boolean.class || ft == Boolean.class) {
            return (raw instanceof Boolean) ? raw : Boolean.parseBoolean(raw.toString());
        }

        if (Number.class.isAssignableFrom(ft) || ft.isPrimitive()) {

            if (raw instanceof Number) {
                Number n = (Number) raw;

                if (ft == int.class || ft == Integer.class)
                    return n.intValue();
                if (ft == long.class || ft == Long.class)
                    return n.longValue();
                if (ft == double.class || ft == Double.class)
                    return n.doubleValue();
                if (ft == float.class || ft == Float.class)
                    return n.floatValue();
                if (ft == short.class || ft == Short.class)
                    return n.shortValue();
                if (ft == byte.class || ft == Byte.class)
                    return n.byteValue();
            }
            return raw;
        }

        // Tableau : JSON array => List, puis List -> Array
        if (ft.isArray() && raw instanceof List<?>) {
            Class<?> comp = ft.getComponentType();
            List<?> list = (List<?>) raw;

            Object array = Array.newInstance(comp, list.size());
            for (int i = 0; i < list.size(); i++) {
                Array.set(array, i, convertElement(list.get(i), comp));
            }
            return array;
        }

        // Collection : JSON array => List, puis List -> ArrayList
        if (Collection.class.isAssignableFrom(ft) && raw instanceof List<?>) {
            List<?> list = (List<?>) raw;
            ArrayList<Object> out = new ArrayList<>();

            for (Object elem : list) out.add(elem);

            return out;
        }

        // Objet DTO imbriqué : JSON objet => Map
        if (raw instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<String, Object> child = (Map<String, Object>) raw;
            return fromMap(child, ft);
        }

        return raw;
    }

    /**
     * Conversion d'un élément d'un tableau.
     * Utilisé lors de la désérialisation d’un tableau : List → Array.
     */
    private Object convertElement(Object raw, Class<?> targetType) {
        if (raw == null) return null;

        if (targetType == String.class) return raw.toString();

        if (targetType == boolean.class || targetType == Boolean.class) {
            return (raw instanceof Boolean) ? raw : Boolean.parseBoolean(raw.toString());
        }

        if (Number.class.isAssignableFrom(targetType) || targetType.isPrimitive()) {

            if (raw instanceof Number) {
                Number n = (Number) raw;

                if (targetType == int.class || targetType == Integer.class)
                    return n.intValue();
                if (targetType == long.class || targetType == Long.class)
                    return n.longValue();
                if (targetType == double.class || targetType == Double.class)
                    return n.doubleValue();
                if (targetType == float.class || targetType == Float.class)
                    return n.floatValue();
            }
            return raw;
        }

        // élément DTO imbriqué dans tableau
        if (raw instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<String, Object> child = (Map<String, Object>) raw;
            return fromMap(child, targetType);
        }

        return raw;
    }

    /**
     * Parse une valeur JSON à la position courante :
     * - objet { ... } => Map
     * - tableau [ ... ] => List
     * - string "..." => String
     * - true/false => Boolean
     * - null => null
     * - nombre => Number (Long ou Double)
     */
    private Object parseValue() {
        skipSpaces();
        if (pos >= s.length()) return null;

        char c = s.charAt(pos);

        if (c == '{') return parseObject();
        if (c == '[') return parseArray();
        if (c == '"') return parseString();
        if (c == 't' || c == 'f') return parseBoolean();
        if (c == 'n') { parseNull(); return null; }

        return parseNumber();
    }

    /**
     * Parse un objet JSON { "key": value, ... } => Map<String,Object>
     */
    private Map<String, Object> parseObject() {
        Map<String, Object> map = new LinkedHashMap<>();
        expect('{');
        skipSpaces();

        // objet vide {}
        if (peek() == '}') { pos++; return map; }

        while (true) {
            skipSpaces();
            String key = parseString();
            skipSpaces();
            expect(':');

            Object val = parseValue();
            map.put(key, val);

            skipSpaces();
            char end = expect(',', '}');
            if (end == '}') break;
        }

        return map;
    }

    /**
     * Parse un tableau JSON [value, value, ... ] → List<Object>
     */
    private List<Object> parseArray() {
        List<Object> list = new ArrayList<>();
        expect('[');
        skipSpaces();

        // tableau vide []
        if (peek() == ']') { pos++; return list; }

        while (true) {
            Object v = parseValue();
            list.add(v);

            skipSpaces();
            char end = expect(',', ']');
            if (end == ']') break;
        }

        return list;
    }

    /**
     * Parse une chaîne JSON "...." en gérant les échappements (\", \\, \n, etc.)
     */
    private String parseString() {
        expect('"');
        StringBuilder sb = new StringBuilder();

        while (pos < s.length()) {
            char c = s.charAt(pos++);
            if (c == '"') break;

            // gestion des échappements
            if (c == '\\') {
                if (pos >= s.length()) break;
                char esc = s.charAt(pos++);
                switch (esc) {
                    case '"': case '\\': case '/': sb.append(esc); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    default: sb.append(esc);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Parse true/false en Boolean.
     */
    private Boolean parseBoolean() {
        if (s.startsWith("true", pos)) { pos += 4; return true; }
        if (s.startsWith("false", pos)) { pos += 5; return false; }
        throw new RuntimeException("Bool invalide à la position " + pos);
    }

    /**
     * Parse null.
     */
    private void parseNull() {
        if (!s.startsWith("null", pos)) {
            throw new RuntimeException("Null invalide à la position " + pos);
        }
        pos += 4;
    }

    /**
     * Parse un nombre JSON :
     *  retourne Double si présence de '.' ou exponent
     *  sinon retourne Long
     */
    private Number parseNumber() {
        int start = pos;

        while (pos < s.length()) {
            char c = s.charAt(pos);
            if ((c >= '0' && c <= '9') || c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E') pos++;
            else break;
        }

        String num = s.substring(start, pos);

        if (num.contains(".") || num.contains("e") || num.contains("E")) {
            return Double.parseDouble(num);
        }
        return Long.parseLong(num);
    }

    /**
     * Ignore les espaces, tabulations et retours à la ligne.
     */
    private void skipSpaces() {
        while (pos < s.length()) {
            char c = s.charAt(pos);
            if (c == ' ' || c == '\n' || c == '\r' || c == '\t') pos++;
            else break;
        }
    }

    /**
     * Regarde le caractère courant sans avancer.
     */
    private char peek() {
        return (pos >= s.length()) ? '\0' : s.charAt(pos);
    }

    /**
     * Vérifie que le caractère attendu est présent.
     */
    private void expect(char expected) {
        skipSpaces();
        if (pos >= s.length() || s.charAt(pos) != expected) {
            throw new RuntimeException("Attendu '" + expected + "' à la position " + pos);
        }
        pos++;
    }

    /**
     * Attend l’un des deux caractères (',' ou '}') et retourne celui trouvé.
     */
    private char expect(char c1, char c2) {
        skipSpaces();
        if (pos >= s.length()) throw new RuntimeException("Attendu '" + c1 + "' ou '" + c2 + "'");
        char c = s.charAt(pos++);
        if (c != c1 && c != c2) {
            throw new RuntimeException("Attendu '" + c1 + "' ou '" + c2 + "' trouvé '" + c + "'");
        }
        return c;
    }
}
