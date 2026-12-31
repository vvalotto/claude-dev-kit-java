package sitio.reservas.web;

import club.reservas.api.ReservasApi;
import club.reservas.api.ReservasApi.Alta;
import club.reservas.api.ReservasApi.Dia;
import club.reservas.api.ReservasApi.Respuesta;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Páginas para ver los horarios, reservar y consultar una reserva. */
@Controller
class ReservasController {

    private static final String ERROR = "error";
    private static final String NUMERO = "numero";

    private final ReservasApi reservas;
    private final Oferta oferta;
    private final Clock reloj;

    /**
     * Crea el controlador.
     *
     * @param reservas la entrada al negocio
     * @param oferta las canchas y el horario del club
     * @param reloj la hora del club
     */
    ReservasController(ReservasApi reservas, Oferta oferta, Clock reloj) {
        this.reservas = reservas;
        this.oferta = oferta;
        this.reloj = reloj;
    }

    /**
     * Muestra las horas de una cancha en un día.
     *
     * @param recurso la cancha; si falta, la primera
     * @param fecha el día, como «2027-03-15»; si falta, hoy
     * @return la página, con el código 400 si un dato no es válido
     */
    @GetMapping("/")
    ModelAndView inicio(
            @RequestParam(defaultValue = "") String recurso,
            @RequestParam(defaultValue = "") String fecha) {
        String cancha = recurso.isBlank() ? oferta.canchas().getFirst() : recurso;
        String dia = fecha.isBlank() ? LocalDate.now(reloj).toString() : fecha;
        ModelAndView pagina = conCanchas("reservas/inicio");
        pagina.addObject("recurso", cancha).addObject("fecha", dia);
        if (!oferta.tiene(cancha)) {
            return rechazar(pagina, HttpStatus.BAD_REQUEST, noTiene(cancha));
        }
        Dia agenda = reservas.agenda(cancha, dia);
        if (!agenda.respuesta().aceptada()) {
            return rechazar(pagina, HttpStatus.BAD_REQUEST, agenda.respuesta().texto());
        }
        return pagina.addObject(
                "franjas",
                oferta.franjas(
                        LocalDate.parse(dia), agenda.ocupados(), LocalDateTime.now(reloj)));
    }

    /**
     * Muestra el formulario para reservar.
     *
     * @param form los datos ya elegidos
     * @return la página
     */
    @GetMapping("/reservas/nueva")
    ModelAndView nueva(ReservaForm form) {
        return conCanchas("reservas/nueva").addObject("form", form);
    }

    /**
     * Hace la reserva.
     *
     * @param form lo que se escribió
     * @param redireccion datos para la página siguiente
     * @return la redirección a la reserva, o el formulario con el motivo y el código 422
     */
    @PostMapping("/reservas")
    ModelAndView reservar(ReservaForm form, RedirectAttributes redireccion) {
        if (!oferta.tiene(form.recurso())) {
            return rechazar(
                    nueva(form), HttpStatus.UNPROCESSABLE_CONTENT, noTiene(form.recurso()));
        }
        Alta alta =
                reservas.reservar(
                        form.recurso(), form.fecha(), form.desde(), form.hasta(), form.nombre());
        if (!alta.respuesta().aceptada()) {
            return rechazar(
                    nueva(form), HttpStatus.UNPROCESSABLE_CONTENT, alta.respuesta().texto());
        }
        redireccion.addAttribute(NUMERO, alta.numero()).addFlashAttribute("nueva", true);
        return new ModelAndView("redirect:/reservas/{numero}");
    }

    /**
     * Muestra el formulario para consultar una reserva, o la reserva si ya se escribió su número.
     *
     * @param numero lo que se escribió; vacío la primera vez
     * @return la página, con el código 404 si no existe
     */
    @GetMapping("/reservas")
    ModelAndView consulta(@RequestParam(defaultValue = "") String numero) {
        return numero.isBlank() ? new ModelAndView("reservas/consulta") : ver(numero.strip());
    }

    /**
     * Muestra una reserva.
     *
     * @param numero el que se recibió al reservar
     * @return la página, o el formulario de consulta con el código 404 si no existe
     */
    @GetMapping("/reservas/{numero}")
    ModelAndView ver(@PathVariable String numero) {
        Respuesta respuesta = reservas.ver(numero);
        if (!respuesta.aceptada()) {
            ModelAndView pagina = new ModelAndView("reservas/consulta", NUMERO, numero);
            return rechazar(pagina, HttpStatus.NOT_FOUND, respuesta.texto());
        }
        return new ModelAndView("reservas/reserva", NUMERO, numero)
                .addObject("datos", respuesta.texto());
    }

    private ModelAndView conCanchas(String vista) {
        return new ModelAndView(vista, "canchas", oferta.canchas());
    }

    private static ModelAndView rechazar(ModelAndView pagina, HttpStatus codigo, String motivo) {
        pagina.setStatus(codigo);
        return pagina.addObject(ERROR, motivo);
    }

    private static String noTiene(String cancha) {
        return "El club no tiene «" + cancha + "»";
    }
}
