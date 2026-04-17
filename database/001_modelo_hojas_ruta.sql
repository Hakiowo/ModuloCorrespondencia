CREATE TABLE IF NOT EXISTS persona (
    id_persona BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    ci VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS rol (
    id_rol BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    id_persona BIGINT,
    id_rol BIGINT,
    CONSTRAINT fk_usuario_persona
        FOREIGN KEY (id_persona) REFERENCES persona (id_persona),
    CONSTRAINT fk_usuario_rol
        FOREIGN KEY (id_rol) REFERENCES rol (id_rol)
);

ALTER TABLE documento
    ADD COLUMN IF NOT EXISTS id_usuario_creador BIGINT;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.table_constraints
        WHERE constraint_name = 'fk_documento_usuario_creador'
          AND table_name = 'documento'
    ) THEN
        ALTER TABLE documento
            ADD CONSTRAINT fk_documento_usuario_creador
                FOREIGN KEY (id_usuario_creador) REFERENCES usuario (id_usuario);
    END IF;
END $$;

ALTER TABLE hoja_ruta
    ADD COLUMN IF NOT EXISTS numero_hoja BIGINT,
    ADD COLUMN IF NOT EXISTS gestion INTEGER,
    ADD COLUMN IF NOT EXISTS nombre_solicitante VARCHAR(255),
    ADD COLUMN IF NOT EXISTS accion VARCHAR(255),
    ADD COLUMN IF NOT EXISTS proveido TEXT,
    ADD COLUMN IF NOT EXISTS estado VARCHAR(50),
    ADD COLUMN IF NOT EXISTS id_usuario_destino BIGINT,
    ADD COLUMN IF NOT EXISTS id_usuario_emisor BIGINT;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.table_constraints
        WHERE constraint_name = 'fk_hoja_ruta_usuario_destino'
          AND table_name = 'hoja_ruta'
    ) THEN
        ALTER TABLE hoja_ruta
            ADD CONSTRAINT fk_hoja_ruta_usuario_destino
                FOREIGN KEY (id_usuario_destino) REFERENCES usuario (id_usuario);
    END IF;
END $$;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.table_constraints
        WHERE constraint_name = 'fk_hoja_ruta_usuario_emisor'
          AND table_name = 'hoja_ruta'
    ) THEN
        ALTER TABLE hoja_ruta
            ADD CONSTRAINT fk_hoja_ruta_usuario_emisor
                FOREIGN KEY (id_usuario_emisor) REFERENCES usuario (id_usuario);
    END IF;
END $$;

ALTER TABLE derivacion
    ADD COLUMN IF NOT EXISTS accion VARCHAR(255);

ALTER TABLE derivacion
    ADD COLUMN IF NOT EXISTS id_remitente BIGINT,
    ADD COLUMN IF NOT EXISTS id_destinatario BIGINT;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.table_constraints
        WHERE constraint_name = 'fk_derivacion_remitente'
          AND table_name = 'derivacion'
    ) THEN
        ALTER TABLE derivacion
            ADD CONSTRAINT fk_derivacion_remitente
                FOREIGN KEY (id_remitente) REFERENCES usuario (id_usuario);
    END IF;
END $$;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.table_constraints
        WHERE constraint_name = 'fk_derivacion_destinatario'
          AND table_name = 'derivacion'
    ) THEN
        ALTER TABLE derivacion
            ADD CONSTRAINT fk_derivacion_destinatario
                FOREIGN KEY (id_destinatario) REFERENCES usuario (id_usuario);
    END IF;
END $$;
