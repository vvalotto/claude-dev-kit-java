# 0002. Un solo programa, escrito en Java

- **Fecha:** 2026-12-29
- **Estado:** Aceptada

## Contexto

El kit base usa programas en Python para instalar, medir el tiempo y verificar cada fase. Pedirle Python a un equipo Java agrega un requisito ajeno a su trabajo.

## Decisión

Esas funciones se portan a Java y se distribuyen en un único ejecutable, `kit.jar`, con un subcomando por función. Las fases y los skills hablan solo con ese programa.

## Consecuencias

- Quien usa el kit necesita nada más que el JDK.
- Hay que portar unas 4.500 líneas de Python. Los tests del kit base sirven como especificación.
- La herramienta de construcción aparece en un solo lugar, así que cambiarla no obliga a tocar las fases.
