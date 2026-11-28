package dev.s4mathy.updater;

import java.util.*;

/** Lector minimo de JSON para las respuestas de GitHub. */
final class Json {
    private final String s;
    private int i;

    private Json(String s) { this.s = s; }

    static Object parse(String text) { return new Json(text).value(); }

    private char peek() {
        while (Character.isWhitespace(s.charAt(i))) i++;
        return s.charAt(i);
    }

    private Object value() {
        char c = peek();
        if (c == '{') {
            Map<String, Object> map = new LinkedHashMap<>();
            i++;
            while (peek() != '}') {
                String key = (String) value();
                peek();
                i++; // :
                map.put(key, value());
                if (peek() == ',') i++;
            }
            i++;
            return map;
        }
        if (c == '[') {
            List<Object> list = new ArrayList<>();
            i++;
            while (peek() != ']') {
                list.add(value());
                if (peek() == ',') i++;
            }
            i++;
            return list;
        }
        if (c == '"') return string();
        int start = i;
        while (i < s.length() && ",}] \r\n\t".indexOf(s.charAt(i)) < 0) i++;
        String word = s.substring(start, i);
        return word.equals("null") ? null : word;
    }

    private String string() {
        StringBuilder out = new StringBuilder();
        for (i++; s.charAt(i) != '"'; i++) {
            char c = s.charAt(i);
            if (c == '\\') {
                c = s.charAt(++i);
                if (c == 'u') {
                    c = (char) Integer.parseInt(s.substring(i + 1, i + 5), 16);
                    i += 4;
                } else if (c == 'n') c = '\n';
                else if (c == 't') c = '\t';
                else if (c == 'r') c = '\r';
            }
            out.append(c);
        }
        i++;
        return out.toString();
    }
}
