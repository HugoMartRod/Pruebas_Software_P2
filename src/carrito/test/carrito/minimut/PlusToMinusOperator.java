package carrito.minimut;

import java.util.ArrayList;
import java.util.List;

public final class PlusToMinusOperator implements MutationOperator {
    @Override public String getNombre() { return "AOR + -> -"; }
    
    @Override public List<MutationPoint> findMutations(SourceFile source) {
        List<MutationPoint> puntos = new ArrayList<>();
        String enmascarado = JavaLexicalMask.executableMask(source.text());
        
        for (int i = 0; i < enmascarado.length(); i++) {
            char c = enmascarado.charAt(i);
            char next = i + 1 < enmascarado.length() ? enmascarado.charAt(i + 1) : '\0';
            char prev = i > 0 ? enmascarado.charAt(i - 1) : '\0';
            
            // Solo mutamos el operador binario +, no ++ ni +=
            if (c == '+' && next != '+' && prev != '+' && next != '=') {
                puntos.add(new MutationPoint(i, 1, source.lineAt(i), "+", "-"));
            }
        }
        return puntos;
    }
}