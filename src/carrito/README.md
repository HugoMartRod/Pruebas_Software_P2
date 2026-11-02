# Proyecto Java - Práctica 2

Este proyecto Maven contiene el sistema bajo prueba `CarritoCompra` y la infraestructura
de apoyo necesaria para desarrollar los Apartados 1 a 6, ejecutar PITest en
el Apartado 7.1, LittleDarwin en el Apartado 7.2 y Major en el Apartado 7.3
de la Práctica 2 de **Pruebas de Software**.

Para el Apartado 7.4 se proporciona un paquete ZIP específico, carrito-sut.zip, que contiene dos proyectos Eclipse Java independientes: carrito-sut y carrito-test:

- `carrito-sut.zip`: paquete zip que contiene el proyecto Java con el sistema bajo prueba `carrito-sut` y la batería de pruebas para Wodel-Test `carrito-test`.

Este zip con estos dos proyectos son recursos específicos de Wodel-Test y no forman parte del
proyecto Maven principal.

## Requisitos

- Java 21.
- Maven.
- Python 3 para ejecutar LittleDarwin.
- LittleDarwin instalado en el entorno Python utilizado para el Apartado 7.2.
- Eclipse con soporte para Java 21 y Maven (m2e), si se utiliza Eclipse.
- Wodel-Test para Java instalado en un entorno Eclipse compatible para el Apartado 7.4.
- El paquete independiente `carrito-sut.zip` para el experimento de Wodel-Test.

## Importación en Eclipse

Se recomienda importar el proyecto como proyecto Maven:

`File > Import > Maven > Existing Maven Projects`

Seleccionar la carpeta `carrito` y completar la importación.

Si el proyecto ya se encuentra importado en el workspace, puede ser necesario
ejecutar:

`Right click sobre el proyecto > Maven > Update Project...`

## Estructura del proyecto

El proyecto conserva deliberadamente una estructura sencilla compatible con
Eclipse:

- `src/`: código Java de producción.
- `test/`: pruebas JUnit 5/6 y código de apoyo para Launcher y MiniMutJava.
- `test-major/`: pruebas de compatibilidad JUnit 4 utilizadas exclusivamente
  con Major.
- `resources/`: casos ACTS/PICT y otros recursos auxiliares.

El fichero `pom.xml` configura Maven para utilizar directamente esta estructura,
sin reorganizar el proyecto como `src/main/java` y `src/test/java`.

## Clases principales

- `CarritoCompra`: sistema bajo prueba (SUT). No modificar salvo que el enunciado
  indique expresamente trabajar con una copia temporal.
- `CasoAbstracto`: representa un caso abstracto procedente de ACTS/PICT.
- `CasoConcreto`: representa la materialización concreta de un caso abstracto.
- `LectorCasos`: carga ficheros TSV/CSV con casos combinatorios.
- `AdaptadorCasos`: implementación de apoyo que debe reutilizarse o adaptarse
  según el modelo combinatorio empleado en la Práctica 1.
- `OperacionCarrito`: representa operaciones concretas sobre el carrito.
- `OraculoCarrito`: calcula de manera independiente el comportamiento esperado.
- `EjecutarCasos`: ejecuta los casos concretos y compara el resultado observado
  con el esperado.

## Comprobación inicial

Desde la raíz del proyecto:

```bash
mvn test
```

También pueden utilizarse explícitamente los perfiles de JUnit:

```bash
mvn -Pjunit5 test
mvn -Pjunit6 test
```

La configuración principal de la práctica utiliza JUnit 6.

## Ejecución de los casos combinatorios

Programa principal:

`carrito.EjecutarCasos`

Ejemplo de argumento:

`resources/casos/casos_demo.tsv`

Los ficheros generados por ACTS o PICT pueden utilizarse del mismo modo. La
materialización de los valores abstractos debe ser determinista y estar
documentada en la memoria.

## Cobertura con JaCoCo

Para el Apartado 3 se proporcionan tres perfiles independientes:

```bash
mvn clean
mvn -Pjunit6,coverage-manual test
mvn -Pjunit6,coverage-combinatorial test
mvn -Pjunit6,coverage-all test
```

Los informes se generan respectivamente en:

- `target/site/jacoco-manual/`
- `target/site/jacoco-combinatorial/`
- `target/site/jacoco-all/`

