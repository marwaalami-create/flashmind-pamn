# FlashMind

**Memoria del trabajo final**  
Programación de Aplicaciones Móviles Nativas (PAMN)

**Universidad de Las Palmas de Gran Canaria (ULPGC)**  
Escuela de Ingeniería Informática  
Grado en Ingeniería Informática

**Autores** · Marwa Alami y Chakir Aboudou  
**Curso académico** · 2026/2027

---

## 1. Introducción y objetivos

FlashMind es una aplicación para Android dirigida a estudiantes que quieren repasar un tema en sesiones breves, incluso cuando no tienen conexión a Internet. Cada estudiante organiza sus preguntas en mazos y decide, después de consultar la respuesta, si la recordaba.

Por ejemplo, al estudiar el mazo «Kotlin y Android», aparece la pregunta «¿Qué es Jetpack Compose?». La respuesta permanece oculta para que el estudiante intente recordarla antes de comprobarla. Después de leerla, elige «La sabía» o «No la sabía». Al terminar el mazo, puede consultar el resultado y repetir la sesión.

### Objetivos verificables

- **Organizar el material por temas.** Permitir crear y eliminar mazos y tarjetas, y conservarlos en el dispositivo mediante SQLite.
- **Facilitar el repaso sin conexión.** Permitir recorrer las tarjetas y revelar cada respuesta sin depender de un servicio externo.
- **Resumir el resultado de cada sesión.** Mostrar los aciertos, los fallos y el porcentaje calculado a partir de las respuestas del estudiante.
- **Orientar al estudiante ante errores.** Explicar cómo corregir un nombre de mazo vacío o cómo empezar a estudiar cuando aún no hay tarjetas.

### Alcance

La versión entregada incluye cuatro pantallas principales: mazos, detalle del mazo, estudio y resultados. El porcentaje refleja la autoevaluación del estudiante. La aplicación no corrige respuestas escritas ni sincroniza los mazos entre dispositivos.

## 2. Análisis de requisitos

El estudiante necesita preparar material de repaso y comprobar qué recuerda sin depender de una conexión a Internet. Para ello, distinguimos dos tareas. Al preparar un mazo, necesita ver juntas las preguntas y las respuestas para revisar su contenido. Al estudiar, necesita que la respuesta permanezca oculta hasta que decida consultarla.

Conservamos los identificadores del [diseño inicial](diseno.md) para relacionar cada requisito con el código y con los casos P01 a P10 del [registro de pruebas](pruebas.md).

### 2.1. Requisitos funcionales

| ID | Comportamiento esperado | Evidencia disponible |
| --- | --- | --- |
| RF-01 | Al abrir la aplicación por primera vez, el estudiante encuentra mazos de ejemplo. La lista muestra el nombre, la descripción y el número de tarjetas de cada mazo. | P01 muestra tres mazos. Al crear la base de datos, `seedInitialData` carga los ejemplos. |
| RF-02 | Para crear un mazo basta con indicar un nombre. La descripción es opcional. Si el nombre está vacío o solo contiene espacios, el formulario muestra un error y no guarda el mazo. | P02 y P09. `FlashMindValidatorTest` comprueba también el caso de los espacios. |
| RF-03 | Al solicitar la eliminación de un mazo, el estudiante puede cancelar y conservarlo o confirmar y borrar también sus tarjetas. | `MazosScreen` solicita confirmación. `FlashMindDbHelper` activa las claves externas y define el borrado en cascada. |
| RF-04 | Al abrir un mazo, el estudiante ve cada pregunta con su respuesta. Si no hay tarjetas, la pantalla explica cómo añadir la primera. | P03 y P04 muestran el mismo mazo antes y después de añadir una tarjeta. |
| RF-05 | El estudiante puede añadir y eliminar tarjetas. Para guardar una tarjeta, debe completar tanto la pregunta como la respuesta. | P04 documenta el alta. `FlashMindValidatorTest` comprueba los campos vacíos y `deleteCard` implementa el borrado. |
| RF-06 | Solo se puede iniciar el estudio si hay al menos una tarjeta. En un mazo vacío, la aplicación explica cómo continuar. | P05 inicia el estudio con una tarjeta. P10 comprueba el aviso con cero tarjetas. |
| RF-07 | La sesión muestra una pregunta cada vez y la posición actual. Al tocar la tarjeta o pulsar «Ver respuesta», se revela la respuesta sin avanzar. El estudiante elige «La sabía» o «No la sabía». | P05 y P06 documentan ambos estados. `EstudioScreen` conecta las dos acciones con `onRevealAnswer`. |
| RF-08 | Al terminar, el estudiante ve los aciertos, los fallos y el porcentaje. Puede repetir el mazo desde el principio o volver a la lista. | P07 y P08 muestran el 100 % y el 50 %. `StudySessionStateTest` comprueba que al repetir se reinicia el progreso y se conservan las tarjetas. |

### 2.2. Requisitos no funcionales

