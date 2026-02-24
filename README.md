
# Librería
# CRUD Libreria Java – Swing + SQLite






Proyecto CRUD desarrollado en **Java**, utilizando **Swing** para la interfaz grafica y **SQLite** como base de datos embebida.
El proyecto está listo para clonarse desde Git y ejecutarse sin instalar dependencias extra.

---

## Tecnologías utilizadas

- **Java 17**
- **Swing (UI)**
- **SQLite**
- **sqlite-jdbc** (driver)
- **SLF4J** (dependencia del driver)
- **Git / GitHub**

---

## Arquitectura del proyecto

Aplicación de escritorio en una sola app, separada por capas:

- **UI (Swing)**: formularios + tabla
- **DAO (SQLite/JDBC)**: operaciones CRUD
- **DB**: inicializacion y conexion
- **Modelo**: entidad `Book`

Estructura:
- `src/app/ui` (pantalla principal)
- `src/app/dao` (acceso a datos)
- `src/app/db` (configuración SQLite)
- `src/app/model` (modelo)

---

## Trabajo en equipo y ramas

Ramas:

- `main` → versión estable
- `irving/*` → dev
- `leocadio/*` → dev

---

## Requisitos previos

- Java 17 o superior
- Git (para clonar)

---

## Ejecución del proyecto

La base de datos se crea automáticamente en `data/biblioteca.db`.

### Windows (doble click)
1. Clona el repositorio.
```git
git clone https://github.com/fdisjo/Libreria.git
```   
3. Ejecuta `run.bat`.

## Funcionalidades

- Crear registros
- Listar registros
- Actualizar registros
- Eliminar registros

---

## Autor

Johao Carrasco Borrero