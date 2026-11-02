package carrito.minimut;

/** Posicion concreta en la que puede aplicarse un operador. */
public record MutationPoint(int offset, int length, int line, String original, String replacement) { }