Cada informe JaCoCo se limita al SUT `carrito.CarritoCompra` y a sus clases
internas (`carrito/CarritoCompra*`). De este modo, los porcentajes de cobertura
de líneas y ramas no incluyen las clases auxiliares del proyecto.

Para conservar simultáneamente los tres informes, se recomienda ejecutar
`mvn clean` una sola vez antes de las tres ejecuciones anteriores.

## Ejecución programática con JUnit Launcher

El Apartado 5 utiliza la **JUnit Platform Launcher API** para descubrir y
ejecutar programáticamente una o varias clases de prueba. La clase principal
proporcionada es:

`carrito.launcher.LanzadorJUnitCLI`

Antes de ejecutarla, compila el proyecto y las pruebas:

```bash
mvn -Pjunit6 test-compile
```


## Ejecución de MiniMutJava

El Apartado 6 utiliza la herramienta simplificada **MiniMutJava** para comprender
el funcionamiento básico del *mutation testing*. La clase principal es:

`carrito.minimut.MiniMutJava`

La herramienta debe:

1. localizar los puntos de mutación en `CarritoCompra.java`;
2. generar un mutante independiente para cada punto identificado;
3. compilar cada mutante;
4. ejecutar sobre él la batería JUnit utilizando el mecanismo desarrollado con
   la JUnit Platform Launcher API;
5. clasificar el resultado como:
   - `KILLED`: alguna prueba falla;
   - `SURVIVED`: todas las pruebas pasan;
   - `NO_COMPILA`: el mutante no puede compilarse.

Los operadores mínimos requeridos son:

- `+` → `-`
- `<=` → `<`
- `==` → `!=`

Para preparar el proyecto y generar el classpath necesario para ejecutar las
pruebas sobre los mutantes:

```bash
mvn -Pjunit6,minimut test-compile
```

Para la ejecución mediante scripts (Windows o Ubuntu):
```
run-junitlauncher.bat / .sh
run-minimut.bat / .sh
```

## Mutation testing con PITest

El perfil `pitest` configura PITest para analizar exclusivamente el SUT
`carrito.CarritoCompra*` utilizando las pruebas cuyo nombre coincide con
`carrito.CarritoCompra*Test`.

Antes de ejecutar mutation testing, comprueba que todas las pruebas pasan sobre
el programa original:

```bash
mvn -Pjunit6 test
```

A continuación, ejecuta PITest mediante el perfil Maven:

```bash
mvn -Pjunit6,pitest test
```

Al activar el perfil `pitest`, el objetivo `mutationCoverage` se ejecuta
automáticamente en la fase `test`, una vez compilado el código y las pruebas.

Los informes se generan en:

`target/pit-reports/`

La configuración produce informes HTML y XML, desactiva los directorios
timestamped para mantener una ruta estable, utiliza un único hilo y fija
`mutationThreshold` a `0` para que la práctica no falle por no alcanzar un
porcentaje mínimo de mutantes eliminados.

En el informe deben registrarse, de acuerdo con el enunciado, el número de
mutantes generados, eliminados, supervivientes y sin cobertura, el mutation
score y el tiempo aproximado de ejecución.

Como alternativa, el mismo análisis puede lanzarse directamente con el objetivo
de PITest:

```bash
mvn -Pjunit6,pitest test-compile org.pitest:pitest-maven:mutationCoverage
```


## Mutation testing con LittleDarwin

Para el Apartado 7.2 se proporciona una configuración específica para ejecutar
LittleDarwin sobre el mismo SUT `CarritoCompra` y una batería equivalente de
pruebas JUnit 6. LittleDarwin realiza la mutación sobre código fuente Java y,
por tanto, permite contrastar su funcionamiento con PITest, que utiliza un
mecanismo diferente.

### Instalación

LittleDarwin se ejecuta como módulo de Python. En Ubuntu/Linux puede instalarse,
si es necesario, mediante:

```bash
python3 -m pip install littledarwin
```

En Windows puede utilizarse el intérprete Python configurado en el equipo, por
ejemplo:

```bat
python -m pip install littledarwin
```

Antes de ejecutar el análisis, verifica que LittleDarwin está disponible:

```bash
python3 -m littledarwin --help
```

En Windows puede utilizarse, según la instalación disponible:

