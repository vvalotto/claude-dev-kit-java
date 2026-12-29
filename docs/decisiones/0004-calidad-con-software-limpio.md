# 0004. La calidad se mide con Software Limpio para Java

- **Fecha:** 2026-12-29
- **Estado:** Aceptada

## Contexto

La Fase 7 del kit base usa CodeGuard como primera opción y `pylint` y `radon` como respaldo. [Software Limpio para Java](https://github.com/vvalotto/software_limpio_java) ya ofrece los tres agentes como JAR con salida JSON.

## Decisión

- CodeGuard y DesignReviewer se ejecutan en la Fase 7. Son un requisito y no hay herramienta de respaldo.
- ArchitectAnalyst se usa al cerrar el sprint, fuera de `/implement-us`, y no bloquea una historia.
- `kit quality` decide leyendo el JSON, porque CodeGuard termina con código 0 aunque haya hallazgos o el análisis quede incompleto.
- Los umbrales viven en `softwarelimpio.toml`.

## Consecuencias

- El kit no integra PMD, Checkstyle ni SpotBugs por su cuenta.
- La v0.1.0 no mide la complejidad del constructor compacto de un `record`: se toma de JaCoCo.
- ArchitectAnalyst mide líneas y no ramas: la cobertura de ramas también sale de JaCoCo.
- ArchitectAnalyst no controla qué bibliotecas usa el dominio: cada perfil trae sus reglas de ArchUnit.
