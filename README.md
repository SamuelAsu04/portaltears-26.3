# PortalTears

**PortalTears** es un mod para Minecraft que convierte la **obsidiana llorosa** en la llave del Nether: viaja sin construir portales, consigue obsidiana llorosa con creepers cargados, recoge sus lágrimas en un caldero para obtener la **Poción de Lágrimas** y lanza cubos de azufre que mandan a las criaturas al otro lado.

| | |
|---|---|
| **Minecraft** | 26.3 |
| **Mod loader** | NeoForge 26.3.0.40-beta o superior |
| **Java** | 25 |
| **Lado** | Cliente y servidor (necesario en ambos) |
| **Compatibilidad** | JEI (opcional): páginas de información de la poción y de la obsidiana llorosa |
| **Descarga** | [Modrinth](https://modrinth.com/mod/portal-tears) |

---

## Cómo funciona el viaje

Todas las formas de viajar de PortalTears siguen las mismas reglas:

- **Coordenadas equivalentes:** apareces donde llevaría un portal del Nether, con X y Z **÷ 8** al ir al Nether y **× 8** al volver al Overworld.
- **Sin portal:** no se crea ningún portal al llegar.
- **Ida y vuelta:** usado en el Nether, te devuelve al Overworld.
- **Sitio seguro:** busca, hasta 16 bloques alrededor, un hueco de 2 bloques libres con suelo firme, sin lava ni fuego. En el Overworld te deja en la superficie; en el Nether, a la altura más parecida a la tuya. Si no lo encuentra, no hay viaje.
- **El End:** nada de esto funciona en el End.
- **Partículas** de portal al salir y al llegar.

## Mecánicas

### 1. Perla de ender + obsidiana llorosa

Lanza una **perla de ender** contra un bloque de **obsidiana llorosa** y viajarás al Nether (o de vuelta al Overworld). Si la perla cae en cualquier otro bloque, o estás en el End, funciona como una perla normal.

### 2. Creepers cargados y portales del Nether

Cuando un **creeper cargado** explota cerca de un **portal del Nether activo**, cada bloque de **obsidiana** dentro del radio de la explosión tiene un **50 %** de probabilidad de convertirse en **obsidiana llorosa**. El portal se apaga. No ocurre si la regla `mobGriefing` está desactivada.

### 3. Lágrimas en el caldero

```
  [ Obsidiana llorosa ]
  [ Bloque cualquiera ]   ← del que cuelga la caliza
          ▼  Caliza puntiaguda
          ·  aire (hasta 11 bloques)
  [  Caldero vacío   ]
```

- De media cada **2 días de Minecraft** (unos 40 minutos reales con la zona cargada), la obsidiana llorosa gotea y **llena el caldero de una vez**, como la lava.
- Al gotear, la obsidiana llorosa **se seca y vuelve a ser obsidiana**, con el sonido de un ancla de reaparición agotada.
- Mientras tanto, la caliza puntiaguda suelta **gotas moradas**.
- El **caldero con lágrimas** brilla un poco (luz 7) y zumba de vez en cuando como un portal lejano.

Usa un **frasco de cristal** en el caldero para obtener una **Poción de Lágrimas**; el caldero queda vacío. Un **dispensador** con frascos de cristal apuntando al caldero hace lo mismo.

### 4. Poción de Lágrimas

Poción morada, del color de las lágrimas de la obsidiana llorosa. Te lleva al Nether, o de vuelta al Overworld:

| Versión | Efecto |
|---|---|
| **Normal** | Viaja quien la bebe |
| **Arrojadiza** | Viajan todas las criaturas de la zona (jugadores incluidos) |
| **Persistente** | La nube, con partículas de portal, funciona como un portal temporal |
| **Flecha** | Viaja la criatura alcanzada |

No afecta a **endermans** ni **endermites** (etiqueta `portaltears:immune_to_tears`, ampliable con un paquete de datos).

### 5. Cubo de azufre con obsidiana llorosa

Un **cubo de azufre** que lleve **obsidiana llorosa** dentro:

- Tiene un arquetipo propio: **ligero**, apenas rebota, flota y suelta **partículas de portal**.
- Si choca contra criaturas a **0,8 bloques por tick o más** (por ejemplo, lanzado por un pistón con bloque de slime), las **manda al otro lado**.
- Nunca envía a jugadores, ni a otros cubos de azufre que lleven un bloque dentro.
- La obsidiana llorosa no se gasta.

## Logros

En la pestaña del Nether, a partir de «¿Quién está cortando cebollas?»:

| Logro | Cómo |
|---|---|
| **Entre lloros** | Viaja al Nether con una perla de ender lanzada a obsidiana llorosa |
| **Llorando toda la noche** | Deja que la obsidiana llorosa gotee hasta llenar un caldero |
| **Dulces lágrimas** | Bebe una Poción de Lágrimas |
| **Llanto eléctrico** | Un creeper cargado convierte obsidiana junto a un portal |
| **Cubo portal** | Un cubo de azufre con obsidiana llorosa manda a una criatura al otro lado |

## Idiomas

Inglés y las siete variantes de español del juego (España, México, Argentina, Chile, Ecuador, Uruguay y Venezuela), cada una con los nombres oficiales de su variante.

---

## Instalación

1. Instala [NeoForge](https://neoforged.net/) para Minecraft 26.3.
2. Descarga PortalTears desde [Modrinth](https://modrinth.com/mod/portal-tears) y copia el `.jar` en la carpeta `mods`.
3. En un servidor, instálalo también en el servidor.

---

## Desarrollo

Requisitos: **JDK 21** o superior para ejecutar Gradle. El JDK 25 que necesita el mod (Eclipse Temurin) lo descarga Gradle automáticamente.

```bash
./gradlew build              # Compilar (resultado en build/libs/)
./gradlew runClient          # Lanzar Minecraft con el mod (y JEI)
./gradlew runGameTestServer  # Arrancar un servidor de pruebas que carga los datos del mod
```

En Windows usa `gradlew.bat` en lugar de `./gradlew`.

### Estructura

| Archivo | Qué hace |
|---|---|
| `NetherTravel` | Viaje compartido: coordenadas, búsqueda de sitio seguro, partículas |
| `CryingPearlHandler` | Perla de ender sobre obsidiana llorosa |
| `ChargedCreeperHandler` | Conversión de obsidiana con creepers cargados |
| `TearsDripping` + `mixin/PointedDripstoneBlockMixin` | Goteo de lágrimas y gotas moradas |
| `TearsCauldronBlock`, `TearsCauldronInteractions`, `TearsDispenserBehavior` | Caldero con lágrimas, frasco y dispensador |
| `ModPotions`, `TearsMobEffect`, `TearsCloudHandler` | Efecto y Poción de Lágrimas |
| `TearsSulfurCubeHandler` | Cubo de azufre con obsidiana llorosa |
| `ModAdvancements` | Logros concedidos desde el código |
| `compat/jei/PortalTearsJeiPlugin` | Integración con JEI |

### Recursos útiles

- Documentación de NeoForge: https://docs.neoforged.net/
- Discord de NeoForged: https://discord.neoforged.net/
- Los nombres de métodos y campos de Minecraft usan los mappings oficiales de Mojang, sujetos a su propia licencia: https://github.com/NeoForged/NeoForm/blob/main/Mojang.md

---

## Licencia

All Rights Reserved.