```bat
python -m littledarwin --help
```

### SUT y batería de pruebas utilizados

El experimento se limita al fichero:

`src/carrito/CarritoCompra.java`

mediante:

`resources/littledarwin/whitelist.txt`

La batería utilizada para evaluar cada mutante corresponde a las pruebas cuyo
nombre coincide con:

`CarritoCompra*Test`

Antes de generar mutantes debe comprobarse que todas estas pruebas finalizan
correctamente sobre el programa original:

```bash
mvn -Pjunit6 '-Dtest=CarritoCompra*Test' clean test
```

En Windows PowerShell o `cmd.exe` puede utilizarse la forma equivalente
proporcionada por el script de ejecución.

### Ejecución recomendada mediante scripts

Se proporcionan dos scripts para automatizar el experimento completo:

Windows:

```bat
run-littledarwin.bat
```

Ubuntu/Linux:

```bash
chmod +x run-littledarwin.sh
./run-littledarwin.sh
```

Ambos scripts realizan las siguientes operaciones:

1. verifican que el programa original supera la batería de pruebas;
2. eliminan un directorio `LittleDarwinResults/` previo, si existe;
3. generan los mutantes de `CarritoCompra.java`;
4. ejecutan la batería JUnit 6 sobre cada mutante;
5. dejan los resultados generados por LittleDarwin en
   `LittleDarwinResults/`.

### Ejecución manual en Ubuntu/Linux

El mismo proceso puede realizarse manualmente en dos fases.

Generación de mutantes:

```bash
python3 -m littledarwin \
    -m \
    -p src \
    -t . \
    --whitelist resources/littledarwin/whitelist.txt
```

Ejecución de los mutantes:

```bash
python3 -m littledarwin \
    -b \
    -p src \
    -t . \
    --timeout=120 \
    -c "mvn,-Pjunit6,-Dtest=CarritoCompra*Test,clean,test"
```

La separación entre las fases `-m` y `-b` facilita comprobar primero qué
mutantes se han generado antes de ejecutar la batería de pruebas sobre todos
ellos.

El valor `--timeout=120` es un límite de seguridad para cada ejecución y puede
ajustarse si el entorno de laboratorio necesita un valor diferente.

### Resultados que deben analizarse

Los resultados se almacenan bajo:

`LittleDarwinResults/`

Para el Apartado 7.2 deben registrarse y analizarse, como mínimo:

- número de mutantes generados;
- número de mutantes eliminados;
- número de mutantes supervivientes;
- mutation score;
- tiempo aproximado de ejecución;
- tipos de mutaciones observados;
- modo en que LittleDarwin ejecuta el proyecto y su batería de pruebas;
- formato y organización de los resultados;
- principales diferencias observadas respecto a PITest.

No debe esperarse que LittleDarwin y PITest generen exactamente el mismo
número de mutantes ni el mismo mutation score: ambas herramientas pueden
utilizar operadores, filtros y mecanismos de ejecución diferentes.


## Mutation testing con Major

Para el Apartado 7.3 se proporciona una ruta de compatibilidad separada para
Major. El proyecto principal continúa utilizando Java 21 y JUnit 6, mientras
que el análisis con Major se realiza utilizando Java 11 y una batería
funcionalmente equivalente escrita con JUnit 4, disponible en:

```text
test-major/
```

Esta separación evita modificar las pruebas JUnit 6 utilizadas en los
apartados anteriores y permite comparar las distintas herramientas de
*mutation testing* utilizando casos de prueba equivalentes.

La ruta recomendada para ejecutar Major utiliza **Docker**. De este modo, no
es necesario modificar la instalación Java del equipo ni instalar manualmente
Major o configurar `MAJOR_HOME`. La imagen Docker utilizada para el análisis
incorpora el entorno Java 11 y Major necesarios para realizar el experimento.

### Perfil Maven `major`

El fichero `pom.xml` incluye el perfil:

```text
major
```

Este perfil se utiliza para preparar y comprobar la batería de compatibilidad
JUnit 4. En particular:

- cambia la compilación de producción y pruebas a Java 11;
- añade `test-major/` como fuente adicional de pruebas;
- incorpora JUnit 4.13.2 con alcance `test`;
- compila las clases correspondientes a la batería Major;
- fuerza Surefire a utilizar un proveedor compatible con JUnit 4;
- evita ejecutar como parte de esta ruta las pruebas JUnit 6 utilizadas en el
  proyecto principal.

