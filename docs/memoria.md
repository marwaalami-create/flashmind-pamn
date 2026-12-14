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

## 8. Proceso de desarrollo y gestión del proyecto

### Organización del equipo y aportaciones individuales

Desarrollamos FlashMind en pareja. Marwa Alami trabajó principalmente en la implementación y comprobó el funcionamiento del código. Mientras Marwa trabajaba en el ordenador, Chakir Aboudou siguió el desarrollo paso a paso y probó la aplicación desde la perspectiva del usuario. Cuando detectaba un fallo, lo señalaba y los dos trabajábamos juntos para corregirlo.

También compartimos la preparación de la memoria. Marwa organizó los apartados y preparó el esquema. Chakir se centró en desarrollar las explicaciones en español a partir de ese esquema.

## 9. Uso de herramientas de IA generativa

Durante todo el proyecto utilizamos Google Antigravity y ChatGPT (Codex) como apoyo al desarrollo, la resolución de problemas y la redacción en español.

Por ejemplo, pedimos a Antigravity que nos guiara en la creación del proyecto en Windows. Con Codex, revisamos las capturas del emulador para identificar qué pruebas faltaba documentar. A raíz de esa revisión, intentamos crear un mazo sin nombre y estudiar un mazo vacío. Comprobamos los mensajes que aparecieron en pantalla y guardamos las capturas de ambos casos en el [registro de pruebas](pruebas.md), con los identificadores P09 y P10.

También utilizamos Codex para preparar el README y estructurar la memoria. Para comprobar los resultados técnicos, contrastamos las versiones de las dependencias con la configuración de Gradle y los resultados de las pruebas unitarias con los informes generados por el proyecto.
