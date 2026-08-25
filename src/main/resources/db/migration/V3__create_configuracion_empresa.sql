CREATE TABLE configuracion_empresa (
    id BIGINT NOT NULL PRIMARY KEY,
    razon_social VARCHAR(255) NULL,
    nombre_comercial VARCHAR(255) NULL,
    ruc VARCHAR(11) NULL,
    direccion VARCHAR(500) NULL,
    telefono VARCHAR(50) NULL,
    whatsapp VARCHAR(50) NULL,
    correo VARCHAR(255) NULL,
    logo_url VARCHAR(500) NULL,
    moneda_predeterminada VARCHAR(3) NOT NULL,
    igv_porcentaje DECIMAL(5, 2) NOT NULL,
    validez_cotizacion_dias INTEGER NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT chk_configuracion_empresa_unica CHECK (id = 1)
);

INSERT INTO configuracion_empresa (
    id, moneda_predeterminada, igv_porcentaje, validez_cotizacion_dias, created_at, updated_at
) VALUES (1, 'PEN', 18.00, 7, CURRENT_TIMESTAMP(6), CURRENT_TIMESTAMP(6));
