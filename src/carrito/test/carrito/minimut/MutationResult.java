package carrito.minimut;

public record MutationResult(String id, String operator, int line, String change,
                             MutationStatus status, long millis) { }
