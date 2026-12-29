# 0004. La calidad se mide con Software Limpio para Java

- **Fecha:** 2026-12-29
- **Estado:** Aceptada

## Contexto

La Fase 7 del kit base usa CodeGuard como primera opción y `pylint` y `radon` como respaldo. [Software Limpio para Java](https://github.com/vvalotto/software_limpio_java) ya ofrece los tres agentes como JAR con salida JSON.

## Decisión

| Agente | Cuándo se ejecuta | Efecto |
| --- | --- | --- |
| CodeGuard | En la Fase 7 de cada historia, sobre los archivos del plan | Puede rechazar la fase |
| DesignReviewer | Al final de cada iteración, fuera de `/implement-us` | Los críticos se resuelven o se aceptan antes de cerrar la iteración |
| ArchitectAnalyst | Al cerrar el sprint, fuera de `/implement-us` | Informa tendencias; nunca bloquea |

- CodeGuard es un requisito de `/implement-us` y no hay herramienta de respaldo.
- `kit quality` decide leyendo el JSON, porque CodeGuard termina con código 0 aunque haya hallazgos o el análisis quede incompleto.
- Los umbrales viven en `softwarelimpio.toml`.

## Consecuencias

- El kit no integra PMD, Checkstyle ni SpotBugs por su cuenta.
- Una historia puede terminar con problemas de diseño que recién aparecen al final de la iteración. Es deliberado: varias verificaciones de DesignReviewer comparan clases entre sí y necesitan el código completo.
- Dentro de una historia, la seguridad se revisa solo con las reglas básicas de CodeGuard. SpotBugs corre con DesignReviewer.
- La v0.1.0 no mide la complejidad del constructor compacto de un `record`: se toma de JaCoCo.
- ArchitectAnalyst mide líneas y no ramas: la cobertura de ramas también sale de JaCoCo.
- ArchitectAnalyst no controla qué bibliotecas usa el dominio: cada perfil trae sus reglas de ArchUnit.
