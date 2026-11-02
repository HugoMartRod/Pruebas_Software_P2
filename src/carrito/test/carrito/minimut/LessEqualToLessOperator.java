package carrito.minimut;

import java.util.ArrayList;
import java.util.List;

public final class LessEqualToLessOperator implements MutationOperator {
    @Override public String getNombre() { return "ROR <= -> <"; }
    
    @Override public List<MutationPoint> findMutations(SourceFile source) {
        List<MutationPoint> puntos = new ArrayList<>();
        String enmascarado = JavaLexicalMask.executableMask(source.text());
        
        for (int i = 0; i < enmascarado.length() - 1; i++) {
            if (enmascarado.charAt(i) == '<' && enmascarado.charAt(i+1) == '=') {
                puntos.add(new MutationPoint(i, 2, source.lineAt(i), "<=", "<"));
            }
        }
        return puntos;
    }
}