| ID | Requisito | Criterio de verificación |
| --- | --- | --- |
| RNF-01 | Compatibilidad con Android | El módulo debe declarar Android 8.0 (API 26) como versión mínima y utilizar Jetpack Compose y Material 3. La prueba manual se realizó en API 34. |
| RNF-02 | Separación de responsabilidades | Las pantallas deben recibir el estado del ViewModel mediante `StateFlow` y delegar las operaciones de datos en el repositorio, sin ejecutar consultas SQL. |
| RNF-03 | Persistencia local y capacidad de respuesta | Un mazo creado sin conexión debe conservar sus tarjetas al cerrar y volver a abrir la aplicación. Las operaciones de SQLite deben ejecutarse fuera del hilo principal mediante `Dispatchers.IO`. |
| RNF-04 | Legibilidad y accesibilidad | Los textos deben estar en español y las acciones principales con iconos deben tener etiquetas descriptivas. Al aumentar el tamaño del texto, los controles deben seguir siendo legibles y fáciles de pulsar. |
| RNF-05 | Verificación de la lógica | Las pruebas de JUnit deben detectar errores en la validación de entradas, el avance de la sesión y el cálculo de resultados. La ejecución registrada superó las 13 pruebas. |

### 2.3. Alcance de la verificación

Las pruebas manuales documentan el recorrido principal y dos errores de uso. La revisión del código aporta información adicional, pero faltan pruebas manuales específicas del borrado de tarjetas y mazos, de la conservación de datos tras reiniciar sin conexión y de la accesibilidad con texto ampliado y lector de pantalla. Tampoco se ha documentado una ejecución en la versión mínima de Android.

## 3. Diseño de la interfaz y experiencia de usuario

### 3.1. Diseño inicial y navegación

