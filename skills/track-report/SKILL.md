---
name: track-report
description: Muestra el reporte de tiempo de una historia, por fase y por tarea.
argument-hint: "[US-XXX]"
disable-model-invocation: true
allowed-tools: Bash(.claude/kit track *)
---

# track-report

Historia recibida: $ARGUMENTS

Ejecutá desde la raíz del proyecto:

```bash
.claude/kit track report {US_ID}
```

Si no vino ninguna historia, ejecutalo sin ese argumento: usa la que está en curso.

La salida ya está en Markdown: mostrala completa, sin resumirla.

Si la historia no tiene tracking, ofrecé ver las que sí tienen con `/track-history`. Si informa que no hay tracking en curso, decile al usuario que se inicia con `/implement-us US-XXX`.

Si el comando falla por otro motivo, mostrá su mensaje. No edites a mano los archivos de `.claude/tracking/`.
