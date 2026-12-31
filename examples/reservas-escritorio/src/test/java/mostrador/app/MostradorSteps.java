package mostrador.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import java.util.concurrent.TimeoutException;
import mostrador.ClubDePrueba;

/** Pasos de los escenarios. Usan la ventana como una persona, sin pantalla. */
public class MostradorSteps {

    private static final String PROBLEMA = "No se pudo leer reservas.txt";

    private final Mostrador mostrador = new Mostrador();

    @After
    public void cerrar() throws TimeoutException {
        Mostrador.cerrar();
    }

    @Given("un club con cancha-1 y cancha-2, abierto de 8 a 12")
    public void club() {
        assertEquals(List.of("cancha-1", "cancha-2"), ClubDePrueba.OFERTA.canchas());
        assertEquals(8, ClubDePrueba.OFERTA.abre());
        assertEquals(12, ClubDePrueba.OFERTA.cierra());
    }

    @Given("que son las 09:30 del 15\\/03\\/2027")
    public void ahora() {
        assertEquals("2027-03-15T09:30:00Z", ClubDePrueba.RELOJ.instant().toString());
    }

    @Given("que hoy {string} está reservada de {string} a {string} por {string}")
    @When("otra persona reserva hoy {string} de {string} a {string} a nombre de {string}")
    public void otraReserva(String cancha, String desde, String hasta, String nombre) {
        mostrador.club.reservar(cancha, desde, hasta, nombre);
    }

    @Given("que las reservas no se pueden leer ni guardar")
    @When("las reservas dejan de poder leerse y guardarse")
    public void falla() {
        mostrador.club.fallar(PROBLEMA);
    }

    @When("abro la ventana")
    public void abrir() throws TimeoutException {
        mostrador.abrir();
    }

    @When("elijo la cancha {string} y el día {string}")
    public void elegirCanchaYDia(String cancha, String dia) {
        mostrador.elegirCancha(cancha);
        mostrador.escribirDia(dia);
    }

    @When("elijo las {string}")
    public void elegir(String hora) {
        mostrador.elegirHora(hora);
    }

    @When("confirmo las {string} para {string} y el guardado demora")
    public void pedir(String hora, String nombre) {
        mostrador.elegirHora(hora);
        mostrador.escribirNombre(nombre);
        mostrador.confirmar();
    }

    @When("elijo las {string}, escribo {string} y confirmo")
    public void reservar(String hora, String nombre) {
        pedir(hora, nombre);
        mostrador.esperar();
    }

    @When("elijo las {string} y confirmo")
    public void reintentar(String hora) {
        mostrador.elegirHora(hora);
        mostrador.confirmar();
        mostrador.esperar();
    }

    @When("el guardado termina")
    public void terminar() {
        mostrador.esperar();
    }

    @When("el problema se resuelve y actualizo")
    public void resolver() {
        mostrador.club.fallar("");
        mostrador.actualizar();
    }

    @Then("veo los horarios:")
    public void horarios(List<String> esperados) {
        assertEquals(esperados, mostrador.horarios());
    }

    @Then("el horario de las {string} dice {string}")
    public void horario(String hora, String esperado) {
        assertEquals(esperado, mostrador.hora(hora).getText());
    }

    @Then("veo el mensaje {string}")
    public void mensaje(String esperado) {
        assertEquals(esperado, mostrador.texto("mensaje"));
    }

    @Then("veo el aviso {string}")
    public void aviso(String esperado) {
        assertEquals(esperado, mostrador.texto("aviso-agenda"));
        assertEquals(List.of(), mostrador.horarios());
    }

    @Then("el nombre sigue siendo {string}")
    public void nombre(String esperado) {
        assertEquals(esperado, mostrador.nombre());
    }

    @Then("no puedo elegir las {string} ni las {string}")
    public void noElegibles(String una, String otra) {
        assertTrue(mostrador.hora(una).isDisabled());
        assertTrue(mostrador.hora(otra).isDisabled());
    }

    @Then("no puedo confirmar")
    public void noConfirmable() {
        assertTrue(mostrador.botonConfirmar().isDisabled());
    }

    @Then("puedo confirmar")
    public void confirmable() {
        assertFalse(mostrador.botonConfirmar().isDisabled());
    }

    @Then("puedo escribir otro día")
    public void otroDia() {
        mostrador.escribirDiaSinEsperar("16/03/2027");
        assertEquals("16/03/2027", mostrador.dia());
    }
}
