package carrito.minimut;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class MiniMutJava {
    private MiniMutJava() { }

    public static void main(String[] args) throws Exception {
        System.out.println("Iniciando MiniMutJava...\n");
        
        // 1. Cargar programa original
        Path srcPath = Path.of("src/carrito/CarritoCompra.java");
        SourceFile original = SourceFile.read(srcPath);
        Path workspace = Path.of("target/minimut");
        Path mutantsDir = workspace.resolve("mutants");
        
        // 2. Operadores
        List<MutationOperator> operadores = List.of(
            new PlusToMinusOperator(),
            new LessEqualToLessOperator(),
            new EqualToNotEqualOperator()
        );
        
        List<MutationResult> resultados = new ArrayList<>();
        int id = 1;
        
        // Batería JUnit a ejecutar contra cada mutante
        List<String> pruebas = List.of(
            "carrito.CarritoCompraManualTest",
            "carrito.CarritoCompraCombinatorialTest"
        );

        // 3. Proceso de mutación
        for (MutationOperator op : operadores) {
            List<MutationPoint> puntos = op.findMutations(original);
            
            for (MutationPoint punto : puntos) {
                String mutantId = String.format("M%03d", id++);
                Path dirMutante = mutantsDir.resolve(mutantId);
                
                // Generar código fuente del mutante
                SourceFile mutante = op.applyMutation(original, punto);
                mutante.writeTo(dirMutante.resolve("CarritoCompra.java"));
                
                // 5. Compilar
                Path classDir = dirMutante.resolve("classes");
                boolean compila = MutationCompiler.compile(
                        dirMutante.resolve("CarritoCompra.java"), classDir, Path.of("target/classes"));
                
                MutationStatus status;
                long millis = 0;
                
                if (!compila) {
                    status = MutationStatus.NO_COMPILA;
                } else {
                    // 6 y 7. Ejecutar pruebas y clasificar (KILLED si devuelve > 0 fallos)
                    long start = System.currentTimeMillis();
                    int exitCode = JUnitChildProcess.run(classDir, pruebas);
                    millis = System.currentTimeMillis() - start;
                    
                    status = (exitCode == 0) ? MutationStatus.SURVIVED : MutationStatus.KILLED;
                }
                
                resultados.add(new MutationResult(mutantId, op.getNombre(), punto.line(),
                        punto.original() + " -> " + punto.replacement(), status, millis));
            }
        }
        
        // 8. Generar Informe
        System.out.printf("%-10s %-10s %-20s %-15s\n", "Mutante", "Línea", "Operador", "Estado");
        System.out.println("------------------------------------------------------------");
        
        int totalValidos = 0, killed = 0, survived = 0;
        
        for (MutationResult r : resultados) {
            System.out.printf("%-10s %-10d %-20s %-15s\n", r.id(), r.line(), r.change(), r.status());
            if (r.status() != MutationStatus.NO_COMPILA) {
                totalValidos++;
                if (r.status() == MutationStatus.KILLED) killed++;
                else survived++;
            }
        }
        
        System.out.println("\nResumen MiniMutJava:");
        System.out.println("Mutantes generados válidos: " + totalValidos);
        System.out.println("Mutantes eliminados (KILLED): " + killed);
        System.out.println("Mutantes supervivientes (SURVIVED): " + survived);
        
        double score = (totalValidos > 0) ? (killed * 100.0 / totalValidos) : 0;
        System.out.printf("Mutation score: %.2f%%\n", score);
    }
}