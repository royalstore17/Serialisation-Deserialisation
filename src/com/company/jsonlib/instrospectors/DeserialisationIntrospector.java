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
 * Introspecteur pour la désérialisation.
 * - Analyse un DTO (ses champs) et les classe dans simple/object/collection
 * - Convertit un JSON (objet) en instance DTO via réflexion
 */
public class DeserialisationIntrospector extends Introspector  {

    // map "nomJson" -> FieldInfo (utile pour @FieldName)
    private final Map<String, FieldInfo> byJsonName = new HashMap<>();

    // --- pour le mini-parseur JSON interne ---
    private String s;
    private int pos;

    public DeserialisationIntrospector(Object instance) {
        dtoType = instance.getClass();

        // init des listes héritées
        simpleFiels = new ArrayList<>();
        objectFields = new ArrayList<>();
        collectionFields = new ArrayList<>();

        introspect(dtoType);
    }

    public <T> T toDTO(String json, Class<T> dtoType) {
        if (json == null) return null;

        json = json.trim();
        if (json.isEmpty() || json.equals("null")) return null;

        // 1) Parse JSON -> Map/List/String/Number/Boolean/null
        this.s = json;
        this.pos = 0;
        Object root = parseValue();
        skipSpaces();

        if (!(root instanceof Map)) {
            throw new RuntimeException("Le JSON racine doit être un objet { ... }");
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) root;

        // 2) Construire l'objet + remplir les champs
        return fromMap(map, dtoType);
    }

    // =========================
    // 1) Introspection (remplit listes + byJsonName)
    // =========================
    private void introspect(Class<?> type) {

        for (Field field : type.getDeclaredFields()) {

            if (Modifier.isStatic(field.getModifiers())) continue;

            Class<?> ft = field.getType();
            FieldInfo info;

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

            // mapping jsonName -> FieldInfo (gère @FieldName via getJsonName())
            byJsonName.put(info.getJsonName(), info);
        }
    }

    private boolean isSimpleType(Class<?> t) {
        return t.isPrimitive()
                || t == String.class
                || Number.class.isAssignableFrom(t)
                || t == Boolean.class
                || t == Character.class;
    }

    // =========================
    // 2) Map -> DTO (récursif)
    // =========================
    private <T> T fromMap(Map<String, Object> map, Class<T> targetType) {
        try {
            Constructor<T> ctor = targetType.getDeclaredConstructor();
            ctor.setAccessible(true);
            T instance = ctor.newInstance();

            // Si on désérialise un type différent de celui stocké dans dtoType,
            // on fait une introspection locale rapide (sans casser l’architecture).
            Map<String, FieldInfo> localByName = (this.dtoType == targetType)
                    ? this.byJsonName
                    : buildLocalByJsonName(targetType);

            for (Map.Entry<String, Object> e : map.entrySet()) {

                FieldInfo fi = localByName.get(e.getKey());
                if (fi == null || fi.isIgnored()) continue;

                Object converted = convertForField(e.getValue(), fi, targetType);
                fi.fillField(instance, converted);
            }

            return instance;

        } catch (Exception ex) {
            throw new RuntimeException("Erreur toDTO vers " + targetType.getSimpleName(), ex);
        }
    }

