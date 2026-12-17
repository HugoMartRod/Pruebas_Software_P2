# Pruebas de Software, Práctica 2

> Práctica de la asignatura **Pruebas de Software** (UAM, curso 2026-27). Es un trabajo académico sobre un caso de estudio (un carrito de la compra en Java), no un proyecto de producción.

**Qué se trabaja:** pruebas unitarias con JUnit, pruebas combinatorias, cobertura con JaCoCo y pruebas de mutación con PITest, MiniMutJava, LittleDarwin y Major.


Requisitos: Java 21, Maven, Python 3 (LittleDarwin), Docker (Major), Eclipse con Wodel-Test (Apartado 7.4).
Todos los comandos se ejecutan desde `src/carrito/`.

| Qué | Comando |
| :- | :- |
| Pruebas JUnit 6 | `mvn -Pjunit6 test` |
| JUnit Launcher (Apartado 5) | `bash run-junitlauncher.sh` |
| JaCoCo, pruebas manuales | `mvn -Pjunit6,coverage-manual clean test` (informe en `target/site/jacoco-manual`) |
| JaCoCo, pruebas combinatorias | `mvn -Pjunit6,coverage-combinatorial clean test` (`target/site/jacoco-combinatorial`) |
| JaCoCo, conjunto completo | `mvn -Pjunit6,coverage-all clean test` (`target/site/jacoco-all`) |
| MiniMutJava | `bash run-minimut.sh` |
| PITest | `mvn -Pjunit6,pitest clean test` (informe en `target/pit-reports/index.html`) |
| LittleDarwin | `python3 -m pip install littledarwin==0.11.0` y después `bash run-littledarwin.sh` (resultados en `LittleDarwinResults/`) |
| Major | `bash build-major-docker.sh` y después `bash run-major-docker.sh analyze` |
| Wodel-Test para Java | Importar `carrito-sut` y `carrito-test` de `carrito-sut.zip` en Eclipse y ejecutar Wodel-Test desde el menú del proyecto |

Notas:
- Las pruebas añadidas en el Apartado 7.5 están en `src/carrito/test/carrito/CarritoCompraMutationTest.java`.
- Con `coverage-all` solo se miden las pruebas manuales y combinatorias. Para incluir las nuevas:
  `mvn -Pjunit6,coverage-all -Dtest='CarritoCompraManualTest,CarritoCompraCombinatorialTest,CarritoCompraMutationTest' clean test`.
- Ejecutar `mvn clean` antes de PITest: si quedan clases de `test-major` compiladas, PIT también las muta.

Estructura: `src/carrito/` (proyecto Maven y `carrito-sut.zip` para Wodel-Test), `results/` (informes de JaCoCo, PITest,
LittleDarwin, Major y MiniMutJava) y `doc/memoria.pdf`.
