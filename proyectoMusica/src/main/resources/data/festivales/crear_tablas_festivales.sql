-- @author: Carlos Prada Escortell
-- Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
-- Tablas de Carlos para la BD SQLite común. La tabla BANDAS es de Fabio:
-- aquí solo aparece en la BD provisional de prueba (festivales_prueba.sqlite).

-- Tabla principal
CREATE TABLE IF NOT EXISTS festivales (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre       TEXT    NOT NULL,
    ciudad       TEXT    NOT NULL,
    asistentes   INTEGER NOT NULL,
    precio_abono REAL    NOT NULL,
    categoria    TEXT    NOT NULL,
    descripcion  TEXT,
    foto         TEXT
);

-- Tabla secundaria
CREATE TABLE IF NOT EXISTS patrocinadores (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre           TEXT NOT NULL,
    sector           TEXT NOT NULL,
    pais             TEXT NOT NULL,
    aportacion_anual REAL NOT NULL,
    foto             TEXT
);

-- Intermedia principal - secundaria (PK compuesta, nunca autoincremental)
CREATE TABLE IF NOT EXISTS festivales_patrocinadores (
    id_festival     INTEGER NOT NULL,
    id_patrocinador INTEGER NOT NULL,
    importe         REAL    NOT NULL,
    PRIMARY KEY (id_festival, id_patrocinador),
    FOREIGN KEY (id_festival) REFERENCES festivales (id),
    FOREIGN KEY (id_patrocinador) REFERENCES patrocinadores (id)
);

-- Intermedia nueva: festivales (Carlos) - bandas (Fabio)
CREATE TABLE IF NOT EXISTS festivales_bandas (
    id_festival     INTEGER NOT NULL,
    id_banda        INTEGER NOT NULL,
    fecha_actuacion TEXT    NOT NULL,   -- yyyy-MM-dd
    cache           REAL    NOT NULL,
    PRIMARY KEY (id_festival, id_banda),
    FOREIGN KEY (id_festival) REFERENCES festivales (id),
    FOREIGN KEY (id_banda) REFERENCES bandas (id)
);
