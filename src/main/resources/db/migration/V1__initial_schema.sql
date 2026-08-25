CREATE TABLE categorias (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NULL,
    descripcion VARCHAR(255) NULL,
    imagen VARCHAR(500) NULL
);

CREATE TABLE productos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NULL,
    descripcion VARCHAR(255) NULL,
    imagen VARCHAR(255) NULL,
    marca VARCHAR(255) NULL,
    tipo VARCHAR(255) NULL,
    precio DECIMAL(10, 2) NULL,
    destacado BOOLEAN NOT NULL,
    activo BOOLEAN NOT NULL,
    categoria_id BIGINT NULL,
    CONSTRAINT fk_productos_categoria
        FOREIGN KEY (categoria_id) REFERENCES categorias (id)
);

CREATE TABLE producto_variante (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    precio DECIMAL(10, 2) NOT NULL,
    activo BOOLEAN NOT NULL,
    created_at DATETIME(6) NULL,
    updated_at DATETIME(6) NULL,
    producto_id BIGINT NOT NULL,
    CONSTRAINT fk_producto_variante_producto
        FOREIGN KEY (producto_id) REFERENCES productos (id)
);

CREATE TABLE productos_internos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NULL,
    precio DECIMAL(38, 2) NULL,
    unidad VARCHAR(255) NULL,
    marca VARCHAR(255) NULL,
    categoria VARCHAR(255) NULL,
    fecha_creacion DATETIME(6) NULL
);

CREATE TABLE cotizaciones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(255) NULL,
    cliente VARCHAR(255) NULL,
    ruc VARCHAR(255) NULL,
    telefono VARCHAR(255) NULL,
    correo VARCHAR(255) NULL,
    direccion TEXT NULL,
    observaciones TEXT NULL,
    subtotal DECIMAL(38, 2) NULL,
    igv DECIMAL(38, 2) NULL,
    total DECIMAL(38, 2) NULL,
    estado VARCHAR(255) NULL,
    moneda VARCHAR(3) NULL,
    mostrar_detalle_igv_pdf BOOLEAN NULL,
    fecha_creacion DATETIME(6) NULL
);

CREATE TABLE cotizacion_detalle (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cotizacion_id BIGINT NOT NULL,
    producto_interno_id BIGINT NULL,
    descripcion VARCHAR(255) NULL,
    cantidad DECIMAL(38, 2) NULL,
    precio_unitario DECIMAL(38, 2) NULL,
    total DECIMAL(38, 2) NULL,
    CONSTRAINT fk_cotizacion_detalle_cotizacion
        FOREIGN KEY (cotizacion_id) REFERENCES cotizaciones (id),
    CONSTRAINT fk_cotizacion_detalle_producto_interno
        FOREIGN KEY (producto_interno_id) REFERENCES productos_internos (id)
);

CREATE TABLE pedidos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(255) NULL,
    cliente VARCHAR(255) NULL,
    telefono VARCHAR(255) NULL,
    correo VARCHAR(255) NULL,
    direccion VARCHAR(255) NULL,
    distrito VARCHAR(255) NULL,
    metodo_pago VARCHAR(255) NULL,
    numero_operacion VARCHAR(255) NULL,
    observaciones TEXT NULL,
    total DECIMAL(38, 2) NULL,
    estado VARCHAR(255) NULL,
    fecha_creacion DATETIME(6) NULL
);

CREATE TABLE pedido_detalle (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id BIGINT NOT NULL,
    producto_id BIGINT NULL,
    producto_nombre VARCHAR(255) NULL,
    producto_imagen TEXT NULL,
    cantidad INTEGER NULL,
    precio DECIMAL(38, 2) NULL,
    subtotal DECIMAL(38, 2) NULL,
    CONSTRAINT fk_pedido_detalle_pedido
        FOREIGN KEY (pedido_id) REFERENCES pedidos (id)
);
