---
name: track-history
description: Muestra todas las historias medidas, con sus tiempos y promedios.
argument-hint: "[--last N]"
disable-model-invocation: true
allowed-tools: Bash(.claude/kit track *)
---

# track-history

Argumentos recibidos: $ARGUMENTS

Ejecutá desde la raíz del proyecto:

```bash
.claude/kit track history
```

Si vino `--last N`, agregalo al comando para mostrar solo las N más recientes.

La salida ya está en Markdown: mostrala completa, sin resumirla.

Si informa que no hay historias medidas, decile al usuario que la primera se inicia con `/implement-us US-XXX`.

Si el comando falla por otro motivo, mostrá su mensaje. No edites a mano los archivos de `.claude/tracking/`.
