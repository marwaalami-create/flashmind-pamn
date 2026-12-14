# Pruebas de FlashMind

[Issue #13](https://github.com/marwaalami-create/flashmind-pamn/issues/13) · 14 de diciembre de 2026

El objetivo fue comprobar el recorrido desde la creación de un mazo hasta la consulta de resultados y verificar cómo responde la aplicación ante dos acciones no válidas.

## Entorno y datos de prueba

- Pruebas manuales en el emulador de Android Studio en Windows. El perfil configurado en el equipo es Small Phone con Android 14 (API 34).
- Mazo nuevo «PAMN» con una tarjeta sobre el uso del emulador y mazo «Kotlin y Android» con cuatro tarjetas.
- Mazo «Prueba» sin tarjetas para comprobar el bloqueo del inicio de sesión de estudio.

## Pruebas manuales

Los enlaces de cada fila abren las capturas correspondientes. Para repetir P01–P07, se parte de la pantalla de mazos y se reutilizan el mazo y la tarjeta creados en los pasos anteriores.

| ID | Acción | Resultado esperado | Resultado observado | Capturas |
| --- | --- | --- | --- | --- |
| P01 | Abrir FlashMind. | Ver los mazos y el número de tarjetas. | Aparecieron tres mazos con cuatro tarjetas cada uno. | [Inicio](capturas/01-mis-mazos.png) |
| P02 | Pulsar «+», escribir «PAMN» y «Trabajo Final» y pulsar «Crear». | El nuevo mazo aparece en la lista. | «PAMN» apareció con la descripción indicada y 0 tarjetas. | [Formulario](capturas/02-nuevo-mazo.png) · [Datos](capturas/03-datos-del-mazo.png) · [Lista](capturas/04-mazo-creado.png) |
| P03 | Abrir «PAMN». | La pantalla indica cómo añadir la primera tarjeta. | Se mostró «Este mazo aún no tiene tarjetas» junto con la indicación de pulsar «+». | [Mazo vacío](capturas/05-mazo-vacio.png) |
| P04 | Pulsar «+», introducir una pregunta y su respuesta y pulsar «Guardar». | La tarjeta aparece en el mazo y se actualiza el contador. | Se mostraron ambos textos y el botón «Estudiar (1)». | [Formulario](capturas/06-nueva-tarjeta.png) · [Tarjeta](capturas/07-tarjeta-guardada.png) |
| P05 | Pulsar «Estudiar (1)». | La sesión comienza con la respuesta oculta. | Se mostró la pregunta sobre el emulador, con 0 aciertos. | [Pregunta](capturas/08-pregunta-pamn.png) |
| P06 | Pulsar «Ver respuesta». | Se revela la respuesta sin avanzar de tarjeta. | Se mantuvo «Tarjeta 1 de 1» y aparecieron «La sabía» y «No la sabía». | [Respuesta](capturas/09-respuesta-pamn.png) |
| P07 | Marcar «La sabía». | Un acierto de una tarjeta equivale al 100 %. | La pantalla mostró 1 acierto, 0 fallos y un 100 %. | [Resultado](capturas/10-resultados-100.png) |
| P08 | Volver a los mazos, estudiar «Kotlin y Android» y marcar dos tarjetas como conocidas y dos como desconocidas. | Dos aciertos de cuatro equivalen al 50 %. | La pantalla mostró 2 aciertos, 2 fallos y un 50 %. | [Mazos](capturas/11-mazos-actualizados.png) · [Tarjetas](capturas/12-tarjetas-kotlin.png) · [Pregunta](capturas/13-pregunta-kotlin.png) · [Respuesta](capturas/14-respuesta-kotlin.png) · [Resultado](capturas/15-resultados-50.png) |
| P09 | Pulsar «Crear» sin escribir el nombre del mazo. | Se impide la creación y se señala el campo obligatorio. | El formulario permaneció abierto con el aviso «El nombre del mazo no puede estar vacío». | [Validación del nombre](capturas/16-error-nombre-vacio.png) |
| P10 | Abrir «Prueba» y pulsar «Estudiar (0)». | Se bloquea el inicio del estudio y se explica el motivo. | La aplicación permaneció en el mazo y mostró «Añade al menos una tarjeta antes de estudiar este mazo». | [Aviso del mazo vacío](capturas/17-error-mazo-sin-tarjetas.png) |

## Pruebas unitarias

Los informes XML de Gradle del 14 de diciembre de 2026, en `app/build/test-results/testDebugUnitTest/`, registran los siguientes resultados.

| Clase | Comportamientos comprobados | Superadas |
| --- | --- | --- |
| `FlashMindValidatorTest` | Validación del nombre del mazo, de la pregunta y la respuesta, y del inicio del estudio con y sin tarjetas. | 6 de 6 |
| `StudySessionStateTest` | Estado inicial, revelación de la respuesta, recuento de aciertos y fallos, fin de sesión, porcentaje sin tarjetas, respuestas tras finalizar y reinicio. | 7 de 7 |

Para repetir las pruebas unitarias desde PowerShell en la raíz del proyecto, ejecutar `.\gradlew.bat :app:testDebugUnitTest`. El informe HTML se genera en `app/build/reports/tests/testDebugUnitTest/index.html`.

## Conclusiones

Los 10 casos manuales dieron el resultado esperado. La aplicación calculó correctamente los dos porcentajes comprobados y explicó cómo corregir los dos errores de uso. Las 13 pruebas unitarias se superaron sin fallos, errores ni omisiones. Las capturas documentan el comportamiento en el emulador. No se evaluó la compatibilidad con dispositivos físicos en estas pruebas.
