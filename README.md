# PortalTears

> 🚧 **En desarrollo.** Las mecánicas descritas abajo son el diseño del mod y todavía se están implementando.

**PortalTears** es un mod para Minecraft que le da por fin un propósito a la **obsidiana llorosa** (*crying obsidian*): convertirla en la llave del Nether. Viaja al Nether sin construir portales, crea obsidiana llorosa con la ayuda de un creeper cargado y destila sus lágrimas en una poción de transporte.

| | |
|---|---|
| **Minecraft** | 26.3 |
| **Mod loader** | NeoForge 26.3.0.40-beta o superior |
| **Java** | 25 |
| **Lado** | Cliente y servidor (necesario en ambos) |

---

## Mecánicas

### Cómo funciona el viaje

Todas las formas de viajar de PortalTears siguen las mismas reglas:

- **Coordenadas equivalentes:** apareces en la posición que correspondería a un portal del Nether, es decir, coordenadas X y Z **÷ 8** al ir al Nether y **× 8** al volver al Overworld.
- **Sin portal:** no se crea ningún portal al llegar. Cada viaje es solo de ida, así que asegúrate de llevar contigo otra forma de volver.
- **Ida y vuelta:** si usas la perla o la poción **estando en el Nether**, te devuelven al **Overworld**.
- **El End:** en el End no tienen ningún efecto especial.

### 1. Perla de ender + obsidiana llorosa

Lanza una **perla de ender** contra un bloque de **obsidiana llorosa** y, en lugar de teletransportarte al punto de impacto, viajarás **directamente al Nether** (o al Overworld, si ya estás en el Nether), sin necesidad de portal.

- Solo funciona si la perla impacta en un bloque de obsidiana llorosa.
- Si la perla cae en cualquier otro bloque, se comporta como una perla de ender normal.
- En el End, la perla siempre se comporta como una perla normal.

### 2. Creepers cargados y portales del Nether

Cuando un **creeper eléctrico** (alcanzado por un rayo) explota cerca de un **portal del Nether** y lo rompe, cada bloque de **obsidiana** del marco del portal tiene cierta **probabilidad de convertirse en obsidiana llorosa** en lugar de desaparecer o quedarse igual.

Es la forma de conseguir obsidiana llorosa en cantidad, aunque requiere preparación: un portal, un creeper y una tormenta.

> La probabilidad de conversión está **por decidir**.

### 3. Lágrimas de obsidiana en el caldero

Coloca una **estalactita de espeleotema** (*pointed dripstone*) **colgando debajo de un bloque de obsidiana llorosa** y un **caldero** debajo de la punta. Poco a poco, la estalactita **goteará lágrimas** de obsidiana en el caldero, igual que el espeleotema gotea agua o lava en la versión vanilla.

```
  [ Obsidiana llorosa ]
          ▼   Estalactita
          ·   (goteo)
  [     Caldero      ]
```

El goteo es **lento**: llenar un caldero lleva bastante tiempo, así que la poción es un recurso valioso. La velocidad exacta está **por decidir**.

Funciona tanto en el Overworld como en el Nether.

Cuando el caldero esté **lleno**, usa una **botella de cristal** sobre él para obtener una **Poción de transporte al Nether**.

### 4. Poción de transporte al Nether

Esta poción te lleva al Nether **en cualquier momento**, o de vuelta al Overworld si la usas estando en el Nether:

- **Bebible:** bébela para viajar.
- **Arrojadiza:** lánzatela encima para el mismo efecto.

En el End no tiene efecto.

---

## Instalación

1. Instala [NeoForge](https://neoforged.net/) para Minecraft 26.3.
2. Descarga el `.jar` de PortalTears.
3. Copia el `.jar` en la carpeta `mods` de tu instalación de Minecraft.
4. Si juegas en un servidor, el mod debe estar instalado también en el servidor.

---

## Desarrollo

Requisitos: **JDK 21** o superior para ejecutar Gradle. El JDK 25 que necesita el mod lo descarga Gradle automáticamente (Eclipse Temurin).

```bash
# Compilar el mod (resultado en build/libs/)
./gradlew build

# Lanzar Minecraft con el mod cargado
./gradlew runClient

# Lanzar un servidor de pruebas
./gradlew runServer

# Generar recursos (modelos, recetas, etc.) con el datagen
./gradlew runData
```

En Windows usa `gradlew.bat` en lugar de `./gradlew`.

Si el IDE no encuentra librerías, prueba `./gradlew --refresh-dependencies`, o `./gradlew clean` para reiniciar la compilación (no afecta a tu código).

### Recursos útiles

- Documentación de NeoForge: https://docs.neoforged.net/
- Discord de NeoForged: https://discord.neoforged.net/
- Los nombres de métodos y campos de Minecraft usan los mappings oficiales de Mojang, sujetos a su propia licencia: https://github.com/NeoForged/NeoForm/blob/main/Mojang.md

---

## Licencia

All Rights Reserved.
