-- Schema SQLite para Spring Boot (src/main/resources/schema.sql)
-- Basado en las data classes del paquete model
-- Las imágenes se guardan en la propia BD como BLOB (columna 'imagen', NULL si no hay)

PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS escuderia (
                                         id_escuderia    INTEGER PRIMARY KEY AUTOINCREMENT,
                                         nombre          TEXT    NOT NULL UNIQUE,
                                         pais            TEXT    NOT NULL,
                                         anio_fundacion  INTEGER NOT NULL CHECK (anio_fundacion > 1800),
    presupuesto     REAL    NOT NULL DEFAULT 0 CHECK (presupuesto >= 0)
    );

CREATE TABLE IF NOT EXISTS piloto (
                                      id_piloto     INTEGER PRIMARY KEY AUTOINCREMENT,
                                      nombre        TEXT    NOT NULL,
                                      escuderia     TEXT    NOT NULL,
                                      nacionalidad  TEXT    NOT NULL,
                                      puntos        INTEGER NOT NULL DEFAULT 0 CHECK (puntos >= 0),
    imagen BLOB
    );

CREATE TABLE IF NOT EXISTS circuito (
                                        id_circuito  INTEGER PRIMARY KEY AUTOINCREMENT,
                                        nombre       TEXT    NOT NULL,
                                        pais         TEXT    NOT NULL,
                                        curvas       INTEGER NOT NULL CHECK (curvas >= 0),
    longitud     REAL    NOT NULL CHECK (longitud > 0),
    imagen BLOB
    );

CREATE TABLE IF NOT EXISTS coche (
                                     matricula    TEXT    NOT NULL PRIMARY KEY
                                     CHECK (
    -- 4 dígitos + 3 consonantes (sin vocales, Ñ ni Q). Ej: 1234BCD
                                     matricula GLOB '[0-9][0-9][0-9][0-9][B-DF-HJ-NPR-TV-Z][B-DF-HJ-NPR-TV-Z][B-DF-HJ-NPR-TV-Z]'
),
    modelo       TEXT    NOT NULL,
    marca        TEXT    NOT NULL,
    potencia     INTEGER NOT NULL CHECK (potencia > 0),
    consumo      REAL    NOT NULL CHECK (consumo >= 0),
    imagen BLOB
    );

CREATE TABLE IF NOT EXISTS mecanico (
                                        id_mecanico   INTEGER PRIMARY KEY AUTOINCREMENT,
                                        nombre        TEXT    NOT NULL,
                                        especialidad  TEXT    NOT NULL,
                                        experiencia   INTEGER NOT NULL DEFAULT 0 CHECK (experiencia >= 0),
    tarifa_hora   REAL    NOT NULL CHECK (tarifa_hora >= 0),
    imagen BLOB
    );

CREATE TABLE IF NOT EXISTS pieza (
                                     id_pieza     INTEGER PRIMARY KEY AUTOINCREMENT,
                                     nombre       TEXT    NOT NULL,
                                     fabricante   TEXT    NOT NULL,
                                     stock        INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),
    precio       REAL    NOT NULL CHECK (precio >= 0),
    imagen BLOB
    );

CREATE TABLE IF NOT EXISTS taller (
                                      id_taller          INTEGER PRIMARY KEY AUTOINCREMENT,
                                      nombre             TEXT NOT NULL,
                                      ciudad             TEXT NOT NULL,
                                      propietario        TEXT NOT NULL,
                                      precio_reparacion  REAL NOT NULL CHECK (precio_reparacion >= 0),
    imagen BLOB
    );

CREATE TABLE IF NOT EXISTS reparacion (
                                          id_reparacion  INTEGER PRIMARY KEY AUTOINCREMENT,
                                          matricula      TEXT NOT NULL,
                                          descripcion    TEXT NOT NULL,
                                          fecha_entrada  TEXT NOT NULL,              -- ISO-8601: yyyy-MM-dd
                                          estado         TEXT NOT NULL DEFAULT 'PENDIENTE'
                                          CHECK (estado IN ('PENDIENTE', 'EN_CURSO', 'FINALIZADA', 'CANCELADA')),
    coste_total    REAL NOT NULL DEFAULT 0 CHECK (coste_total >= 0),
    imagen BLOB,
    FOREIGN KEY (matricula) REFERENCES coche (matricula)
    ON UPDATE CASCADE ON DELETE RESTRICT
    );

CREATE INDEX IF NOT EXISTS idx_reparacion_matricula ON reparacion (matricula);
CREATE INDEX IF NOT EXISTS idx_reparacion_estado    ON reparacion (estado);
CREATE INDEX IF NOT EXISTS idx_piloto_escuderia     ON piloto (escuderia);