package carrito.minimut;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

/** Infraestructura proporcionada para compilar un CarritoCompra mutado. */
public final class MutationCompiler {
    private MutationCompiler() { }

    public static boolean compile(Path javaFile, Path classesDir, Path originalClasses) throws IOException {
        Files.createDirectories(classesDir);
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) throw new IllegalStateException("Se necesita un JDK, no solo un JRE.");
        List<String> args = List.of("-encoding", "UTF-8", "-classpath", originalClasses.toString(),
                "-d", classesDir.toString(), javaFile.toString());
        return compiler.run(null, null, null, args.toArray(String[]::new)) == 0;
    }
}
