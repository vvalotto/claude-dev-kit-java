package servicio.suscripciones.frameworks.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import servicio.suscripciones.entities.Email;
import servicio.suscripciones.entities.Plan;
import servicio.suscripciones.entities.Suscripcion;
import servicio.suscripciones.entities.SuscripcionYaCancelada;
import servicio.suscripciones.usecases.ports.EmailConSuscripcion;

/** Las suscripciones en una base real, con las tablas que crea la migración. */
@SpringBootTest
class SuscripcionesJpaIT {

    private static final LocalDate LUNES = LocalDate.of(2027, 3, 15);

    private final SuscripcionesJpa suscripciones;
    private final SuscripcionJpaRepository filas;

    @Autowired
    SuscripcionesJpaIT(SuscripcionesJpa suscripciones, SuscripcionJpaRepository filas) {
        this.suscripciones = suscripciones;
        this.filas = filas;
    }

    @BeforeEach
    void vaciar() {
        filas.deleteAll();
    }

    @Test
    void leeLoQueGuardo() {
        long id = agregar("ana@mail.com").id();

        assertIgual(new Suscripcion(id, ana(), Plan.PREMIUM, LUNES, null), leer(id));
    }

    @Test
    void unaQueNoExisteNoApareceNiFalla() {
        assertEquals(Optional.empty(), suscripciones.buscar(999));
    }

    @Test
    void guardaLaBaja() {
        Suscripcion suscripcion = agregar("ana@mail.com");
        suscripcion.cancelar(LUNES.plusDays(1));

        suscripciones.guardarBaja(suscripcion);

        long id = suscripcion.id();
        assertIgual(
                new Suscripcion(id, ana(), Plan.PREMIUM, LUNES, LUNES.plusDays(1)), leer(id));
    }

    @Test
    void admiteUnaSolaActivaPorEmail() {
        Suscripcion primera = agregar("ana@mail.com");
        agregar("eva@mail.com");

        assertThrows(EmailConSuscripcion.class, () -> agregar("ana@mail.com"));

        primera.cancelar(LUNES);
        suscripciones.guardarBaja(primera);
        assertNotEquals(primera.id(), agregar("ana@mail.com").id());
    }

    @Test
    void siOtroLaCanceloAntesConservaEsaBaja() {
        long id = agregar("ana@mail.com").id();
        Suscripcion una = leer(id);
        Suscripcion otra = leer(id);
        una.cancelar(LUNES);
        otra.cancelar(LUNES.plusDays(1));
        suscripciones.guardarBaja(una);

        assertThrows(SuscripcionYaCancelada.class, () -> suscripciones.guardarBaja(otra));

        assertEquals(LUNES, leer(id).baja());
    }

    @Test
    void deVariosALaVezVaUnoSolo() throws InterruptedException {
        assertEquals(
                Collections.nCopies(7, EmailConSuscripcion.class),
                erroresDeOchoALaVez(() -> agregar("ana@mail.com")));

        long id = filas.findAll().getFirst().aSuscripcion().id();
        assertEquals(
                Collections.nCopies(7, SuscripcionYaCancelada.class),
                erroresDeOchoALaVez(
                        () ->
                                suscripciones.guardarBaja(
                                        new Suscripcion(id, ana(), Plan.PREMIUM, LUNES, LUNES))));
    }

    private static List<Class<?>> erroresDeOchoALaVez(Runnable accion)
            throws InterruptedException {
        Queue<Class<?>> errores = new ConcurrentLinkedQueue<>();
        List<Thread> personas =
                IntStream.range(0, 8)
                        .mapToObj(
                                i ->
                                        Thread.startVirtualThread(
                                                () -> {
                                                    try {
                                                        accion.run();
                                                    } catch (RuntimeException error) {
                                                        errores.add(error.getClass());
                                                    }
                                                }))
                        .toList();
        for (Thread persona : personas) {
            persona.join();
        }
        return List.copyOf(errores);
    }

    private Suscripcion agregar(String email) {
        return suscripciones.agregar(
                Suscripcion.nueva(new Email(email), Plan.PREMIUM, LUNES));
    }

    private Suscripcion leer(long id) {
        return suscripciones.buscar(id).orElseThrow();
    }

    private static Email ana() {
        return new Email("ana@mail.com");
    }

    private static void assertIgual(Suscripcion esperada, Suscripcion leida) {
        assertEquals(datos(esperada), datos(leida));
    }

    private static String datos(Suscripcion una) {
        return una.id() + " " + una.email() + " " + una.plan() + " " + una.alta() + " "
                + una.baja();
    }
}
