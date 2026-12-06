# Freedom Units: widget de conversión para Android

Widget para la pantalla de inicio de Android 16 (funciona desde Android 12) que convierte las unidades que se usan en EE. UU. al sistema métrico, sin abrir ninguna app.

![Velocidad](docs/1_velocidad.png) ![Temperatura](docs/2_temperatura.png) ![Distancia](docs/3_distancia.png) ![Altura](docs/5_altura.png)

*Capturas generadas por las pruebas de Robolectric. En el móvil los colores siguen tu fondo de pantalla.*

| Categoría | Unidades de EE. UU. | Unidades métricas |
|---|---|---|
| Velocidad | mph, ft/s, nudos | km/h, m/s |
| Distancia | in, ft, yd, mi, millas náuticas | mm, cm, m, km |
| Altura (personas) | pies + pulgadas a la vez (5′ 9″) | cm, m |
| Peso | lb, oz, toneladas cortas | g, kg, t |
| Volumen (medidas de EE. UU.) | tsp, tbsp, fl oz, cup, pt, qt, gal, ft³ | mL, L, m³ |
| Temperatura | °F | °C, K |
| Área | in², ft², yd², acres, mi² | cm², m², ha, km² |

## Uso

- **Pestañas** (Vel., Dist., Altura, Peso, Vol., Temp., Área): cambian de categoría. Cada categoría recuerda su última cantidad y sus unidades.
- **Número**: al tocarlo se abre un teclado numérico con vista previa del resultado. Acepta coma o punto decimal. En **Altura** hay dos casillas, pies y pulgadas (5 ft 9 in → 175,26 cm). Al revés, 180 cm se muestra como 5′ 10,9″.
- **Unidad** (por ejemplo `mph ▾`): pasa a la siguiente unidad. Al cambiar la unidad imperial se elige sola la métrica más natural (pulgadas → cm, millas → km, acres → ha…), aunque también puedes cambiarla a mano.
- **⇄**: invierte la dirección (métrico → imperial) y conserva la cantidad.
- La línea inferior muestra la equivalencia de referencia, por ejemplo `1 mph = 1,609 km/h`.

El widget usa los colores dinámicos de Material You (siguen el fondo de pantalla) y tiene modo claro y oscuro. Se puede redimensionar; el tamaño por defecto es 4×2. Puedes poner varios, cada uno con su propia configuración.

## Compilar e instalar

Necesitas el JDK 17 o posterior y el SDK de Android con la plataforma 36. Con Android Studio, abre la carpeta y pulsa *Run*. Desde la terminal:

```bash
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

Después, mantén pulsada la pantalla de inicio → *Widgets* → *Freedom Units*. Otra opción es abrir la app y tocar «Añadir widget a la pantalla de inicio».

## Pruebas

```bash
./gradlew testDebugUnitTest
```

- `ConverterTest`: factores de conversión exactos, ida y vuelta para cada par de unidades, y formato y lectura de números con coma decimal.
- `WidgetTest` (Robolectric): pinta el widget real, simula toques en pestañas, unidades y ⇄, y guarda capturas en `app/build/snapshots/`.

## Estructura

```
app/src/main/java/com/freedomunits/widget/
├── Converter.kt                 # Unidades, factores y formato (Kotlin puro)
├── WidgetState.kt               # Estado de cada widget (SharedPreferences)
├── ConverterWidgetProvider.kt   # Dibuja el widget y gestiona los toques
├── InputActivity.kt             # Diálogo para escribir la cantidad
└── MainActivity.kt              # Instrucciones y botón para anclar el widget
```
