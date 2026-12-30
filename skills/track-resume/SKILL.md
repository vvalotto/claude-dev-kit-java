---
name: track-resume
description: Reanuda la medición del tiempo después de una pausa.
disable-model-invocation: true
allowed-tools: Bash(.claude/kit track *)
---

# track-resume

Ejecutá desde la raíz del proyecto:

```bash
.claude/kit track resume
```

Mostrá la confirmación, que incluye cuánto duró la pausa.

Si informa que no hay ninguna pausa, la medición ya está corriendo: decíselo al usuario. Si informa que no hay tracking en curso, decile al usuario que se inicia con `/implement-us US-XXX`.

Si el comando falla por otro motivo, mostrá su mensaje. No edites a mano los archivos de `.claude/tracking/`.
