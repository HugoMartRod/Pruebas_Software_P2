package carrito.minimut;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Ejecuta el Launcher del Apartado 5 en un JVM hijo con las clases mutadas primero. */
public final class JUnitChildProcess {
    private JUnitChildProcess() { }

    public static int run(Path mutantClasses, List<String> testClasses) throws IOException, InterruptedException {
        Path target = Path.of("target");
        Path cpFile = target.resolve("test-classpath.txt");
        if (!Files.exists(cpFile)) {
            throw new IllegalStateException("Falta target/test-classpath.txt. Ejecuta mvn -Pjunit6,minimut test-compile");
        }
        String deps = Files.readString(cpFile, StandardCharsets.UTF_8).trim();
        String cp = String.join(File.pathSeparator,
                mutantClasses.toString(), target.resolve("test-classes").toString(),
                target.resolve("classes").toString(), deps);
        String java = Path.of(System.getProperty("java.home"), "bin", isWindows()?"java.exe":"java").toString();
        List<String> command = new ArrayList<>();
        command.add(java); command.add("-cp"); command.add(cp);
        command.add("carrito.launcher.LanzadorJUnitCLI"); command.addAll(testClasses);
        Process p = new ProcessBuilder(command).inheritIO().start();
        return p.waitFor();
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }
}
