ALTER TABLE cotizaciones ADD COLUMN validez_dias INT NOT NULL DEFAULT 7;
ALTER TABLE cotizaciones ADD COLUMN fecha_vencimiento DATE NULL;
ALTER TABLE cotizaciones ADD COLUMN igv_porcentaje DECIMAL(5,2) NOT NULL DEFAULT 18.00;
ALTER TABLE cotizaciones ADD COLUMN modo_igv VARCHAR(32) NOT NULL DEFAULT 'PRECIOS_INCLUYEN_IGV';
ALTER TABLE cotizaciones ADD COLUMN descuento_general_porcentaje DECIMAL(5,2) NOT NULL DEFAULT 0.00;
ALTER TABLE cotizaciones ADD COLUMN forma_pago VARCHAR(255) NULL;
ALTER TABLE cotizaciones ADD COLUMN tiempo_entrega VARCHAR(255) NULL;
ALTER TABLE cotizaciones ADD COLUMN lugar_entrega VARCHAR(500) NULL;

ALTER TABLE cotizacion_detalle ADD COLUMN unidad VARCHAR(30) NULL;
ALTER TABLE cotizacion_detalle ADD COLUMN descuento_porcentaje DECIMAL(5,2) NOT NULL DEFAULT 0.00;
ALTER TABLE cotizacion_detalle ADD COLUMN bruto DECIMAL(14,2) NOT NULL DEFAULT 0.00;
ALTER TABLE cotizacion_detalle ADD COLUMN descuento DECIMAL(14,2) NOT NULL DEFAULT 0.00;
