CREATE TABLE IF NOT EXISTS rol (
    codigo VARCHAR(20) PRIMARY KEY
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS usuario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre_usuario VARCHAR(40) NOT NULL UNIQUE,
    nombre_visible VARCHAR(100) NOT NULL,
    clave_hash VARCHAR(100) NOT NULL,
    rol_codigo VARCHAR(20) NOT NULL,
    habilitado BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_codigo) REFERENCES rol(codigo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS paciente (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dni CHAR(8) NOT NULL UNIQUE,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    CONSTRAINT ck_paciente_dni CHECK (dni REGEXP '^[0-9]{8}$'),
    INDEX ix_paciente_apellidos (apellidos, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS historia_clinica (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero VARCHAR(24) NOT NULL UNIQUE,
    paciente_id BIGINT NOT NULL UNIQUE,
    servicio VARCHAR(100) NOT NULL,
    estado VARCHAR(28) NOT NULL,
    CONSTRAINT fk_historia_paciente FOREIGN KEY (paciente_id) REFERENCES paciente(id),
    CONSTRAINT ck_historia_estado CHECK (estado IN ('DIGITALIZADO', 'PARCIAL', 'PENDIENTE_INDEXACION')),
    INDEX ix_historia_estado (estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS documento_clinico (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    historia_id BIGINT NOT NULL,
    titulo VARCHAR(140) NOT NULL,
    fecha DATE NOT NULL,
    estado VARCHAR(28) NOT NULL,
    contenido TEXT,
    CONSTRAINT fk_documento_historia FOREIGN KEY (historia_id) REFERENCES historia_clinica(id),
    CONSTRAINT ck_documento_estado CHECK (estado IN ('DISPONIBLE', 'PENDIENTE_INDEXACION')),
    CONSTRAINT ck_documento_contenido CHECK (
        (estado = 'DISPONIBLE' AND contenido IS NOT NULL AND CHAR_LENGTH(TRIM(contenido)) > 0)
        OR (estado = 'PENDIENTE_INDEXACION' AND contenido IS NULL)
    ),
    INDEX ix_documento_historia_fecha (historia_id, fecha, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS guia (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(140) NOT NULL,
    categoria VARCHAR(20) NOT NULL,
    version VARCHAR(24) NOT NULL,
    fecha_vigencia DATE NOT NULL,
    archivo_pdf MEDIUMBLOB NOT NULL,
    CONSTRAINT uk_guia_edicion UNIQUE (categoria, titulo, version),
    CONSTRAINT ck_guia_categoria CHECK (categoria IN ('CLINICA', 'DIGITALIZACION')),
    INDEX ix_guia_categoria_vigencia (categoria, fecha_vigencia, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS auditoria (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha_hora TIMESTAMP(6) NOT NULL,
    usuario VARCHAR(40) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    accion VARCHAR(36) NOT NULL,
    historia_id BIGINT,
    recurso_id BIGINT,
    resultado VARCHAR(24) NOT NULL,
    ip VARCHAR(45) NOT NULL,
    codigo_verificacion CHAR(24) UNIQUE,
    huella_pdf CHAR(64),
    INDEX ix_auditoria_fecha (fecha_hora, id),
    INDEX ix_auditoria_usuario_fecha (usuario, fecha_hora, id),
    INDEX ix_auditoria_accion_fecha (accion, fecha_hora, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
