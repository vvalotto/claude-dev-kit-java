package io.github.vvalotto.claudedevkit;

import java.util.Optional;
import picocli.CommandLine.IVersionProvider;

/** Versión del programa, que se escribe en el JAR al compilarlo. */
public final class Version implements IVersionProvider {

    @Override
    public String[] getVersion() {
        return new String[] {"kit " + number()};
    }

    /**
     * Informa el número de versión.
     *
     * @return versión escrita en el JAR
     */
    public static String number() {
        return Optional.ofNullable(Version.class.getPackage().getImplementationVersion())
                .orElse("sin empaquetar");
    }
}
