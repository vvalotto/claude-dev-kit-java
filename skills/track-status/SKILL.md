---
name: track-status
description: Muestra en qué fase está la historia en curso y cuánto tiempo lleva.
disable-model-invocation: true
allowed-tools: Bash(.claude/kit track *)
---

# track-status

Ejecutá desde la raíz del proyecto:

```bash
.claude/kit track status
```

Mostrá la salida completa, sin recalcular ni redondear los tiempos. Si está en pausa, agregá que se reanuda con `/track-resume`.

Si informa que no hay tracking en curso, decile al usuario que se inicia con `/implement-us US-XXX`.

Si el comando falla por otro motivo, mostrá su mensaje. No edites a mano los archivos de `.claude/tracking/`.