    /**
     * Si on doit désérialiser un sous-DTO (objet imbriqué), on reconstruit un mapping
     * jsonName->FieldInfo pour ce type, sans créer de nouvelle classe.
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

    // =========================
    // 3) Conversion selon type du champ
    // =========================
    private Object convertForField(Object raw, FieldInfo fi, Class<?> ownerType) {
        if (raw == null) return null;

        Class<?> ft = fi.getFieldType();

        // String
        if (ft == String.class) return raw.toString();

        // boolean
        if (ft == boolean.class || ft == Boolean.class) {
            return (raw instanceof Boolean) ? raw : Boolean.parseBoolean(raw.toString());
        }

        // numbers / primitives numériques
        if (Number.class.isAssignableFrom(ft) || ft.isPrimitive()) {

            if (raw instanceof Number) {
                Number n = (Number) raw;

                if (ft == int.class || ft == Integer.class) return n.intValue();
                if (ft == long.class || ft == Long.class) return n.longValue();
                if (ft == double.class || ft == Double.class) return n.doubleValue();
                if (ft == float.class || ft == Float.class) return n.floatValue();
                if (ft == short.class || ft == Short.class) return n.shortValue();
                if (ft == byte.class || ft == Byte.class) return n.byteValue();
            }
            return raw;
        }

        // tableau
        if (ft.isArray() && raw instanceof List<?>) {
            Class<?> comp = ft.getComponentType();
            List<?> list = (List<?>) raw;

            Object array = Array.newInstance(comp, list.size());
            for (int i = 0; i < list.size(); i++) {
                Array.set(array, i, convertElement(list.get(i), comp));
            }
            return array;
        }

        // collection (List/Set...) -> on retourne ArrayList (simple)
        if (Collection.class.isAssignableFrom(ft) && raw instanceof List<?>) {
            List<?> list = (List<?>) raw;
            ArrayList<Object> out = new ArrayList<>();
            for (Object elem : list) out.add(elem); // version simple (sans generics)
            return out;
        }

        // objet DTO imbriqué
        if (raw instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<String, Object> child = (Map<String, Object>) raw;
            return fromMap(child, ft);
        }

        return raw;
    }

    private Object convertElement(Object raw, Class<?> targetType) {
        if (raw == null) return null;

        if (targetType == String.class) return raw.toString();

        if (targetType == boolean.class || targetType == Boolean.class) {
            return (raw instanceof Boolean) ? raw : Boolean.parseBoolean(raw.toString());
        }

        if (Number.class.isAssignableFrom(targetType) || targetType.isPrimitive()) {

            if (raw instanceof Number) {
                Number n = (Number) raw;

                if (targetType == int.class || targetType == Integer.class) return n.intValue();
                if (targetType == long.class || targetType == Long.class) return n.longValue();
                if (targetType == double.class || targetType == Double.class) return n.doubleValue();
                if (targetType == float.class || targetType == Float.class) return n.floatValue();
            }
            return raw;
        }

        if (raw instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<String, Object> child = (Map<String, Object>) raw;
            return fromMap(child, targetType);
        }

        return raw;
    }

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

    private Map<String, Object> parseObject() {
        Map<String, Object> map = new LinkedHashMap<>();
        expect('{');
        skipSpaces();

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

    private List<Object> parseArray() {
        List<Object> list = new ArrayList<>();
        expect('[');
        skipSpaces();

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

    private String parseString() {
        expect('"');
        StringBuilder sb = new StringBuilder();
        while (pos < s.length()) {
            char c = s.charAt(pos++);
            if (c == '"') break;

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

    private Boolean parseBoolean() {
        if (s.startsWith("true", pos)) { pos += 4; return true; }
        if (s.startsWith("false", pos)) { pos += 5; return false; }
        throw new RuntimeException("Bool invalide à la position " + pos);
    }

    private void parseNull() {
        if (!s.startsWith("null", pos)) {
            throw new RuntimeException("Null invalide à la position " + pos);
        }
        pos += 4;
    }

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

    private void skipSpaces() {
        while (pos < s.length()) {
            char c = s.charAt(pos);
            if (c == ' ' || c == '\n' || c == '\r' || c == '\t') pos++;
            else break;
        }
    }

    private char peek() {
        return (pos >= s.length()) ? '\0' : s.charAt(pos);
    }

    private void expect(char expected) {
        skipSpaces();
        if (pos >= s.length() || s.charAt(pos) != expected) {
            throw new RuntimeException("Attendu '" + expected + "' à la position " + pos);
        }
        pos++;
    }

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
