PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS escuderia (
                                         id_escuderia    INTEGER PRIMARY KEY AUTOINCREMENT,
                                         nombre          TEXT    NOT NULL UNIQUE,
                                         pais            TEXT    NOT NULL,
                                         anio_fundacion  INTEGER NOT NULL CHECK (anio_fundacion > 1800),
    presupuesto     REAL    NOT NULL DEFAULT 0 CHECK (presupuesto >= 0),
    imagen BLOB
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

-- ======================================================================
-- TABLAS DE RELACIÓN (N:M)
-- ======================================================================

-- Alex: Circuito <-> Piloto  (GestorParticipacionDAO)
CREATE TABLE IF NOT EXISTS participacion (
                                             id_circuito       INTEGER NOT NULL,
                                             id_piloto         INTEGER NOT NULL,
                                             puntos_obtenidos  INTEGER NOT NULL DEFAULT 0 CHECK (puntos_obtenidos >= 0),
    PRIMARY KEY (id_circuito, id_piloto),
    FOREIGN KEY (id_circuito) REFERENCES circuito (id_circuito)
    ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (id_piloto) REFERENCES piloto (id_piloto)
    ON UPDATE CASCADE ON DELETE CASCADE
    );

-- Alex: Circuito <-> Mecánico
CREATE TABLE IF NOT EXISTS mecanico_circuito (
                                                 id_circuito       INTEGER NOT NULL,
                                                 id_mecanico       INTEGER NOT NULL,
                                                 horas_trabajadas  INTEGER NOT NULL DEFAULT 0 CHECK (horas_trabajadas >= 0),
    PRIMARY KEY (id_circuito, id_mecanico),
    FOREIGN KEY (id_circuito) REFERENCES circuito (id_circuito)
    ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (id_mecanico) REFERENCES mecanico (id_mecanico)
    ON UPDATE CASCADE ON DELETE CASCADE
    );

-- Antonio: Reparación <-> Mecánico
CREATE TABLE IF NOT EXISTS reparar (
                                       id_reparacion  INTEGER NOT NULL,
                                       id_mecanico    INTEGER NOT NULL,
                                       cantidad       INTEGER NOT NULL,
                                       PRIMARY KEY (id_reparacion, id_mecanico),
    FOREIGN KEY (id_reparacion) REFERENCES reparacion (id_reparacion)
    ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (id_mecanico) REFERENCES mecanico (id_mecanico)
    ON UPDATE CASCADE ON DELETE CASCADE
    );

-- Antonio: Reparación <-> Taller
CREATE TABLE IF NOT EXISTS reparacion_taller (
                                                 id_reparacion  INTEGER NOT NULL,
                                                 id_taller      INTEGER NOT NULL,
                                                 cantidad       INTEGER NOT NULL,
                                                 PRIMARY KEY (id_reparacion, id_taller),
    FOREIGN KEY (id_reparacion) REFERENCES reparacion (id_reparacion)
    ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (id_taller) REFERENCES taller (id_taller)
    ON UPDATE CASCADE ON DELETE CASCADE
    );


-- Santiago: Taller <-> Pieza  (GestorTallerDAO, GestorPiezaDAO)
CREATE TABLE IF NOT EXISTS taller_pieza (
                                            id_taller  INTEGER NOT NULL,
                                            id_pieza   INTEGER NOT NULL,
                                            cantidad       INTEGER NOT NULL,
                                            PRIMARY KEY (id_taller, id_pieza),
    FOREIGN KEY (id_taller) REFERENCES taller (id_taller)
    ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (id_pieza) REFERENCES pieza (id_pieza)
    ON UPDATE CASCADE ON DELETE CASCADE
    );

-- Santiago: Pieza <-> Coche
CREATE TABLE IF NOT EXISTS pieza_coche (
                                            matricula  TEXT NOT NULL,
                                            id_pieza   INTEGER NOT NULL,
                                            PRIMARY KEY (matricula, id_pieza),
                                            FOREIGN KEY (matricula) REFERENCES coche (matricula)
                                                ON UPDATE CASCADE ON DELETE CASCADE,
                                            FOREIGN KEY (id_pieza) REFERENCES pieza (id_pieza)
                                                ON UPDATE CASCADE ON DELETE CASCADE
);

-- Junfeng: Coche <-> Escuderia
CREATE TABLE IF NOT EXISTS coche_escuderia (
                                            matricula  TEXT NOT NULL,
                                            id_escuderia   INTEGER NOT NULL,
                                            duracion INTEGER NOT NULL,
                                            PRIMARY KEY (matricula, id_escuderia),
                                            FOREIGN KEY (matricula) REFERENCES coche (matricula)
                                                ON UPDATE CASCADE ON DELETE CASCADE,
                                            FOREIGN KEY (id_escuderia) REFERENCES escuderia (id_escuderia)
                                                ON UPDATE CASCADE ON DELETE CASCADE
);

-- Santiago: Coche <-> Pilotos
CREATE TABLE IF NOT EXISTS coche_pilotos (
                                            matricula  TEXT NOT NULL,
                                            id_piloto   INTEGER NOT NULL,
                                            cantidad INTEGER NOT NULL,
                                            PRIMARY KEY (matricula, id_piloto),
                                            FOREIGN KEY (matricula) REFERENCES coche (matricula)
                                                ON UPDATE CASCADE ON DELETE CASCADE,
                                            FOREIGN KEY (id_piloto) REFERENCES piloto (id_piloto)
                                                ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_reparacion_matricula ON reparacion (matricula);
CREATE INDEX IF NOT EXISTS idx_reparacion_estado    ON reparacion (estado);
CREATE INDEX IF NOT EXISTS idx_piloto_escuderia     ON piloto (escuderia);
CREATE INDEX IF NOT EXISTS idx_participacion_piloto  ON participacion (id_piloto);
CREATE INDEX IF NOT EXISTS idx_mecanico_circuito_mec ON mecanico_circuito (id_mecanico);
CREATE INDEX IF NOT EXISTS idx_reparar_mecanico      ON reparar (id_mecanico);
CREATE INDEX IF NOT EXISTS idx_reparacion_taller_tal ON reparacion_taller (id_taller);
CREATE INDEX IF NOT EXISTS idx_taller_pieza_pieza    ON taller_pieza (id_pieza);