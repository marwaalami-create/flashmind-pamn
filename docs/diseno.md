# Diseño y Requisitos — FlashMind

> Documento de análisis funcional, flujo de pantallas y arquitectura técnica del MVP **FlashMind** (PAMN).

---

## 1. Introducción y alcance

**FlashMind** es una aplicación móvil nativa para Android desarrollada en **Kotlin** con **Jetpack Compose**, orientada al estudio mediante tarjetas de memoria (*flashcards*) organizadas en mazos temáticos.

* **Público objetivo:** Estudiantes que desean repasar conceptos de forma rápida, visual y sin distracciones.
* **Alcance del MVP:** Funcionamiento **100 % sin conexión (offline)** con persistencia local en base de datos SQLite, 4 pantallas principales con recorrido completo de estudio, manejo explícito de errores/estados vacíos y pruebas unitarias de la lógica principal.
* **Idioma de la aplicación:** Español.

---

## 2. Análisis de requisitos

### Requisitos funcionales (RF)
* **RF-01 (Listado de mazos):** La aplicación mostrará todos los mazos guardados con su nombre, descripción breve y número de tarjetas. En el primer arranque se precargarán mazos de ejemplo para facilitar la demostración y el primer uso.
* **RF-02 (Crear mazo):** El usuario podrá crear un mazo nuevo introduciendo un título (obligatorio) y una descripción opcional. Si el título está vacío, se mostrará un mensaje de error y no se guardará.
* **RF-03 (Eliminar mazo):** El usuario podrá eliminar un mazo existente (previa confirmación), eliminándose también sus tarjetas asociadas.
* **RF-04 (Detalle del mazo):** Al seleccionar un mazo se mostrarán sus tarjetas (`Pregunta` y `Respuesta`).
* **RF-05 (Gestionar tarjetas):** Dentro de un mazo, el usuario podrá añadir nuevas tarjetas (validando que pregunta y respuesta no estén vacías) y eliminar tarjetas existentes.
* **RF-06 (Iniciar sesión de estudio):** Desde el detalle del mazo, el botón **Estudiar** iniciará una sesión de estudio únicamente si el mazo tiene al menos una tarjeta; si está vacío, se mostrará un mensaje informativo de error.
* **RF-07 (Sesión de estudio interactiva):** Se mostrará una tarjeta a la vez con el progreso (`Tarjeta X de N`), permitiendo tocar la tarjeta o el botón para revelar la respuesta y autoevaluarse con **No la sabía** o **La sabía**.
* **RF-08 (Resultados de la sesión):** Al completar todas las tarjetas del mazo se mostrará el resumen de aciertos, porcentaje y las acciones **Repetir mazo** y **Volver a mazos**.

### Requisitos no funcionales (RNF)
* **RNF-01 (Plataforma y versión):** Android nativo (`minSdk = 26`), interfaz declarativa con **Jetpack Compose** y **Material 3**.
* **RNF-02 (Arquitectura):** Patrón **MVVM** (*Model - View - ViewModel*) con capa de repositorio (`FlashMindRepository`) y estado reactivo mediante `StateFlow`.
* **RNF-03 (Persistencia y asincronía):** Almacenamiento local relacional con **SQLite (`SQLiteOpenHelper`)** ejecutando todas las operaciones de lectura/escritura fuera del hilo principal mediante **Corrutinas de Kotlin** (`Dispatchers.IO`).
* **RNF-04 (Usabilidad y accesibilidad):** Diseño limpio y legible en español, contraste adecuado, áreas táctiles cómodas y etiquetas `contentDescription` en iconos y acciones clave.
* **RNF-05 (Calidad):** Pruebas unitarias en JUnit para la lógica de validación y cálculo de sesión/resultados.

---

## 3. Flujo de pantallas y navegación

La aplicación se estructura en **4 pantallas principales**:

1. **Mazos** *(Pantalla inicial)*
   * Lista de mazos + estado vacío si se eliminan todos.
   * Botón flotante (`+`) para abrir el diálogo **Nuevo mazo**.
   * Al pulsar un mazo → navega a **Detalle del mazo**.
2. **Detalle del mazo**
   * Muestra el título, número de tarjetas y listado de tarjetas (`Pregunta` / `Respuesta`).
   * Botón (`+`) para abrir el diálogo **Añadir tarjeta**.
   * Botón principal **Estudiar** → navega a **Sesión de estudio** (o muestra aviso si el mazo no tiene tarjetas).
   * Navegación atrás → vuelve a **Mazos**.
3. **Sesión de estudio**
   * Indicador de progreso (`Tarjeta X de N`).
   * Tarjeta central interactiva: muestra la **Pregunta** y, al tocarla o pulsar **Ver respuesta**, muestra la **Respuesta**.
   * Botones **No la sabía** y **La sabía** → avanzan a la siguiente tarjeta o, al terminar la última, navegan a **Resultados**.
   * Navegación atrás → vuelve a **Detalle del mazo**.
4. **Resultados**
   * Muestra aciertos totales, fallos y porcentaje de éxito.
   * Botón **Repetir mazo** → reinicia **Sesión de estudio** con el mismo mazo.
   * Botón **Volver a mazos** → vuelve a **Mazos**.

```mermaid
flowchart LR
    A["1. Mazos"] -->|"Seleccionar mazo"| B["2. Detalle del mazo"]
    B -->|"Volver"| A
    B -->|"Estudiar (tarjetas > 0)"| C["3. Sesión de estudio"]
    C -->|"Volver"| B
    C -->|"Última tarjeta"| D["4. Resultados"]
    D -->|"Repetir mazo"| C
    D -->|"Volver a mazos"| A
```

---

## 4. Arquitectura y modelo de datos previsto

### Capas MVVM
* **UI (Jetpack Compose):** Pantallas sin lógica de negocio (`MazosScreen`, `DetalleMazoScreen`, `EstudioScreen`, `ResultadosScreen`), observando `StateFlow` del ViewModel.
* **ViewModel (`FlashMindViewModel`):** Mantiene el estado de UI (`UiState`), valida formularios, gestiona la sesión de estudio y coordina operaciones asíncronas con `viewModelScope`.
* **Datos (`FlashMindRepository` + `FlashMindDbHelper`):** Encapsula el acceso a SQLite sobre `Dispatchers.IO` y expone los datos reactivamente.

### Esquema relacional SQLite
* Tabla **`decks`**:
  * `id` (`INTEGER PRIMARY KEY AUTOINCREMENT`)
  * `title` (`TEXT NOT NULL`)
  * `description` (`TEXT NOT NULL`)
  * `created_at` (`INTEGER NOT NULL`)
* Tabla **`flashcards`**:
  * `id` (`INTEGER PRIMARY KEY AUTOINCREMENT`)
  * `deck_id` (`INTEGER NOT NULL`, `FOREIGN KEY(deck_id) REFERENCES decks(id) ON DELETE CASCADE`)
  * `question` (`TEXT NOT NULL`)
  * `answer` (`TEXT NOT NULL`)
