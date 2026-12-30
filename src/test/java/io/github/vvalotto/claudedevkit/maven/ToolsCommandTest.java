package io.github.vvalotto.claudedevkit.maven;

import io.github.vvalotto.claudedevkit.KitRunner;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ToolsCommandTest {

    private static final String MODULE =
            """
            <project>
              <dependencies>
                <dependency><artifactId>junit-jupiter</artifactId></dependency>
              </dependencies>
              <build><plugins>
                <plugin><artifactId>jacoco-maven-plugin</artifactId></plugin>
                <plugin><artifactId>maven-failsafe-plugin</artifactId></plugin>
              </plugins></build>
            </project>
            """;

    @TempDir private Path project;
    private KitRunner kit;

    @BeforeEach
    void prepare() throws IOException {
        kit = new KitRunner(project, Clock.systemUTC());
        kit.write("pom.xml", "<project><modules><module>a</module></modules></project>");
        kit.write("a/pom.xml", MODULE);
        kit.write("mvnw", "");
        kit.write("mvnw.cmd", "");
        kit.write(".claude/lib/codeguard.jar", "");
    }

    @Test
    void pasaSiEstaTodoEnAlgunModulo() {
        kit.passes("Entorno listo: 2 pom.xml", "tools");
    }

    @ParameterizedTest
    @ValueSource(strings = {"spring-boot-starter-webmvc-test", "spring-boot-starter-data-jpa-test"})
    void reconoceElJUnitQueTraeSpring(String dependencia) throws IOException {
        kit.write("a/pom.xml", MODULE.replace("junit-jupiter", dependencia));
        kit.passes("✅ JUnit", "tools");
    }

    @Test
    void cucumberSeExigeSoloConBdd() throws IOException {
        kit.fails("❌ Cucumber", "tools", "--bdd");
        kit.write(
                "a/pom.xml",
                MODULE.replace("junit-jupiter", "cucumber-junit-platform-engine"));
        kit.fails("❌ JUnit", "tools", "--bdd");
    }

    @Test
    void elTestDeCapasSeExigeSiLoPideElPerfil() throws IOException {
        kit.write(".claude/config.json", "{\"profile\": \"hexagonal\"}");
        kit.write(
                ".claude/skills/implement-us/customizations/hexagonal.json",
                "{\"test_framework_config\": {\"architecture_test\": \"ArquitecturaTest\"}}");
        kit.fails("❌ ArchUnit", "tools");
        kit.write(
                "a/pom.xml",
                MODULE.replace(
                        "</dependencies>",
                        "<dependency><artifactId>archunit-junit6</artifactId></dependency>"
                                + "</dependencies>"));
        kit.fails("❌ ArquitecturaTest", "tools");
        kit.write("a/src/test/java/club/ArquitecturaTest.java", "");
        kit.passes("✅ ArquitecturaTest", "tools");
    }

    @Test
    void informaCadaHerramientaQueFalta() throws IOException {
        kit.write("a/pom.xml", "<project/>");
        kit.fails("Faltan 3 herramienta(s)", "tools");
    }

    @Test
    void informaUnPomInvalido() throws IOException {
        kit.write("a/pom.xml", "<project>");
        kit.fails("no es un XML válido", "tools");
    }

    @Test
    void informaUnModuloQueNoExiste() throws IOException {
        kit.write("pom.xml", "<project><modules><module>b</module></modules></project>");
        kit.fails("No se pudo leer", "tools");
    }
}