La batería de compatibilidad puede comprobarse mediante:

```bash
mvn -Pmajor clean test
```

Este comando permite verificar que el código de producción y las pruebas de
`test-major/` son compatibles con Java 11 y JUnit 4.

**Este comando no ejecuta el motor de mutación de Major.**

Si se utiliza Eclipse, después de activar el perfil Maven `major` puede ser
necesario ejecutar:

```text
Right click sobre el proyecto > Maven > Update Project...
```

De este modo, `test-major/` queda reconocido como carpeta de código de prueba
cuando el perfil está activo.

### Por qué Major se ejecuta fuera del ciclo Maven

Major integra su mutador en el proceso de compilación de Java y su analizador
de referencia utiliza una extensión de la tarea `junit` de Apache Ant.

Por este motivo, en esta práctica Maven se utiliza para gestionar el proyecto
principal y comprobar la batería de compatibilidad, mientras que el análisis
de mutación de Major se realiza mediante sus propios mecanismos.

Los principales recursos proporcionados son:

```text
resources/major/carrito.mml
resources/major/build-major.xml
test-major/
major-docker-support/
run-major-docker.bat
run-major-docker.ps1
run-major-docker.sh
```

En particular:

- `resources/major/carrito.mml` define los operadores y el alcance de las
  mutaciones;
- `resources/major/build-major.xml` realiza la compilación, la ejecución de la
  batería base y el análisis mediante Major/Ant;
- `test-major/` contiene la batería equivalente de JUnit 4;
- `major-docker-support/` contiene el `Dockerfile`, los scripts de construcción
  de la imagen y la documentación específica del entorno Docker;
- `run-major-docker.*` permite ejecutar el experimento desde Windows o Linux.

### Preparación de la batería JUnit 4

Las pruebas de `test-major/` deben expresar el mismo comportamiento que las
pruebas JUnit 6 desarrolladas para `CarritoCompra`.

La adaptación utiliza las APIs equivalentes de JUnit 4. Por ejemplo:

```text
org.junit.jupiter.api.Test        -> org.junit.Test
org.junit.jupiter.api.BeforeEach  -> org.junit.Before
org.junit.jupiter.api.Assertions  -> org.junit.Assert
```

Las pruebas parametrizadas se implementan utilizando las correspondientes
facilidades de JUnit 4, conservando los mismos casos, operaciones y resultados
esperados que en la batería JUnit 6.

Antes de realizar el análisis de mutación deben cumplirse dos condiciones:

1. la batería JUnit 6 debe ejecutarse correctamente sobre el
   `CarritoCompra` original;
2. la batería JUnit 4 equivalente de `test-major/` debe ejecutarse también
   correctamente sobre ese mismo comportamiento del SUT.

El objetivo no es desarrollar una batería distinta para Major, sino realizar
una traducción de compatibilidad entre JUnit 6 y JUnit 4.

### Ejecución recomendada mediante Docker

La ruta recomendada para este apartado utiliza Docker.

De este modo se encapsulan en un entorno independiente:

```text
Linux
Java 11
Major
Apache Ant
JUnit 4
```

mientras que el proyecto principal puede continuar utilizando Java 21 y
JUnit 6 en el sistema anfitrión.

#### Windows

Es necesario disponer de Docker Desktop configurado para utilizar
contenedores Linux.

La imagen puede construirse desde la raíz del proyecto mediante:

```bat
build-major-docker.bat
```

A continuación puede comprobarse inicialmente el entorno con:

```bat
run-major-docker.bat smoke
```

y realizar posteriormente el análisis completo mediante:

```bat
run-major-docker.bat analyze
```

También se proporciona una versión PowerShell:

```powershell
.\run-major-docker.ps1 smoke
.\run-major-docker.ps1 analyze
```

#### Linux

Con Docker instalado y el servicio disponible, la imagen puede construirse
mediante:

```bash
bash build-major-docker.sh
```

La comprobación inicial puede realizarse con:

```bash
bash run-major-docker.sh smoke
```

y el análisis completo mediante:

```bash
bash run-major-docker.sh analyze
```

