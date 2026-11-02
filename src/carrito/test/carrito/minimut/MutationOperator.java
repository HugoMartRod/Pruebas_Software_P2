package carrito.minimut;

import java.util.List;

public interface MutationOperator {
    String getNombre();
    List<MutationPoint> findMutations(SourceFile source);
    default SourceFile applyMutation(SourceFile source, MutationPoint point) {
        return source.replace(point);
    }
}
