---
name: track-pause
description: Pausa la medición del tiempo de la historia en curso.
argument-hint: "[motivo]"
disable-model-invocation: true
allowed-tools: Bash(.claude/kit track *)
---

# track-pause

Motivo recibido: $ARGUMENTS

Ejecutá desde la raíz del proyecto:

```bash
.claude/kit track pause "{motivo}"
```

Si no vino ningún motivo, ejecutalo sin ese argumento; no hace falta preguntarlo. Si el motivo tiene comillas, escapalas.

Mostrá la confirmación. El tiempo en pausa no se cuenta como efectivo; para seguir se usa `/track-resume`.

Si informa que ya está en pausa, decíselo al usuario: no hay nada que hacer. Si informa que no hay tracking en curso, decile al usuario que se inicia con `/implement-us US-XXX`.

Si el comando falla por otro motivo, mostrá su mensaje. No edites a mano los archivos de `.claude/tracking/`.
