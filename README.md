# Gestor de Tareas

![tests](https://github.com/oscarjimenezgomez007-alt/Gestor-de-Tareas/actions/workflows/tests.yml/badge.svg)

Aplicación de consola para gestionar tareas por proyecto, con plazos y vistas, refactorizada para eliminar la obsesión por los tipos primitivos.

**Java 8 · Maven · JUnit 4**

> Basado en la kata Task List de Codurance; el refactor y las nuevas funciones son míos.

## Cómo ejecutarlo

Necesitas JDK y Maven. En Windows, usa WSL o Git Bash.

```bash
git clone https://github.com/oscarjimenezgomez007-alt/Gestor-de-Tareas.git
cd Gestor-de-Tareas
./run
```

## Ejemplo

```
add project web
add task web Crear login
view by project
```

## Comandos

| Comando | Descripción |
|---|---|
| `add project <nombre>` | Crea un proyecto |
| `add task <proyecto> [--id <ID>] <descripción>` | Crea una tarea; sin `--id` se genera un ID numérico libre |
| `check <ID>` / `uncheck <ID>` | Marca / desmarca una tarea |
| `deadline <ID> <yyyy-MM-dd>` | Asigna la fecha límite |
| `today` | Tareas pendientes cuya fecha límite es hoy |
| `delete <ID>` | Elimina la tarea |
| `view by project` | Agrupa por proyecto (sustituye al antiguo `show`) |
| `view by date` | Agrupa por fecha de creación, de más antigua a más reciente |
| `view by deadline` | Agrupa por fecha límite; las tareas sin plazo van al final |
| `help`, `quit` | Ayuda y salida |

Un ID válido solo contiene letras y dígitos (distingue mayúsculas de minúsculas).

## Arquitectura

```
console/   infraestructura: lectura/escritura de texto, parseo de comandos (Application, ReportPrinter)
domain/    modelo de dominio sin dependencias de entrada/salida
TaskList   punto de entrada: compone Application con System.in/out y el reloj del sistema
```

**Aislamiento de la infraestructura.** Solo `console` conoce `String`, `BufferedReader` o `PrintWriter` como medio de comunicación. `Application` convierte el texto en objetos de valor (`new TaskId(texto)`, `new Day(texto)`...) y llama al dominio; `ReportPrinter` convierte los resultados en texto. El dominio no importa nada de `java.io`. El tiempo entra por un `Clock` inyectado, por lo que los tests son deterministas.

## Modelo de dominio

- **Objetos de valor**: `TaskId` (valida que sea alfanumérico), `Description`, `ProjectName`, `Day` (valida el formato de fecha, es comparable y sirve como fecha límite y fecha de creación).
- **Entidad**: `Task` (ID, descripción, estado, fecha de creación y fecha límite opcional). Es privada del paquete: nadie fuera del dominio la manipula.
- **Colección de primera clase**: `Tasks`, con los filtros, el borrado y la agrupación de tareas.
- **Agregado raíz**: `Projects` (con `Project` dentro). Es la única puerta de entrada para los comandos: `addProject`, `addTask`, `check`, `uncheck`, `deadline`, `delete`.
- **Vistas**: interfaz `TaskView` con `ByProjectView`, `ByDateView`, `ByDeadlineView` y `TodayView`. Añadir una vista nueva consiste en crear una clase y registrarla en `Application`, sin tocar la lógica existente (Abierto/Cerrado).
- **Registros (DTO)**: `Report`, `ReportGroup`, `TaskRecord` y `ErrorRecord` solo transportan datos hacia la infraestructura y no tienen lógica de negocio.
- **Errores**: `DomainError` + `ErrorKind` (ID inválido, ID duplicado, fecha inválida, tarea o proyecto inexistente). El dominio no genera textos; `ReportPrinter` decide cómo mostrarlos.

## Reglas de diseño aplicadas

- **Frontera de primitivos**: en el dominio los primitivos y colecciones aparecen solo en constructores, variables locales y campos privados. Los métodos públicos reciben y devuelven objetos de valor, registros o `void`. Las únicas excepciones deliberadas son `equals`/`hashCode`/`compareTo` y `toString()`, que en los objetos de valor es el único punto de serialización, usado solo al construir los registros.
- **CQS**: los comandos (`check`, `deadline`, `delete`, `addTask`...) devuelven `void`; las consultas (`view`) no modifican estado.
- **Inversión de dependencias**: el dominio no depende de la consola; es la consola quien depende del dominio.

## Decisiones y cambios de comportamiento

- `show` se elimina y pasa a ser `view by project`, con el mismo formato de salida.
- La sintaxis de ID personalizado es `add task <proyecto> --id <ID> <descripción>`. Los IDs generados saltan los que ya estén en uso, y un ID borrado puede reutilizarse.
- Una creación fallida (proyecto inexistente) no consume ID.
- Un ID con formato inválido o duplicado muestra un mensaje en lugar de lanzar una excepción (antes `check abc` fallaba con `NumberFormatException`).
- Dentro de una misma fecha de creación, las tareas se muestran en el orden de sus proyectos.
- En `today` solo salen los proyectos con tareas coincidentes.

## Pruebas

- `ApplicationTest`: pruebas de sistema por consola (entrada/salida de texto completa), con reloj fijo.
- `domain/*Test`: pruebas unitarias del modelo (`TaskId`, `Day`, `Projects`, vistas).

```
mvn test
./run
```

## Historial de commits

El historial evidencia el ciclo pruebas, refactor y funcionalidad:

1. Se blindó el comportamiento original con tests de sistema por consola.
2. Se extrajo el modelo de dominio sin añadir nada nuevo (refactor).
3. Para cada funcionalidad nueva hay un commit `test:` con las pruebas de sistema (en rojo a propósito, porque la funcionalidad aún no existe) y un commit `feat:` que las pone en verde junto con las pruebas unitarias del dominio.
4. Antes de `today` y de las vistas hay un commit `refactor:` que prepara el código (abstracción `TaskView`, `Clock` inyectado, fecha de creación de las tareas) sin cambiar el comportamiento.
