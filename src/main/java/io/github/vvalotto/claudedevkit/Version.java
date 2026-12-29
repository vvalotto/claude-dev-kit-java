package io.github.vvalotto.claudedevkit;

import java.util.Optional;
import picocli.CommandLine.IVersionProvider;

/** Versión del programa, que se escribe en el JAR al compilarlo. */
final class Version implements IVersionProvider {

    @Override
    public String[] getVersion() {
        String version =
                Optional.ofNullable(Version.class.getPackage().getImplementationVersion())
                        .orElse("sin empaquetar");
        return new String[] {"kit " + version};
    }
}
