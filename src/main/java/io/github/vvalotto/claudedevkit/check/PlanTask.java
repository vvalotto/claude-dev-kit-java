package io.github.vvalotto.claudedevkit.check;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

/** Tarea de un plan. */
final class PlanTask {

    private static final Pattern NO_CONTRACT =
            Pattern.compile("ninguno\\s*[—-]\\s*\\S.*", Pattern.CASE_INSENSITIVE);

    private final int number;
    private final String name;
    private final int line;
    private final boolean done;
    private final Set<Integer> covers = new TreeSet<>();
    private final List<String> files = new ArrayList<>();
    private String contract;
    private int signatures;

    PlanTask(int number, String name, int line, boolean done) {
        this.number = number;
        this.name = name;
        this.line = line;
        this.done = done;
    }

    int number() {
        return number;
    }

    String name() {
        return name;
    }

    boolean done() {
        return done;
    }

    Set<Integer> covers() {
        return Set.copyOf(covers);
    }

    List<String> files() {
        return List.copyOf(files);
    }

    void cover(int criterion) {
        covers.add(criterion);
    }

    void addFile(String file) {
        files.add(file);
    }

    void startContract(String inline) {
        contract = inline;
    }

    void addSignature() {
        signatures++;
    }

    void check(List<String> problems) {
        String label = "T" + number + " (línea " + line + "): ";
        if (contract == null) {
            problems.add(label + "falta «Contrato:»");
        } else if (contract.isEmpty() && signatures == 0) {
            problems.add(
                    label + "«Contrato:» vacío; listá las firmas o escribí «ninguno — motivo»");
        } else if (!contract.isEmpty() && !NO_CONTRACT.matcher(contract).matches()) {
            problems.add(
                    label + "«Contrato:» debe listar las firmas debajo o decir «ninguno — motivo»");
        }
        if (covers.isEmpty()) {
            problems.add(label + "falta «Cubre: ACn»");
        }
    }
}
