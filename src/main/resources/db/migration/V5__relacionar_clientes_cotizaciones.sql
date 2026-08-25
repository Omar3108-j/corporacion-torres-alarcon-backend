ALTER TABLE cotizaciones ADD COLUMN cliente_id BIGINT NULL;
CREATE INDEX idx_cotizaciones_cliente_id ON cotizaciones (cliente_id);
ALTER TABLE cotizaciones ADD CONSTRAINT fk_cotizaciones_cliente
    FOREIGN KEY (cliente_id) REFERENCES clientes (id);
