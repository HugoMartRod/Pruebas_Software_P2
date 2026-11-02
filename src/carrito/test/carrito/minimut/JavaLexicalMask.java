package carrito.minimut;

/**
 * Enmascara comentarios y literales conservando exactamente offsets y saltos de linea.
 * El resultado permite buscar operadores sin confundirlos con texto no ejecutable.
 */
public final class JavaLexicalMask {
    private JavaLexicalMask() { }

    public static String executableMask(String source) {
        StringBuilder out = new StringBuilder(source.length());
        final int NORMAL = 0, LINE = 1, BLOCK = 2, STRING = 3, CHAR = 4, TEXT_BLOCK = 5;
        int state = NORMAL;
        boolean escaped = false;
        for (int i = 0; i < source.length(); i++) {
            char c = source.charAt(i);
            char n = i + 1 < source.length() ? source.charAt(i + 1) : '\0';
            char n2 = i + 2 < source.length() ? source.charAt(i + 2) : '\0';
            if (state == NORMAL) {
                if (c == '/' && n == '/') { out.append("  "); i++; state = LINE; continue; }
                if (c == '/' && n == '*') { out.append("  "); i++; state = BLOCK; continue; }
                if (c == '"' && n == '"' && n2 == '"') { out.append("   "); i += 2; state = TEXT_BLOCK; continue; }
                if (c == '"') { out.append(' '); state = STRING; escaped = false; continue; }
                if (c == '\'') { out.append(' '); state = CHAR; escaped = false; continue; }
                out.append(c);
            } else if (state == LINE) {
                if (c == '\n' || c == '\r') { out.append(c); state = NORMAL; }
                else out.append(' ');
            } else if (state == BLOCK) {
                if (c == '*' && n == '/') { out.append("  "); i++; state = NORMAL; }
                else out.append((c == '\n' || c == '\r') ? c : ' ');
            } else if (state == STRING || state == CHAR) {
                if (c == '\n' || c == '\r') { out.append(c); escaped = false; continue; }
                out.append(' ');
                if (escaped) { escaped = false; continue; }
                if (c == '\\') { escaped = true; continue; }
                if ((state == STRING && c == '"') || (state == CHAR && c == '\'')) state = NORMAL;
            } else {
                if (c == '"' && n == '"' && n2 == '"') { out.append("   "); i += 2; state = NORMAL; }
                else out.append((c == '\n' || c == '\r') ? c : ' ');
            }
        }
        return out.toString();
    }
}
