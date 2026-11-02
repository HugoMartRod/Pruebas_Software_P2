package carrito.minimut;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Contenido inmutable de un fichero fuente. */
public record SourceFile(Path path, String text) {
    public static SourceFile read(Path path) throws IOException {
        return new SourceFile(path, Files.readString(path, StandardCharsets.UTF_8));
    }

    public SourceFile replace(MutationPoint point) {
        String nuevo = text.substring(0, point.offset()) + point.replacement()
                + text.substring(point.offset() + point.length());
        return new SourceFile(path, nuevo);
    }

    public void writeTo(Path destination) throws IOException {
        Files.createDirectories(destination.getParent());
        Files.writeString(destination, text, StandardCharsets.UTF_8);
    }

    public int lineAt(int offset) {
        int line = 1;
        for (int i = 0; i < Math.min(offset, text.length()); i++) {
            if (text.charAt(i) == '\n') line++;
        }
        return line;
    }
}
