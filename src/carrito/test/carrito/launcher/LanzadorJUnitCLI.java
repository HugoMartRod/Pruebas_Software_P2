package carrito.launcher;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import java.time.Duration;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.LauncherSession;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

public final class LanzadorJUnitCLI {

    private LanzadorJUnitCLI() {
    }

    public static boolean ejecutar(String... clases) {
        long inicio = System.nanoTime();
        
        LauncherDiscoveryRequestBuilder builder = LauncherDiscoveryRequestBuilder.request();
        for (String clase : clases) {
            builder.selectors(selectClass(clase));
        }
        LauncherDiscoveryRequest request = builder.build();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();

        // 1) Crear/abrir una LauncherSession y obtener el Launcher
        try (LauncherSession session = LauncherFactory.openSession()) {
            Launcher launcher = session.getLauncher();
            
            // 2) Registrar listener
            launcher.registerTestExecutionListeners(listener);
            
            // 3) Descubrir y ejecutar la petición
            launcher.execute(request);
        }

        // 4) Obtener el resumen de la ejecución
        TestExecutionSummary summary = listener.getSummary();
        
        // 5) Mostrar las métricas pedidas
        System.out.println("Pruebas encontradas: " + summary.getTestsFoundCount());
        System.out.println("Pruebas ejecutadas: " + summary.getTestsStartedCount());
        System.out.println("Correctas: " + summary.getTestsSucceededCount());
        System.out.println("Fallidas: " + summary.getTestsFailedCount());

        long millis = Duration.ofNanos(System.nanoTime() - inicio).toMillis();
        System.out.println("Tiempo aproximado (ms): " + millis);
        
        // 6) Devolver si el conjunto ha finalizado correctamente (0 fallos)
        return summary.getTestsFailedCount() == 0;
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Indica al menos una clase de prueba completamente cualificada.");
            System.exit(2);
        }
        boolean ok = ejecutar(args);
        System.out.println("RESULTADO: " + (ok ? "PASS" : "FAIL"));
        System.exit(ok ? 0 : 1);
    }
}