La carpeta del proyecto se monta dentro del contenedor como:

```text
/workspace
```

por lo que los resultados generados por Major permanecen disponibles en el
sistema anfitrión al finalizar el contenedor.

### Modos `smoke` y `analyze`

El modo:

```text
smoke
```

sirve para comprobar que la infraestructura es correcta antes de realizar el
experimento completo. Comprueba, entre otros aspectos:

- la disponibilidad de Major;
- la compilación de la configuración MML;
- la compilación del SUT;
- la compilación de la batería JUnit 4;
- la ejecución de las pruebas básicas de compatibilidad.

Estas pruebas de comprobación no forman parte del resultado final de
*mutation testing*.

El modo:

```text
analyze
```

realiza el análisis completo:

1. compila la configuración MML;
2. compila el programa con el mutador de Major;
3. genera los mutantes;
4. compila la batería JUnit 4;
5. ejecuta la batería sobre el programa original;
6. comprueba la cobertura de los mutantes;
7. ejecuta el análisis de mutación;
8. genera los informes correspondientes.

El lanzador comprueba además que las clases finales de prueba no permanezcan
desactivadas mediante `@Ignore`, evitando realizar accidentalmente el análisis
con una batería incompleta.

### Configuración de las mutaciones

El fichero:

```text
resources/major/carrito.mml
```

configura las familias de operadores de mutación utilizadas por Major, entre
ellas operadores aritméticos, relacionales, condicionales, sustitución de
literales y eliminación de determinadas instrucciones.

La configuración restringe las mutaciones al sistema bajo prueba
`CarritoCompra` y a sus clases internas.

De este modo, no se mutan las clases auxiliares de la práctica, como las
utilizadas para:

- cargar casos de prueba;
- transformar casos abstractos;
- construir productos;
- calcular el oráculo independiente.

### Resultados

Los principales resultados del análisis se almacenan en:

```text
target/major/results/
```

Entre los ficheros generados pueden encontrarse:

```text
summary.csv
execution-details.csv
mutant-details.csv
covMap.csv
testMap.csv
```

Los mutantes exportados como código fuente se almacenan en:

```text
target/major/exported-mutants/
```

También pueden generarse ficheros como:

```text
mutants.log
mutants.context
```

que permiten examinar con mayor detalle las mutaciones creadas.

Para el Apartado 7.3 deben registrarse, al menos:

- número de mutantes generados;
- número de mutantes cubiertos, cuando esta información esté disponible;
- número de mutantes eliminados;
- número de mutantes supervivientes;
- *mutation score*;
- tiempo aproximado del análisis;
- operadores de mutación observados;
- organización y formato de los informes;
- información proporcionada por `mutants.log` o los informes equivalentes.

Debe comprobarse siempre que la batería JUnit 4 pasa correctamente sobre el
programa original antes de interpretar los resultados de mutación.

### Interpretación de los resultados

Major distingue entre los mutantes generados y aquellos alcanzados por la
batería de pruebas. Por ello, los informes pueden presentar tanto una medida
considerando todos los mutantes como una medida calculada únicamente sobre
los mutantes cubiertos.

Los estudiantes deben interpretar estas cifras y no limitarse a copiar el
porcentaje presentado por la herramienta.

Tampoco debe esperarse que Major produzca el mismo número de mutantes ni el
mismo *mutation score* que PITest, LittleDarwin, Wodel-Test o MiniMutJava.

Las herramientas pueden diferir en:

- los operadores de mutación disponibles;
- los filtros aplicados;
- el tratamiento de los mutantes no cubiertos;
- el modo de instrumentar el programa;
- el mecanismo utilizado para ejecutar las pruebas;
- la detección de errores o excepciones;
- la organización de los informes.

Por ello, la comparación entre herramientas debe realizarse razonadamente y no
únicamente comparando sus porcentajes de *mutation score*.

## Mutation testing con Wodel-Test para Java

Para el Apartado 7.4 se utiliza el entorno **Wodel-Test para Java**. A diferencia
de PITest y LittleDarwin, este experimento no se realiza directamente sobre el
proyecto Maven principal. Se proporcionan dos proyectos Java para Eclipse
independientes en un paquete ZIP separado:

