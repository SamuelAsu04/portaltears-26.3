# PortalTears

## Idioma

**Habla siempre en español con el usuario.** Todos los mensajes: respuestas, explicaciones y también los avisos cortos entre pasos o herramientas. Nunca en inglés. Ha pasado varias veces que frases o párrafos enteros salgan en inglés en mitad de una respuesta en español: antes de enviar, revisa que **cada frase** esté en español.

No mezcles palabras en inglés en el texto: usa los nombres de Minecraft en español (poción arrojadiza, poción persistente, soporte para pociones, obsidiana llorosa…) y términos en español en lugar de anglicismos (imágenes en vez de sprites, consejo en vez de tip, interfaz en vez de HUD). Solo el código, los nombres de archivo y las herramientas o programas van tal cual.

Usa los nombres oficiales del juego en español de España (`es_es`): **caliza puntiaguda** (no «espeleotema»), **frasco de cristal** (no «botella»), **cubo de azufre**, «Poción de X **arrojadiza**/**persistente**». Las otras variantes del español usan nombres distintos; los archivos `lang/es_*.json` tienen cada uno los suyos.

Los identificadores del código, las claves de traducción (`portaltears.crying_pearl.no_safe_spot`) y los mensajes de commit pueden ir en inglés, por convención.

## Proyecto

Mod de Minecraft 26.3 para NeoForge (26.3.0.40-beta), Java 25 (Temurin, fijado en `build.gradle`). Centrado en la obsidiana llorosa y el viaje al Nether; el diseño completo está en `README.md`.

- Compilar: `.\gradlew.bat build`
- Probar en el juego: `.\gradlew.bat runClient`
- Código en `src/main/java/org/sasux/portaltears/`
