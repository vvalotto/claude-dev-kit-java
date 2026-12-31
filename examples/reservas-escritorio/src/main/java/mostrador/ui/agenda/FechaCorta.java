package mostrador.ui.agenda;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.function.Supplier;

/** Escribe y lee un día como «15/03/2027». */
final class FechaCorta {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter COMPLETO = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    private FechaCorta() {}

    static String texto(LocalDate dia) {
        return dia == null ? "" : COMPLETO.format(dia);
    }

    /** Lo escrito, o el día anterior si no es una fecha. */
    static LocalDate dia(String texto, Supplier<LocalDate> anterior) {
        try {
            return LocalDate.parse(texto.strip(), FORMATO);
        } catch (DateTimeParseException error) {
            return anterior.get();
        }
    }
}