- `carrito-sut.zip`: contiene los dos proyectos Eclipse Java `carrito-sut`, con el sistema bajo prueba, y `carrito-test`, con la batería JUnit utilizada por Wodel-Test y su referencia al proyecto `carrito-sut`.

La separación entre SUT y pruebas es deliberada y responde al workflow esperado
por el entorno Wodel-Test para Java.

### Preparación de Eclipse

1. Descomprime `carrito-sut.zip`.
2. Importa los proyectos incluidos en este paquete zip carrito-sut y carrito-test mediante:

   `File > Import > General > Existing Projects into Workspace` > Copy projects into workspace

3. Comprueba que los proyectos `carrito-sut` y `carrito-test` aparecen en el
   mismo workspace.
4. Verifica que `carrito-test` puede resolver las clases del proyecto
   `carrito-sut`.
5. Ejecuta la batería original sobre el SUT sin mutar y comprueba que todas las
   pruebas finalizan correctamente.

Estos proyectos son proyectos Eclipse Java específicos para Wodel-Test. No es
necesario convertirlos en proyectos Maven ni añadirlos como carpetas del build
path del proyecto Maven principal.

### Relación con la batería principal

Las pruebas incluidas en `carrito-test` deben ser semánticamente equivalentes a
las pruebas desarrolladas en el proyecto Maven principal para
`CarritoCompra`. La separación física de los proyectos no debe cambiar los
casos de prueba, las operaciones ejercitadas ni los resultados esperados.

Cuando se actualice o complete la batería principal durante la práctica, debe
mantenerse la equivalencia con la batería utilizada en `carrito-test` antes de
realizar el análisis con Wodel-Test.

### Ejecución del experimento

El enunciado del Apartado 7.4 pide utilizar los operadores que consideres desde la página
de preferencias de Wodel-Test.

En Wodel-Test para Java:

1. utiliza `carrito-sut` como proyecto que contiene el SUT;
2. utiliza `carrito-test` como proyecto que contiene la batería de pruebas;
3. selecciona `CarritoCompra` como sistema bajo prueba;
4. selecciona los operadores de mutación que consideres desde las preferencias de Wodel-Test;
5. genera los mutantes;
6. ejecuta la batería de pruebas sobre los mutantes;
7. analiza los resultados proporcionados por Wodel-Test.

Antes de interpretar cualquier mutation score debe comprobarse que la batería
de `carrito-test` ejecuta un número real de pruebas y que todas ellas pasan
sobre el SUT original.

### Resultados que deben registrarse

Para el Apartado 7.4 deben recogerse, como mínimo:

- número de mutantes generados;
- número de mutantes eliminados;
- número de mutantes supervivientes;
- mutation score;
- tiempo aproximado de ejecución.

Además, debe describirse brevemente el workflow seguido por Wodel-Test para
Java desde la selección de operadores y la generación de mutantes hasta la
ejecución de la batería y la presentación de los resultados.

Los valores obtenidos no tienen por qué coincidir con PITest, LittleDarwin,
Major o MiniMutJava, ya que cada herramienta puede aplicar operadores, filtros,
representaciones y mecanismos de ejecución diferentes.

## Recursos adicionales

- `resources/casos/`: ejemplos y ficheros asociados a ACTS/PICT.
- `resources/launcher/`: recursos de apoyo para comprobar la ejecución
  programática de pruebas, incluido el ejemplo defectuoso proporcionado para
  provocar un resultado `FAIL` sin modificar permanentemente el SUT principal.
- `resources/littledarwin/whitelist.txt`: restringe LittleDarwin al SUT
  `CarritoCompra.java`.
- `run-littledarwin.bat`: lanzador del experimento LittleDarwin para Windows.
- `run-littledarwin.sh`: lanzador del experimento LittleDarwin para Ubuntu/Linux.
- `test-major/`: batería equivalente JUnit 4 utilizada por Major.
- `resources/major/`: configuración MML y build Ant de Major.
- `carrito-sut.zip`: paquete zip independiente con los proyectos Java de Eclipse para el SUT y la batería de pruebas de Wodel-Test.

## Importante

No modificar `CarritoCompra.java` salvo en los casos expresamente indicados por
el enunciado y, en particular, cuando se trabaje con una copia temporal.

Los resultados esperados de las pruebas deben calcularse mediante un oráculo
independiente de la implementación interna del SUT.