Antes de implementar las pantallas, definimos qué podía hacer el estudiante en cada una y cómo pasaría de una a otra. La [propuesta inicial de navegación](https://github.com/marwaalami-create/flashmind-pamn/blob/7b3c335/docs/diseno.md#3-flujo-de-pantallas-y-navegación) se incorporó al proyecto en la [solicitud de cambios 5](https://github.com/marwaalami-create/flashmind-pamn/pull/5). El documento recoge el flujo de uso. No se han localizado prototipos gráficos de esa etapa.

```mermaid
flowchart TD
    A[Mazos] -->|Seleccionar| B[Detalle del mazo]
    B -->|Volver| A
    B -->|Estudiar con tarjetas| C[Sesión de estudio]
    C -->|Volver| B
    C -->|Evaluar la última tarjeta| D[Resultados]
    D -->|Repetir mazo| C
    D -->|Volver a mazos| A
```

*Figura 1. Adaptación del flujo de navegación documentado antes de implementar la interfaz.*

### 3.2. Del diseño a la aplicación

Conservamos las cuatro pantallas previstas. La siguiente secuencia muestra el recorrido real por el mazo «Kotlin y Android».

| Mazos | Detalle del mazo | Estudio | Resultados |
| :---: | :---: | :---: | :---: |
| <img src="capturas/11-mazos-actualizados.png" width="160" alt="Mazos disponibles y cantidad de tarjetas"> | <img src="capturas/12-tarjetas-kotlin.png" width="160" alt="Preguntas y respuestas de Kotlin y Android"> | <img src="capturas/13-pregunta-kotlin.png" width="160" alt="Primera pregunta con la respuesta oculta"> | <img src="capturas/15-resultados-50.png" width="160" alt="Dos aciertos y dos fallos"> |

*Figura 2. Capturas de la aplicación en el emulador Android.*

El diseño inicial preveía indicar cuántas tarjetas contenía cada mazo. En la pantalla de detalle integramos esa cifra en el botón «Estudiar (4)». Así, antes de empezar, el estudiante puede estimar la duración del repaso sin contar las tarjetas de la lista. El diálogo previsto como «Añadir tarjeta» aparece en la aplicación como [«Nueva tarjeta»](capturas/06-nueva-tarjeta.png), en consonancia con [«Nuevo mazo»](capturas/03-datos-del-mazo.png).

En el detalle se ven juntas cada pregunta y su respuesta para facilitar la revisión del material. Durante el estudio, la respuesta queda oculta. El estudiante puede tocar la tarjeta o pulsar «Ver respuesta». El botón hace visible esta posibilidad incluso si no se descubre el gesto. Al [revelar la respuesta](capturas/14-respuesta-kotlin.png), la pregunta sigue visible para poder comparar ambas antes de elegir «La sabía» o «No la sabía».

### 3.3. Legibilidad, accesibilidad y errores

En la pantalla pequeña del emulador, la pregunta ocupa el centro y el progreso aparece en la parte superior. Los botones de autoevaluación combinan texto y color para distinguir las dos opciones. Los iconos de creación y eliminación incluyen descripciones para los lectores de pantalla. Queda pendiente comprobar la navegación con TalkBack y la legibilidad al ampliar el texto.

Los avisos dependen de la acción que se debe corregir. Si falta el nombre del mazo, el [mensaje aparece bajo el campo](capturas/16-error-nombre-vacio.png) sin cerrar el formulario. Si se intenta estudiar sin tarjetas, el [aviso indica que hay que añadir una](capturas/17-error-mazo-sin-tarjetas.png) y el botón «+» permanece disponible en la misma pantalla.

## 4. Arquitectura de la aplicación

### 4.1. Elección de MVVM

Elegimos el patrón Modelo–Vista–ViewModel (MVVM) porque varias pantallas dependen de los mismos datos. Al añadir una tarjeta, por ejemplo, cambia tanto el contenido del mazo como el contador que aparece en la lista principal. Si cada pantalla mantuviera su propia copia, habría que coordinar ambas actualizaciones desde la interfaz. En FlashMind, las pantallas reciben los datos de un estado común y envían las acciones del estudiante al ViewModel.

### 4.2. Componentes y comunicación

```mermaid
flowchart TD
    V["Vista · MainActivity y pantallas Compose"]
    VM["FlashMindViewModel"]
    M["Reglas · FlashMindValidator y StudySessionState"]
    R["FlashMindRepository · implementación SqliteFlashMindRepository"]
    DB["FlashMindDbHelper · SQLite"]
    V -->|Acciones del estudiante| VM
    VM -->|FlashMindUiState| V
    VM -->|Validación y progreso| M
    VM -->|Consultas y cambios| R
    R -->|Mazos y tarjetas| VM
    R -->|Lecturas y escrituras| DB
    DB -->|Datos locales| R
```

*Figura 3. Comunicación entre los componentes de FlashMind. Las flechas indican el sentido de las acciones y de los datos.*

- **Vista.** [MainActivity](../app/src/main/java/com/pamn/flashmind/MainActivity.kt) observa `uiState` con `collectAsState()`. La función `FlashMindApp` muestra la pantalla indicada por `currentScreen` y conecta sus botones con las acciones del ViewModel.
- **ViewModel.** [FlashMindViewModel](../app/src/main/java/com/pamn/flashmind/ui/FlashMindViewModel.kt) coordina la navegación y publica el estado mediante `StateFlow`. El estado incluye los mazos, las tarjetas del mazo seleccionado, la sesión en curso, el indicador de carga y los mensajes de error.
- **Modelo.** [FlashMindValidator](../app/src/main/java/com/pamn/flashmind/model/FlashMindValidator.kt) comprueba las entradas y [StudySessionState](../app/src/main/java/com/pamn/flashmind/model/StudySessionState.kt) gestiona el avance y el cálculo de aciertos. Esta separación permite probar las reglas con JUnit sin abrir el emulador.
- **Acceso a datos.** El ViewModel depende de la interfaz `FlashMindRepository`. Al crear el ViewModel, `MainActivity` le proporciona un [repositorio SQLite](../app/src/main/java/com/pamn/flashmind/data/SqliteFlashMindRepository.kt) que delega las consultas en `FlashMindDbHelper`. Así, las pantallas no necesitan conocer las tablas ni las sentencias SQL.

### 4.3. Ejemplo de funcionamiento al crear un mazo

1. El estudiante pulsa «Crear». El ViewModel comprueba el nombre con `validateDeckTitle`. Si está vacío, actualiza `errorMessage` y termina la operación antes de acceder a SQLite.
2. Si el nombre es válido, el ViewModel inicia una corrutina en `viewModelScope`. El repositorio realiza la inserción en `Dispatchers.IO` y vuelve a consultar los mazos.
3. El repositorio publica la lista actualizada en `decks`. El ViewModel observa ese flujo y copia la lista en `FlashMindUiState`. Compose actualiza la pantalla y el estudiante ve el nuevo mazo.

La validación y el guardado son dos pasos distintos. El valor `true` que devuelve `createDeck` indica que el nombre superó la validación. Si la escritura falla después, el ViewModel comunica «Error al guardar el mazo» mediante el estado de la interfaz.

## 5. Gestión y persistencia de datos

### 5.1. Qué se guarda en el dispositivo

Elegimos SQLite porque el estudiante necesita conservar sus mazos entre sesiones y consultarlos sin conexión. La relación entre mazos y tarjetas también permite resolver dos operaciones frecuentes en la propia base de datos: contar las tarjetas de cada mazo y eliminarlas cuando se borra el mazo.

[FlashMindDbHelper](../app/src/main/java/com/pamn/flashmind/data/FlashMindDbHelper.kt) utiliza `SQLiteOpenHelper` para gestionar el archivo local `flashmind.db`. Al crear la base de datos, `onCreate` genera las dos tablas e inserta los mazos de ejemplo. Esta carga inicial no se repite cada vez que se abre la aplicación.

El progreso del repaso tiene una duración distinta. La posición actual, la visibilidad de la respuesta y los aciertos se mantienen en memoria en `StudySessionState`. Si Android termina el proceso, los mazos y las tarjetas siguen guardados, pero no se puede recuperar el punto exacto del repaso. La versión actual tampoco conserva un historial de resultados.

### 5.2. Modelo relacional

```mermaid
erDiagram
    decks ||--o{ flashcards : contiene
    decks {
        INTEGER id PK
        TEXT title
        TEXT description
        INTEGER created_at
    }
    flashcards {
        INTEGER id PK
        INTEGER deck_id FK
        TEXT question
        TEXT answer
    }
```

*Figura 4. Esquema de la versión 1 de flashmind.db. PK identifica la clave primaria y FK la clave foránea.*

Cada mazo puede contener cero o más tarjetas. Cada tarjeta pertenece a un único mazo mediante `flashcards.deck_id`, que hace referencia a `decks.id`. Las dos tablas tienen un identificador entero autoincremental. Los demás campos se declaran con `NOT NULL`.

En `decks`, el campo `created_at` registra el momento de creación en milisegundos y permite mostrar primero los mazos más recientes. La descripción es opcional en el formulario. Si se omite, se guarda una cadena vacía. Esta distinción también explica por qué validamos el título, la pregunta y la respuesta en la aplicación: una cadena vacía cumple la restricción `NOT NULL`, pero no sirve como contenido de estudio.

### 5.3. Recuento de tarjetas e integridad de los datos

Al crear el mazo «PAMN» en la [prueba P02](pruebas.md), la lista mostraba cero tarjetas. Tras añadir la primera, el contador pasó a uno. El método `getAllDecks()` obtiene ese valor al consultar la base de datos. El siguiente fragmento simplifica la consulta para mostrar cómo se calcula el contador.

```sql
SELECT d.id, d.title, COUNT(f.id) AS card_count
FROM decks AS d
LEFT JOIN flashcards AS f ON d.id = f.deck_id
GROUP BY d.id, d.title;
```

El `LEFT JOIN` conserva los mazos que todavía no tienen tarjetas. En esas filas, `f.id` es nulo y `COUNT(f.id)` devuelve cero. Así evitamos guardar un contador adicional que habría que actualizar después de cada alta o baja.

Al abrir la base de datos, `onConfigure` activa las claves foráneas. Cuando el estudiante confirma el borrado de un mazo, la regla `ON DELETE CASCADE` elimina también sus tarjetas. De este modo, ninguna tarjeta queda asociada a un mazo inexistente.

### 5.4. Límite de la actualización del esquema

En la versión actual, `onUpgrade` elimina las dos tablas y vuelve a crearlas. Si se incrementara la versión de la base de datos con este método, se perdería el material creado por el estudiante. Antes de publicar un cambio de esquema habría que implementar y probar una migración que conserve los datos.

## 6. Desarrollo e implementación

### 6.1. Organización del código y bibliotecas

El módulo `app` contiene la aplicación Android. El código Kotlin se organiza en el paquete [com.pamn.flashmind](../app/src/main/java/com/pamn/flashmind). Para localizar una función, partimos de la acción del usuario y seguimos su recorrido hasta la clase que la resuelve.

| Ubicación | Responsabilidad y ejemplo |
| --- | --- |
| `MainActivity.kt` | Inicia la interfaz y gestiona el botón Atrás de Android mediante `BackHandler`. |
| `ui/screens/` y `ui/theme/` | Contienen las cuatro pantallas y el tema visual. Jetpack Compose permite describir la interfaz en función del estado y Material 3 aporta componentes como los diálogos. |
| `ui/` | `FlashMindViewModel` recibe las acciones y actualiza `FlashMindUiState`. AndroidX Lifecycle vincula las corrutinas de `viewModelScope` al ciclo de vida del ViewModel. |
| `model/` | Define los mazos y las tarjetas, valida los formularios y calcula el progreso de cada sesión. |
| `data/` | Define las operaciones del repositorio y las implementa con las API de SQLite de Android. |

La [configuración del módulo](../app/build.gradle.kts) y el [catálogo de versiones](../gradle/libs.versions.toml) recogen las dependencias. Las pruebas de lógica se encuentran en [app/src/test](../app/src/test) y utilizan JUnit 4. El repaso funciona con datos locales, por lo que no requiere autenticación, servicios web ni claves de API. Tampoco necesita acceso a la cámara, la ubicación o los sensores.

### 6.2. Estado local y estado compartido

Al abrir «Nuevo mazo», el título que se está escribiendo solo interesa al formulario. En [MazosScreen.kt](../app/src/main/java/com/pamn/flashmind/ui/screens/MazosScreen.kt) usamos `remember` y `mutableStateOf` para conservar ese texto mientras Compose vuelve a dibujar el formulario. Si se cancela el diálogo, no se guarda ningún mazo.

En cambio, la lista de mazos afecta a varias pantallas. El ViewModel mantiene una versión modificable del estado y expone un `StateFlow` de solo lectura. Por ejemplo, al añadir una tarjeta deben cambiar tanto el contenido del detalle como el contador que aparecerá al volver a «Mazos».

### 6.3. Guardar una tarjeta sin bloquear la interfaz

Al pulsar «Guardar», el ViewModel comprueba que haya un mazo seleccionado y valida la pregunta y la respuesta. Si los datos son válidos, inicia una corrutina con `viewModelScope.launch`. Este fragmento de [SqliteFlashMindRepository.kt](../app/src/main/java/com/pamn/flashmind/data/SqliteFlashMindRepository.kt) muestra dónde se realiza la escritura.

```kotlin
override suspend fun addCard(deckId: Long, question: String, answer: String): Long =
    withContext(ioDispatcher) {
        mutex.withLock {
            val cardId = dbHelper.insertCard(deckId, question, answer)
            _decks.value = dbHelper.getAllDecks()
            cardId
        }
    }
```

La función es suspendible. El cambio al contexto de entrada y salida se produce en `withContext(ioDispatcher)`, que utiliza `Dispatchers.IO` por defecto. Así, la escritura y la consulta posterior se ejecutan fuera del hilo principal. El `Mutex` evita que otra operación del mismo repositorio que usa ese bloqueo se intercale entre ambas. Este bloqueo no equivale a una transacción de SQLite.

El repositorio publica la lista de mazos con los contadores actualizados. Por su parte, el ViewModel vuelve a consultar las tarjetas del mazo y actualiza `selectedDeckCards`. Si la operación genera una excepción, el estado recoge el mensaje «Error al guardar la tarjeta».

### 6.4. Avance de la sesión de estudio

En [StudySessionState.kt](../app/src/main/java/com/pamn/flashmind/model/StudySessionState.kt), mostrar la respuesta y evaluar la tarjeta son acciones distintas. `revealAnswer()` solo cambia la visibilidad de la respuesta. Al pulsar «La sabía» o «No la sabía», `answerCurrentCard()` devuelve una copia del estado con el contador correspondiente incrementado, avanza una posición y oculta la respuesta de la siguiente tarjeta.

Por ejemplo, si el estudiante marca como conocida la primera tarjeta de un mazo de cuatro, pasa a la segunda con un acierto. Cuando el índice alcanza el tamaño de la lista, la sesión termina. A partir de ese momento, una llamada adicional a `answerCurrentCard()` devuelve el mismo estado y evita contar dos veces la última respuesta.

## 7. Pruebas y validación

### 7.1. Entorno y preparación

El 14 de diciembre de 2026 probamos FlashMind en el emulador de Android Studio en Windows, con el perfil Small Phone y Android 14 (API 34). Combinamos pruebas manuales de la interfaz con pruebas unitarias de las reglas de validación y del progreso de la sesión.

Los casos P01 a P07 forman un recorrido continuo. Creamos el mazo «PAMN» y añadimos una sola tarjeta para comprobar qué ocurre cuando la primera respuesta también es la última. En P08 usamos las cuatro tarjetas de «Kotlin y Android» para comprobar el cálculo con una combinación de aciertos y fallos. El [registro de pruebas](pruebas.md) vincula los diez casos con sus 17 capturas.

### 7.2. Resultados de las pruebas manuales

| Caso | Condición y acción | Resultado esperado | Resultado observado |
| --- | --- | --- | --- |
| P01 | Abrir la aplicación con los datos iniciales. | Ver los mazos y sus contadores. | Aparecieron tres mazos con cuatro tarjetas cada uno. |
| P02 | Crear «PAMN» con la descripción «Trabajo Final». | Incorporar el mazo a la lista. | Apareció con la descripción indicada y 0 tarjetas. |
| P03 | Abrir «PAMN» antes de añadir tarjetas. | Indicar cómo empezar. | La pantalla explicó que había que pulsar «+». |
| P04 | Guardar una pregunta y una respuesta en «PAMN». | Mostrar la tarjeta y actualizar el contador. | Se vieron ambos textos y el botón «Estudiar (1)». |
| P05 | Iniciar el estudio de «PAMN». | Mostrar solo la pregunta. | La respuesta quedó oculta y el marcador indicó 0 aciertos. |
| P06 | Pulsar «Ver respuesta». | Revelar la respuesta sin avanzar. | Se mantuvo «Tarjeta 1 de 1» y aparecieron las dos opciones de evaluación. |
| P07 | Marcar la única tarjeta como conocida. | Terminar la sesión con el 100 %. | Se registraron 1 acierto, 0 fallos y un 100 %. |
| P08 | Marcar dos de las cuatro tarjetas como conocidas. | Obtener un 50 % de aciertos. | Se registraron 2 aciertos, 2 fallos y un 50 %. |
| P09 | Pulsar «Crear» con el nombre vacío. | Impedir el alta e indicar el campo obligatorio. | El formulario siguió abierto y mostró el error bajo el nombre. |
| P10 | Pulsar «Estudiar (0)» en el mazo vacío «Prueba». | Impedir el inicio y explicar el motivo. | Se mantuvo el detalle del mazo y apareció un aviso para añadir una tarjeta. |

Los diez resultados coincidieron con lo previsto. P09 y P10 verifican que el estudiante pueda corregir la entrada desde la misma pantalla. Los avisos son respuestas esperadas de la aplicación.

| P09 · Nombre obligatorio | P10 · Mazo sin tarjetas |
| :---: | :---: |
| <img src="capturas/16-error-nombre-vacio.png" width="210" alt="El nombre del mazo no puede estar vacío"> | <img src="capturas/17-error-mazo-sin-tarjetas.png" width="210" alt="Añade al menos una tarjeta antes de estudiar este mazo"> |

*Figura 5. Mensajes de validación observados en el emulador.*

### 7.3. Pruebas unitarias

Ejecutamos las pruebas con JUnit 4 mediante `.\gradlew.bat :app:testDebugUnitTest` desde la raíz del proyecto. Los informes XML de Gradle registraron 13 pruebas superadas, sin fallos, errores ni omisiones.

| Clase | Comprobaciones | Superadas |
| --- | --- | --- |
| `FlashMindValidatorTest` | Nombres válidos y en blanco, tarjetas completas e incompletas e inicio del estudio con y sin tarjetas. | 6 de 6 |
| `StudySessionStateTest` | Estado inicial, revelación de la respuesta, actualización de contadores, fin de sesión, porcentaje con lista vacía, respuesta tras finalizar y reinicio. | 7 de 7 |

Un caso ilustra cómo se complementan ambos tipos de prueba. En P10 comprobamos que la interfaz impide estudiar un mazo vacío. Por separado, una prueba unitaria verifica que el cálculo devuelve cero si recibe una lista vacía, con lo que evita una división por cero incluso si se invoca fuera del recorrido habitual.

### 7.4. Incidencias y límites

El registro de esta ejecución no recoge fallos que requirieran correcciones. Las pruebas unitarias cubren la lógica de validación y estudio. Para ampliar la verificación habría que probar el borrado en cascada, reabrir la aplicación sin conexión y comprobar que conserva las tarjetas. También queda pendiente repetir el recorrido en un dispositivo físico y en la versión mínima compatible.

## 8. Proceso de desarrollo y gestión del proyecto

### 8.1. Etapas y seguimiento en GitHub

Organizamos el trabajo en cuatro hitos. En [Análisis y diseño](https://github.com/marwaalami-create/flashmind-pamn/milestone/1) definimos los requisitos y el recorrido entre pantallas. En [Implementación](https://github.com/marwaalami-create/flashmind-pamn/milestone/2) empezamos por la persistencia para que las pantallas pudieran trabajar con datos reales. Después añadimos la gestión de mazos y, por último, la sesión de estudio y los resultados.

En [Pruebas](https://github.com/marwaalami-create/flashmind-pamn/milestone/3) separamos la comprobación de las reglas con JUnit de la revisión de la interfaz en el emulador. En [Preparación de la entrega](https://github.com/marwaalami-create/flashmind-pamn/milestone/4) reunimos las instrucciones para ejecutar FlashMind en el README y documentamos las decisiones técnicas en esta memoria.

Cada incidencia describe una tarea. La rama permite consultar los cambios y la solicitud de incorporación (*pull request*) muestra cómo se integraron en `main`.

| Trabajo | Incidencia | Rama | Pull request |
| --- | --- | --- | --- |
| Proyecto Android con Compose | [#3](https://github.com/marwaalami-create/flashmind-pamn/issues/3) | [setup/proyecto-base](https://github.com/marwaalami-create/flashmind-pamn/tree/setup/proyecto-base) | [#4](https://github.com/marwaalami-create/flashmind-pamn/pull/4) |
| Requisitos y navegación | [#1](https://github.com/marwaalami-create/flashmind-pamn/issues/1), [#2](https://github.com/marwaalami-create/flashmind-pamn/issues/2) | [docs/analisis-diseno](https://github.com/marwaalami-create/flashmind-pamn/tree/docs/analisis-diseno) | [#5](https://github.com/marwaalami-create/flashmind-pamn/pull/5) |
| Modelos y SQLite | [#6](https://github.com/marwaalami-create/flashmind-pamn/issues/6) | [feat/datos-sqlite](https://github.com/marwaalami-create/flashmind-pamn/tree/feat/datos-sqlite) | [#9](https://github.com/marwaalami-create/flashmind-pamn/pull/9) |
| ViewModel, mazos y detalle | [#7](https://github.com/marwaalami-create/flashmind-pamn/issues/7) | [feat/mazos-detalle-ui](https://github.com/marwaalami-create/flashmind-pamn/tree/feat/mazos-detalle-ui) | [#10](https://github.com/marwaalami-create/flashmind-pamn/pull/10) |
| Estudio y resultados | [#8](https://github.com/marwaalami-create/flashmind-pamn/issues/8) | [feat/estudio-navegacion](https://github.com/marwaalami-create/flashmind-pamn/tree/feat/estudio-navegacion) | [#11](https://github.com/marwaalami-create/flashmind-pamn/pull/11) |
| Pruebas unitarias | [#12](https://github.com/marwaalami-create/flashmind-pamn/issues/12) | [test/pruebas-unitarias](https://github.com/marwaalami-create/flashmind-pamn/tree/test/pruebas-unitarias) | [#14](https://github.com/marwaalami-create/flashmind-pamn/pull/14) |
| Pruebas en el emulador | [#13](https://github.com/marwaalami-create/flashmind-pamn/issues/13) | [test/pruebas-manuales](https://github.com/marwaalami-create/flashmind-pamn/tree/test/pruebas-manuales) | [#15](https://github.com/marwaalami-create/flashmind-pamn/pull/15) |
| README | [#16](https://github.com/marwaalami-create/flashmind-pamn/issues/16) | [docs/readme](https://github.com/marwaalami-create/flashmind-pamn/tree/docs/readme) | [#17](https://github.com/marwaalami-create/flashmind-pamn/pull/17) |
| Memoria final | [#18](https://github.com/marwaalami-create/flashmind-pamn/issues/18) | [docs/memoria-final](https://github.com/marwaalami-create/flashmind-pamn/tree/docs/memoria-final) | En elaboración |

### 8.2. Ajustes durante las pruebas

Al revisar las primeras 15 capturas vimos que documentaban el recorrido de estudio, pero faltaban evidencias de las validaciones. Antes de cerrar la incidencia #13, añadimos dos comprobaciones en el emulador: crear un mazo sin nombre e intentar estudiar un mazo vacío. Así completamos el registro con los casos P09 y P10 y sus dos capturas.

### 8.3. Organización del equipo y aportaciones individuales

Desarrollamos FlashMind en pareja. Marwa Alami trabajó principalmente en la implementación y comprobó el funcionamiento del código. Mientras Marwa trabajaba en el ordenador, Chakir Aboudou siguió el desarrollo paso a paso y probó la aplicación desde la perspectiva del usuario. Cuando detectaba un fallo, lo señalaba y los dos trabajábamos juntos para corregirlo.

También compartimos la preparación de la memoria. Marwa organizó los apartados y preparó el esquema. Chakir se centró en desarrollar las explicaciones en español a partir de ese esquema.

Trabajamos juntos en un mismo ordenador. Por eso, el historial de Git refleja los cambios registrados desde ese equipo, pero no permite atribuir por separado las pruebas, las decisiones compartidas y la revisión de los textos.

## 9. Uso de herramientas de IA generativa

Durante todo el proyecto utilizamos Google Antigravity y ChatGPT (Codex) como apoyo al desarrollo, la resolución de problemas y la redacción en español.

Por ejemplo, pedimos a Antigravity que nos guiara en la creación del proyecto en Windows. Con Codex, revisamos las capturas del emulador para identificar qué pruebas faltaba documentar. A raíz de esa revisión, intentamos crear un mazo sin nombre y estudiar un mazo vacío. Comprobamos los mensajes que aparecieron en pantalla y guardamos las capturas de ambos casos en el [registro de pruebas](pruebas.md), con los identificadores P09 y P10.

También utilizamos Codex para preparar el README y estructurar la memoria. Para comprobar los resultados técnicos, contrastamos las versiones de las dependencias con la configuración de Gradle y los resultados de las pruebas unitarias con los informes generados por el proyecto.

### 9.1. Generación de código y pruebas con Antigravity

Antigravity generó código para los modelos de datos, la persistencia en SQLite y la interfaz en Jetpack Compose. También intervino en la preparación de las pruebas unitarias. Un ejemplo concreto fue la [incidencia #12](https://github.com/marwaalami-create/flashmind-pamn/issues/12). El objetivo era comprobar el avance de una sesión, el cálculo de aciertos y la validación de entradas sin tener que abrir el emulador.

En la primera implementación, `FlashMindViewModel` comprobaba directamente si el nombre del mazo estaba vacío. Antigravity trasladó esa comprobación y las demás reglas de validación a `FlashMindValidator` y adaptó el ViewModel para consultar sus resultados. También sustituyó la prueba de ejemplo del proyecto por seis pruebas del validador y siete de la sesión de estudio. El [cambio registrado en Git](https://github.com/marwaalami-create/flashmind-pamn/commit/db7facf) permite comparar las dos implementaciones.

### 9.2. Revisión de los resultados y ajustes

Como la misma herramienta generó las reglas y sus pruebas, contrastamos los resultados con los requisitos y con el comportamiento de la aplicación. Por ejemplo, la prueba unitaria comprueba que un nombre vacío devuelve un error. En el emulador verificamos además que el formulario permanecía abierto y que el aviso aparecía junto al campo que había que corregir (P09). Para comprobar el cálculo del porcentaje, comparamos los dos aciertos de cuatro tarjetas con el 50 % mostrado en la pantalla de resultados (P08).

En la documentación, pedimos a Codex que redactara en español el registro de pruebas a partir de las capturas. Al revisar la memoria, distinguimos las funciones observadas en el emulador de las identificadas mediante la lectura del código. Por ejemplo, documentamos la regla de borrado en cascada de SQLite y dejamos pendiente su comprobación manual.

## 10. Conclusiones y trabajo futuro

### 10.1. Cumplimiento de los objetivos

Con FlashMind conseguimos que un estudiante pueda preparar un mazo y completar una sesión de repaso en el mismo dispositivo. En las pruebas P01 a P07 creamos el mazo «PAMN», añadimos una tarjeta y llegamos al resultado final. En P08 comprobamos que, al marcar dos de cuatro tarjetas como conocidas, la aplicación mostraba un 50 %. Este porcentaje resume la valoración del estudiante en esa sesión. Para saber si recuerda mejor el contenido a largo plazo habría que comparar varios repasos.

Los diez casos manuales dieron el resultado previsto y se superaron las trece pruebas unitarias. En particular, los casos P09 y P10 mostraron que la aplicación orienta al estudiante cuando falta el nombre del mazo o cuando intenta estudiar sin tarjetas. El almacenamiento local permite prescindir de un servidor, aunque queda por verificar de forma específica que los datos se conservan tras cerrar y volver a abrir la aplicación sin conexión.

### 10.2. Dificultades y aprendizajes

Una de las dificultades fue poner en marcha el emulador en Windows. Mientras resolvíamos los problemas de arranque, pudimos comprobar la lógica de estudio sin depender del dispositivo virtual. Cuando conseguimos ejecutar la aplicación, revisamos aspectos que los tests de lógica no podían mostrar, como la posición de los avisos y la posibilidad de corregir una entrada sin abandonar el formulario.

La división del trabajo entre programación y pruebas nos ayudó a distinguir dos preguntas: ¿detecta el código una entrada incorrecta? ¿Entiende el estudiante cómo corregirla? Al revisar juntos los casos de error, aprendimos a comprobar ambas cosas y a guardar una evidencia de lo que aparecía en pantalla.

### 10.3. Prioridades para una próxima versión

1. **Proteger el material de estudio.** Antes de modificar el esquema de SQLite, preparar una migración y comprobar que conserva los mazos y las tarjetas existentes. Probar también que al eliminar un mazo se borran únicamente sus tarjetas.
2. **Ampliar las pruebas de uso.** Repetir el recorrido en un teléfono físico y en Android 8.0, la versión mínima compatible. Comprobar con TalkBack y texto ampliado que se pueden leer las preguntas y utilizar los botones de evaluación.
3. **Comparar sesiones de un mismo mazo.** Como mejora posterior, guardar localmente la fecha, los aciertos y el total de tarjetas de cada repaso. Esto permitiría consultar la evolución de la autoevaluación sin crear una cuenta. La versión entregada solo muestra el resultado de la sesión actual.

## Fuentes consultadas

### Enunciado y materiales de la asignatura

El enunciado *Trabajo final PAMN. Desarrollo de una aplicación móvil nativa* (PDF facilitado en la asignatura) establece los requisitos de entrega, la estructura de la memoria y los criterios para la defensa.

Para revisar los capítulos técnicos consultamos los siguientes materiales de *Programación de Aplicaciones Móviles Nativas* el 14 de diciembre de 2026.

- [Diseño de interfaces](https://mltechdrawer.github.io/PAMN/Bloque1_Ingenieria_Apps/diseno_interfaces/diseno_interfaces/). Principios de diseño móvil y decisiones de interacción (capítulo 3).
- [Arquitectura](https://mltechdrawer.github.io/PAMN/Bloque1_Ingenieria_Apps/ciclo_vida_arquitectura/arquitectura/). Separación de responsabilidades y elección de MVVM (capítulo 4).
- [Bases de datos para aplicaciones móviles nativas](https://mltechdrawer.github.io/PAMN/Bloque2_Desarrollo_Apps/bases_datos/). Persistencia local y modelo relacional con SQLite (capítulo 5).
- [Corrutinas y Dispatchers en Kotlin](https://mltechdrawer.github.io/PAMN/Bloque2_Desarrollo_Apps/corrutinas_kotlin/). Ejecución de operaciones de entrada y salida fuera del hilo principal (capítulo 6).
- [Calidad del software](https://mltechdrawer.github.io/PAMN/Bloque2_Desarrollo_Apps/calidad_software/). Verificación durante el desarrollo y evaluación de resultados (capítulo 7).

### Documentación y evidencias del proyecto

Alami, Marwa y Aboudou, Chakir. *FlashMind* (2026). [Repositorio del proyecto](https://github.com/marwaalami-create/flashmind-pamn).

- [Diseño y requisitos](diseno.md). Requisitos iniciales y navegación prevista (capítulos 2 y 3).
- [Código de la aplicación](../app/src/main/java/com/pamn/flashmind). Implementación de las pantallas, el estado de estudio y el almacenamiento (capítulos 4 a 6).
- [Pruebas unitarias](../app/src/test/java/com/pamn/flashmind) y [registro de pruebas manuales](pruebas.md). Casos comprobados y capturas del emulador (capítulos 7 y 10).
- [Hitos](https://github.com/marwaalami-create/flashmind-pamn/milestones?state=all) y [solicitudes de incorporación](https://github.com/marwaalami-create/flashmind-pamn/pulls?q=is%3Apr+is%3Amerged). Historial de desarrollo y revisión de cambios (capítulos 8 y 9).
