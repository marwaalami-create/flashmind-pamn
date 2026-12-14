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

## 8. Proceso de desarrollo y gestión del proyecto

### Organización del equipo y aportaciones individuales

Desarrollamos FlashMind en pareja. Marwa Alami trabajó principalmente en la implementación y comprobó el funcionamiento del código. Mientras Marwa trabajaba en el ordenador, Chakir Aboudou siguió el desarrollo paso a paso y probó la aplicación desde la perspectiva del usuario. Cuando detectaba un fallo, lo señalaba y los dos trabajábamos juntos para corregirlo.

También compartimos la preparación de la memoria. Marwa organizó los apartados y preparó el esquema. Chakir se centró en desarrollar las explicaciones en español a partir de ese esquema.

## 9. Uso de herramientas de IA generativa

Durante todo el proyecto utilizamos Google Antigravity y ChatGPT (Codex) como apoyo al desarrollo, la resolución de problemas y la redacción en español.

Por ejemplo, pedimos a Antigravity que nos guiara en la creación del proyecto en Windows. Con Codex, revisamos las capturas del emulador para identificar qué pruebas faltaba documentar. A raíz de esa revisión, intentamos crear un mazo sin nombre y estudiar un mazo vacío. Comprobamos los mensajes que aparecieron en pantalla y guardamos las capturas de ambos casos en el [registro de pruebas](pruebas.md), con los identificadores P09 y P10.

También utilizamos Codex para preparar el README y estructurar la memoria. Para comprobar los resultados técnicos, contrastamos las versiones de las dependencias con la configuración de Gradle y los resultados de las pruebas unitarias con los informes generados por el proyecto.
