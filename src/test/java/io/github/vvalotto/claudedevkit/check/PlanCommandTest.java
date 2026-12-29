package io.github.vvalotto.claudedevkit.check;

import static org.junit.jupiter.api.Assertions.assertFalse;

import io.github.vvalotto.claudedevkit.KitRunner;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PlanCommandTest {

    private static final String PRODUCT = "catalogo/src/main/java/Producto.java";
    private static final String HANDLER = "catalogo/src/main/java/AltaProducto.java";
    private static final String CONTRACT =
            """
              - Contrato:
                - `AltaProducto.ejecutar(String nombre) : void`
                - `AltaProducto.listar() : List<String>`
            """;
    private static final String VALID =
            """
            # Plan de Implementación: US-042 - Alta de producto

            <!-- Plantilla {US_ID}
              - [ ] T9 — ignorada -->

            ## Tareas

            - [ ] T1 — Producto (Value Object)
              - `catalogo/src/main/java/Producto.java`: record inmutable
              - Contrato:
                - `Producto(String nombre)` — lanza `IllegalArgumentException` si está vacío
              - Cubre: AC1
            - [x] T2 — AltaProducto (caso de uso)
              - `catalogo/src/main/java/AltaProducto.java`: coordina el alta
            """
                    + CONTRACT
                    + "  - Cubre: AC1, AC2\n";

    @TempDir private Path project;
    private KitRunner kit;

    @BeforeEach
    void prepare() {
        kit = new KitRunner(project, Clock.systemUTC());
    }

    @Test
    void aceptaUnoValido() throws IOException {
        write(VALID);
        kit.passes("2 tarea(s) para 2 criterio(s)", "plan", "US-042", "--criteria", "2");
    }

    @Test
    void avisaSiNoExiste() {
        kit.fails("US-042-plan.md", "plan", "US-042");
    }

    @Test
    void detectaDatosSinCompletar() throws IOException {
        write(VALID.replace("coordina el alta", "{responsabilidad}"));
        kit.fails("datos sin completar: {responsabilidad}", "plan", "US-042");
        assertFalse(kit.out().contains("US_ID"), kit.out());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {"/reservas/{id}", "/reservas/{reservaId}/cancelar", "/r/{id:[0-9]+}"})
    void unParametroDeRutaWebEstaCompleto(String route) throws IOException {
        write(VALID.replace("coordina el alta", "`GET " + route + "`"));
        kit.passes("2 tarea(s)", "plan", "US-042");
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "`{ruta/Archivo.java}`", "`src/{bc}/Api.java`", "`GET /reservas/{US_ID}`",
                "`/{Nombre del recurso}`", "`{a}/{b}`"
            })
    void loQueSeParaceAUnaRutaNoSeConfunde(String text) throws IOException {
        write(VALID + "\n" + text + "\n");
        kit.fails("datos sin completar", "plan", "US-042");
    }

    @Test
    void exigeTareasNumeradasConElFormato() throws IOException {
        write("# Plan\n");
        kit.fails("no hay ninguna tarea", "plan", "US-042");
        write(VALID.replace("T2 —", "T3 —"));
        kit.fails("seguidas desde T1: T1, T3", "plan", "US-042");
        write(VALID + "- [ ] Otra cosa\n");
        kit.fails("línea 19: tarea sin el formato", "plan", "US-042");
    }

    @Test
    void cadaTareaDeclaraSuContrato() throws IOException {
        write(VALID.replace(CONTRACT, ""));
        kit.fails("T2 (línea 13): falta «Contrato:»", "plan", "US-042");
        write(VALID.replace(CONTRACT, "  - Contrato:\n"));
        kit.fails("«Contrato:» vacío", "plan", "US-042");
        write(VALID.replace(CONTRACT, "  - Contrato: alta y listar\n"));
        kit.fails("debe listar las firmas", "plan", "US-042");
        write(VALID.replace(CONTRACT, "  - Contrato: ninguno\n"));
        kit.fails("debe listar las firmas", "plan", "US-042");
        write(VALID.replace(CONTRACT, "  - Contrato: ninguno — solo cableado\n"));
        kit.passes("2 tarea(s)", "plan", "US-042");
    }

    @Test
    void cadaCriterioNecesitaUnaTarea() throws IOException {
        write(VALID);
        kit.fails("criterios sin tarea: AC3", "plan", "US-042", "--criteria", "3");
        kit.fails("inexistentes (la historia tiene 1): AC2", "plan", "US-042", "--criteria", "1");
        write(VALID.replace("  - Cubre: AC1\n", ""));
        kit.fails("T1 (línea 8): falta «Cubre: ACn»", "plan", "US-042");
    }

    @Test
    void completoExigeTareasMarcadasYArchivosCreados() throws IOException {
        write(VALID);
        kit.write(PRODUCT, "");
        kit.fails("T1: tarea sin completar", "plan", "US-042", "--complete");
        kit.fails("T2: no existe el archivo " + HANDLER, "plan", "US-042", "--complete");
        write(VALID.replace("- [ ] T1", "- [x] T1"));
        kit.write(HANDLER, "");
        kit.passes("todas implementadas", "plan", "US-042", "--complete");
    }

    private void write(String text) throws IOException {
        kit.write("docs/plans/US-042-plan.md", text);
    }
}
