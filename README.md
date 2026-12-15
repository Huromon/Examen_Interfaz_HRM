# Examen_Interfaz_HRM

Aplicación de escritorio JavaFX para la gestión básica de una clínica veterinaria: altas de mascotas, consulta de su ficha, registro de visitas y resumen económico agrupado por especie.

## Funcionalidades

### Vista principal
- Listado de mascotas con: nombre, especie, fecha de nacimiento, dueño, teléfono y fecha de la última visita.
- Doble clic sobre una mascota abre su ficha (`mascota-view.fxml`).
- Filtros combinables por nombre (búsqueda parcial, sin distinción de mayúsculas) y por especie. La opción `(Todas)` equivale a `null` y permite quitar el filtro de especie.
- Tabla de resumen con la suma de los importes de las visitas agrupada por especie y etiqueta con el total facturado.
- Botón **Añadir** → formulario de alta.
- Botón **Eliminar** → diálogo de confirmación; al cancelar se conserva la selección y al confirmar se selecciona la mascota siguiente (o la última).
- Al eliminar se mantiene sincronizada la lista del `AppContext`.

### Alta de mascota
- Campos: nombre, especie, nombre del dueño y teléfono.
- Validaciones:
  - nombre, especie y dueño son obligatorios;
  - el teléfono solo admite dígitos y debe tener exactamente 9;
  - el importe ya no se introduce aquí: las mascotas nuevas se crean con una lista de visitas vacía.
- Botón **Volver** a la vista principal.

### Detalle de mascota
- Muestra nombre, especie, dueño y teléfono.
- Listado de visitas con motivo, fecha e importe.
- Botones **Añadir visita** (requiere motivo; importe opcional, admite coma decimal) y **Quitar visita** (sobre la visita seleccionada).
- Al añadir una visita se actualiza también `ultima_visita` de la mascota.
- Botón **Volver** a la vista principal.

### Interfaz
- Cabecera común en las tres ventanas con el logo (`Views/illustration-of-the-logo-of-a-veterinary-clinic-vector.jpg`, máximo 64 px) y el texto **Hugo Roldan Moncayo**.
- Hoja de estilos única: `src/main/resources/styles/app.css`.
  - Tipografía: Segoe UI en toda la aplicación.
  - Títulos 22 pt negrita, subtítulos 16 pt y texto 14 pt.
  - Verde `#2E7D6B` para cabecera y botones normales.
  - Naranja `#F28C28` para acciones destacadas y elementos seleccionados.
- `SceneNavegator` ajusta el tamaño mínimo y llama a `sizeToScene()` en cada navegación para que no se corten los controles.

## Requisitos

- JDK 27 (según `maven.compiler.source` / `target` del `pom.xml`).
- Maven (para resolver dependencias).
- Dependencias:
  - JavaFX Controls y FXML `21.0.6`.
  - Lombok `1.18.48` (*provided*).

## Ejecución

La clase de entrada es `aplicacion.App` (también existe `aplicacion.Launcher`, que llama a `App.launch`).

La forma más sencilla es importar el proyecto como proyecto Maven en el IDE y ejecutar `aplicacion.App`.

Desde terminal también se puede usar el plugin `exec` de Maven:

```bash
mvn compile exec:java -Dexec.mainClass=aplicacion.App
```

> El proyecto no tiene configurado `javafx-maven-plugin`; al ejecutar por classpath JavaFX puede mostrar avisos sobre módulos/versión del FXML, pero la aplicación funciona.

## Estructura

```text
src/main/java/
├── aplicacion/
│   ├── App.java              # Application, datos de ejemplo y arranque
│   └── Launcher.java         # main alternativo
├── common/
│   ├── AppContext.java       # singleton con datos compartidos ("mascotas", "mascotaSeleccionada")
│   └── SceneNavegator.java   # navegación entre FXML y ajuste de tamaño del Stage
├── controllers/
│   ├── VPrincipalController.java
│   ├── VAltaController.java
│   └── FMascotaController.java
└── models/
    ├── Mascota.java          # contiene List<Visita>
    ├── Visita.java           # motivo, fecha e importe
    └── Resumen.java          # especie + importe para la tabla

src/main/resources/
├── Views/
│   ├── principal-view.fxml
│   ├── alta-view.fxml
│   ├── mascota-view.fxml
│   └── illustration-of-the-logo-of-a-veterinary-clinic-vector.jpg
└── styles/
    └── app.css
```

## Modelo de datos

- Una `Mascota` tiene datos identificativos y una `List<Visita>`.
- Cada `Visita` guarda `motivo`, `fecha`, `importe` y `mascotaid`.
- El total por especie se calcula sumando los importes de todas las visitas de las mascotas de esa especie.
- El estado compartido se mantiene en `AppContext`:
  - `"mascotas"`: lista principal de mascotas;
  - `"mascotaSeleccionada"`: mascota abierta en la vista de detalle.
