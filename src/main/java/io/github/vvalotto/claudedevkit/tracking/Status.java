package io.github.vvalotto.claudedevkit.tracking;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Estado de una fase o de una tarea. */
enum Status {
    /** Todavía no empezó. */
    @JsonProperty("pending")
    PENDING("Pendiente"),
    /** Empezó y no terminó. */
    @JsonProperty("in_progress")
    IN_PROGRESS("▶️ En curso"),
    /** Terminó. */
    @JsonProperty("completed")
    COMPLETED("✅ Completada");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    String label() {
        return label;
    }
}
