# Destilería · IES Arroyo Harnina

Aplicación Android (Java) para vigilar la fermentación del vino a partir de los
sensores del instituto publicados en **Home Assistant**. Muestra temperatura,
pH y densidad, interpreta cada valor frente a su rango ideal y propone
recomendaciones sostenibles.

## Pantallas

- **Bienvenida (splash):** pantalla de presentación animada. Solo se pasa a la
  app al pulsar el botón **Comenzar**.
- **Sensores:** tarjetas de temperatura, pH y densidad con el valor, el rango
  ideal, un chip de estado y la humedad ambiente. Incluye el botón
  *Actualizar datos (API)*, el panel de recomendaciones y el estado de la
  conexión.
- **Historial:** últimas lecturas guardadas con mini-gráficas (sparklines).
- **Ajustes API:** URL del servidor, token, entidades de cada sensor, prueba de
  conexión y restablecimiento de valores.

| Bienvenida | Sensores | Historial | Ajustes API |
|------------|----------|-----------|-------------|
| ![Bienvenida](docs/capturas/bienvenida.png) | ![Sensores](docs/capturas/sensores.png) | ![Historial](docs/capturas/historial.png) | ![Ajustes](docs/capturas/ajustes.png) |


## Cómo obtiene los datos

Se usa la API REST de Home Assistant con OkHttp:

```
GET {BASE_URL}/api/states/{entity_id}
Authorization: Bearer {TOKEN}
```

- `BASE_URL` por defecto: `http://suarezdefigueroa.es:8086`
- Se permite HTTP en claro (`usesCleartextTraffic`) porque el servidor del
  centro no usa HTTPS.

### Entidades por defecto

| Parámetro   | Entidad                                          | Ejemplo |
|-------------|--------------------------------------------------|---------|
| Temperatura | `sensor.agsex_sdf_invernadero_lht65n_temperatura` | 15.0 °C |
| pH          | `sensor.agsex_sdf_huerto_ph_soilph`               | 3.55    |
| Humedad     | `sensor.agsex_sdf_invernadero_lht65n_humedad`     | 81.4 %  |
| Densidad    | *(no existe en la API; se estima)*               | 994 g/L |

### Densidad estimada

La API del instituto no publica ningún densímetro. La app estima la densidad a
partir de la temperatura con una aproximación térmica centrada en 994 g/L a
15 °C y la marca siempre como **estimada**. Si en Ajustes API se configura una
entidad de densidad real, se usa ese valor en su lugar.

### Modo demo sin conexión

Si la API no responde (por ejemplo, un 401 porque el token ha caducado) y el
móvil todavía no tiene ninguna lectura guardada, la pantalla de sensores muestra
una lectura de ejemplo claramente etiquetada como **«Modo demo (sin conexión)»**
y **«datos de ejemplo»**. En cuanto se introduce un token válido y se actualiza,
la app sustituye esos valores por los reales. El modo demo nunca se guarda en el
historial ni en la caché.

## Rangos de interpretación

| Parámetro   | Ideal        | Aviso        |
|-------------|--------------|--------------|
| Temperatura | 14 – 17 °C   | 12 – 20 °C   |
| pH          | 3.30 – 3.60  | 3.20 – 3.70  |
| Densidad    | 990 – 996 g/L| 985 – 1000 g/L |

Estados: **Óptimo** (verde), **Aviso** (ámbar) y **Alerta** (rojo).

## Estructura del proyecto

```
app/src/main/java/com/destileria/
├── ActividadBienvenida.java     Pantalla de bienvenida
├── ActividadPrincipal.java      Navegación inferior y fragmentos
├── datos/
│   ├── ConfiguracionApi.java    URL, token, entidades y claves de preferencias
│   ├── ClienteHomeAssistant.java Cliente OkHttp y lectura de estados
│   ├── Preferencias.java        Configuración persistida
│   └── AlmacenLecturas.java     Caché e historial
├── modelo/
│   ├── Parametro.java           Metadatos y rangos de cada sensor
│   ├── EvaluadorVino.java       Evaluación, densidad estimada y consejos
│   ├── Estado.java / Lectura.java / ResumenVino.java
├── interfaz/
│   ├── FragmentoSensores.java   Carga y pintado de los sensores
│   ├── FragmentoHistorial.java  Historial y gráficas
│   ├── FragmentoAjustes.java    Ajustes y prueba de conexión
│   ├── TarjetaParametro.java    Tarjeta reutilizable de parámetro
│   └── GraficaTendencia.java    Gráfica dibujada a mano
└── utilidades/FormatoFechas.java
```

## Requisitos y compilación

- Android Studio (AGP 9.x, Gradle 9.x)
- JDK 11 o superior
- `minSdk 24`, `compileSdk 37`
- Dependencias principales: `androidx.appcompat`, `material`,
  `fragment`, `swiperefreshlayout` y `com.squareup.okhttp3:okhttp:5.5.1`.

Compilar el APK de depuración:

```powershell
.\gradlew.bat :app:assembleDebug
```

El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Pruebas

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug
```

Hay 11 pruebas automáticas (JUnit + Robolectric) que no necesitan emulador:

- `PruebaEvaluadorVino`: rangos, estados y densidad estimada.
- `PruebaClienteHomeAssistant`: cliente OkHttp contra un servidor HTTP local que
  imita a Home Assistant (cabecera `Authorization`, lectura del estado y error
  401).
- `PruebaInterfaz`: la actividad principal y los fragmentos se inflan y navegan.
- `PruebaCapturas`: genera las capturas de `docs/capturas/` usando un servidor
  local de prueba.

## Nota sobre el token

El token JWT está incluido en `ConfiguracionApi` para que la app funcione sin
configuración inicial (caduca en 2035). En un proyecto real no debería viajar en
el código: lo correcto es guardarlo cifrado o pedirlo al usuario. Se puede
cambiar en cualquier momento desde **Ajustes API → Probar conexión**.

> Si el servidor responde **HTTP 401**, significa que el token ha dejado de ser
> válido (por ejemplo, porque el instituto ha restaurado Home Assistant y ha
> regenerado las claves). En ese caso hay que pegar un token nuevo en
> **Ajustes API → Token de acceso** y pulsar *Probar conexión*. La app también
> acepta una URL y entidades distintas sin tocar el código.
