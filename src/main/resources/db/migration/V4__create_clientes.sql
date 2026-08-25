CREATE TABLE clientes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tipo_documento VARCHAR(20) NULL,
    numero_documento VARCHAR(30) NULL,
    razon_social VARCHAR(255) NOT NULL,
    nombre_comercial VARCHAR(255) NULL,
    direccion VARCHAR(500) NULL,
    telefono VARCHAR(50) NULL,
    correo VARCHAR(255) NULL,
    contacto VARCHAR(255) NULL,
    activo BOOLEAN NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT uk_clientes_numero_documento UNIQUE (numero_documento)
);
