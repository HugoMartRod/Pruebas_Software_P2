package carrito.minimut;
import java.util.List;
public final class EqualToNotEqualOperator implements MutationOperator {
    @Override public String getNombre() { return "ROR == -> !="; }
    @Override public List<MutationPoint> findMutations(SourceFile source) {
        // TODO Apartado 6.1: localizar apariciones ejecutables de == y devolver sus MutationPoint.
        // Usa JavaLexicalMask.executableMask(source.text()) para ignorar comentarios y literales.
        return List.of();
    }
}
