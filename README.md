# FlashMind

**Autores** · Marwa Alami y Chakir Aboudou<br>
**Asignatura** · Programación de Aplicaciones Móviles Nativas (PAMN)

FlashMind es una aplicación nativa de Android para repasar con tarjetas de pregunta y respuesta. Su objetivo es ayudar a estudiar por temas y comprobar al final de cada sesión cuántas respuestas se recordaban. Los mazos y las tarjetas se guardan en el dispositivo y se pueden consultar sin conexión.

## Cómo funciona

1. Elige un mazo o pulsa **+** para crear uno con nombre y descripción opcional.
2. Abre el mazo y añade tarjetas con una pregunta y una respuesta. También puedes eliminar tarjetas o mazos.
3. Pulsa **Estudiar**. Intenta responder antes de pulsar **Ver respuesta** y marca **La sabía** o **No la sabía**. La valoración la hace quien estudia.
4. Consulta los aciertos, los fallos y el porcentaje final. Puedes repetir el mazo o volver a la lista.

### Ejemplo de sesión

En el mazo «Kotlin y Android», marcar dos de las cuatro tarjetas como conocidas da un resultado del 50 %.

| Mazos | Pregunta | Respuesta | Resultados |
| :---: | :---: | :---: | :---: |
| <img src="docs/capturas/11-mazos-actualizados.png" alt="Lista de mazos con el número de tarjetas" width="180"> | <img src="docs/capturas/13-pregunta-kotlin.png" alt="Pregunta sobre Jetpack Compose" width="180"> | <img src="docs/capturas/14-respuesta-kotlin.png" alt="Respuesta y botones de autoevaluación" width="180"> | <img src="docs/capturas/15-resultados-50.png" alt="Dos aciertos y dos fallos" width="180"> |

## Configuración y ejecución

### Entorno de referencia

| Componente | Versión o requisito |
| --- | --- |
| Android Studio en Windows | Compilación AI-262.10968.63.2622.17032966 |
| JVM para Gradle | JBR 25.0.4.1 incluido en Android Studio |
| Android SDK | Plataforma 37 para compilar. Android 8.0 (API 26) o superior para ejecutar |
| Emulador de referencia | Small Phone con Android 14 (API 34) |
| Compilación | Gradle Wrapper 9.6.0 y Android Gradle Plugin 9.5.3 |
| Interfaz en Kotlin | Plugin de Compose 2.2.10, Compose BOM 2026.02.01, Material 3 y Activity Compose 1.8.0 |
| Otras dependencias | Core KTX 1.19.1, Lifecycle Runtime KTX 2.11.1 y JUnit 4.13.2 |

El [catálogo de versiones](gradle/libs.versions.toml) y la [configuración del módulo](app/build.gradle.kts) detallan las dependencias. La primera sincronización requiere conexión para descargar las herramientas y bibliotecas. La aplicación no requiere cuentas, claves de API ni servicios externos.

### Desde Android Studio

1. Clona el repositorio con Git.

   ```powershell
   git clone https://github.com/marwaalami-create/flashmind-pamn.git
   ```

2. Abre la carpeta `flashmind-pamn` en Android Studio. En **SDK Manager**, instala la plataforma Android SDK 37.
3. Selecciona el JDK integrado como **Gradle JDK** y sincroniza el proyecto con Gradle.
4. En **Device Manager**, crea e inicia un emulador compatible o conecta un dispositivo con la depuración USB activada.
5. Selecciona la configuración **app** y el dispositivo. Pulsa **Run** para instalar y abrir FlashMind.

### Desde PowerShell

Después de configurar el SDK, abre PowerShell en la raíz del proyecto. Si Android Studio está instalado en otra ruta, ajusta la primera línea.

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
```

El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`. Con un emulador iniciado o un dispositivo conectado, ejecuta `.\gradlew.bat :app:installDebug` y abre FlashMind desde la lista de aplicaciones.

## Arquitectura MVVM

El [código del módulo](app/src/main/java/com/pamn/flashmind) separa la presentación, las reglas de estudio y el acceso a los datos.

- **Vista** · Las pantallas de Jetpack Compose muestran los mazos, el detalle, la sesión y los resultados. Envían las acciones del usuario al ViewModel.
- **ViewModel** · `FlashMindViewModel` coordina las acciones y expone `FlashMindUiState` mediante `StateFlow` para que la interfaz refleje los cambios.
- **Modelo y datos** · `FlashMindValidator` comprueba los datos de entrada y `StudySessionState` calcula el progreso y los aciertos. `SqliteFlashMindRepository` usa SQLite y corrutinas con `Dispatchers.IO` para acceder al almacenamiento sin bloquear la interfaz.

## Verificación

Se superaron 13 pruebas unitarias y 10 casos manuales. Para comprobar un caso de error, crea un mazo y pulsa **Estudiar (0)** antes de añadir tarjetas. La aplicación debe mantener la pantalla del mazo y pedir que se añada al menos una tarjeta.

- [Diseño y requisitos](docs/diseno.md)
- [Pruebas, resultados y 17 capturas](docs/pruebas.md)
