# Carri-Coche 2.0

Aplicación web de gestión de automoción y competición (concesionarios, escuderías, pilotos, circuitos, mecánicos, piezas y talleres) desarrollada en **Kotlin** con **Spring Boot**. Los datos se importan desde ficheros **CSV** y se almacenan de manera local en una base de datos **SQLite** (`carri_coche2.sqlite`). La interfaz se renderiza con **Thymeleaf** y permite el CRUD completo de cada entidad, así como la generación de informes en **PDF**.

## 1. Estructura de datos

La información se modela mediante *data classes* que se persisten en tablas de SQLite. Las entidades principales son:

| Entidad | Campos |
| --- | --- |
| **Escuderia** | `id_escuderia`, `nombre`, `pais`, `anio_fundacion`, `presupuesto`, `imagen` |
| **Piloto** | `id_piloto`, `nombre`, `escuderia`, `nacionalidad`, `puntos`, `imagen` |
| **Circuito** | `id_circuito`, `nombre`, `pais`, `curvas`, `longitud`, `imagen` |
| **Coche** | `matricula` (PK), `modelo`, `marca`, `potencia`, `consumo`, `imagen` |
| **Mecanico** | `id_mecanico`, `nombre`, `especialidad`, `experiencia`, `tarifa_hora`, `imagen` |
| **Pieza** | `id_pieza`, `nombre`, `fabricante`, `stock`, `precio`, `imagen` |
| **Taller** | `id_taller`, `nombre`, `ciudad`, `propietario`, `precio_reparacion`, `imagen` |
| **Reparacion** | `id_reparacion`, `matricula`, `descripcion`, `fecha_entrada`, `estado`, `coste_total`, `imagen` |

### Relaciones N:M

Las entidades se relacionan entre sí a través de tablas de enlace:

- **participacion**: Circuito ↔ Piloto
- **mecanico_circuito**: Circuito ↔ Mecánico
- **reparar**: Reparación ↔ Mecánico
- **reparacion_taller**: Reparación ↔ Taller
- **taller_pieza**: Taller ↔ Pieza
- **pieza_coche**: Pieza ↔ Coche
- **coche_escuderia**: Coche ↔ Escudería
- **coche_pilotos**: Coche ↔ Piloto

### Importación desde CSV

El esquema de base de datos se define en `src/main/resources/schema.sql` y se inicializa automáticamente al arrancar. La importación inicial de datos se realiza desde ficheros CSV ubicados en `src/main/resources/data/` mediante la clase `GestorCSV`, que usa la librería **Kotlin-CSV** con el punto y coma (`;`) como delimitador.

## 2. Instrucciones de ejecución

- **Requisitos previos**: JDK 21 o superior y Maven (o el wrapper `mvnw` incluido).
- **Base de datos**: se crea automáticamente en `datos/carri_coche2.sqlite` a partir de `schema.sql`. No requiere instalación adicional.
- **Compilación y arranque**:

  ```bash
  ./mvnw spring-boot:run
  ```

- **Acceso**: abre el navegador en `http://localhost:8080`.
- **Ficheros necesarios**: los CSVs de `src/main/resources/data/` para la carga inicial de cada entidad.

## 3. Decisiones de diseño

- **SQLite en lugar de MySQL**: se optó por una base de datos embebida y autocontenida para simplificar el despliegue y evitar la configuración de un servidor externo.
- **CSV como formato de origen**: los datos iniciales se importan desde ficheros CSV por ser un formato estructurado estándar, legible y fácil de revisar antes de cargarse en la base de datos.
- **Arquitectura por capas**: cada paquete separa responsabilidades (`controller` → `service` → `repository` → `dao` → `model`) para mantener el código mantenible y desacoplado.
- **Reparto por módulos**: el proyecto se divide en submódulos por miembro del equipo (alex, antonio, junfeng, santiago), cada uno responsable de sus propias entidades.
- **Imágenes en BLOB**: las imágenes de cada entidad se guardan directamente en la base de datos como `BLOB`, simplificando la distribución de la aplicación.
- **Generación de PDF**: los informes se generan con **OpenPDF**, permitiendo exportar los datos de cada entidad a documentos PDF.
