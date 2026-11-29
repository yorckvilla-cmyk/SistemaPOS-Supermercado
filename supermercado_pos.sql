-- Supermercado POS | JDK 21 | ejecutar el archivo completo una vez en una BD nueva.
-- Importes en bolivianos (BOB). Los resultados históricos se ubican en ayer y anteayer.
-- El script no borra bases de datos ni reemplaza registros.
CREATE DATABASE IF NOT EXISTS supermercado_pos CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE supermercado_pos;
SET NAMES utf8mb4;

CREATE TABLE producto (
    id_producto INT PRIMARY KEY AUTO_INCREMENT,
    codigo VARCHAR(32) NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL,
    precio_unitario DECIMAL(11,2) NOT NULL CHECK (precio_unitario > 0),
    stock INT NOT NULL CHECK (stock >= 0),
    activo BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE cliente (
    id_cliente INT PRIMARY KEY AUTO_INCREMENT,
    ci VARCHAR(25) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    nit VARCHAR(25) NOT NULL,
    razon_social VARCHAR(120) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE cajero (
    id_cajero INT PRIMARY KEY AUTO_INCREMENT,
    ci VARCHAR(25) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    codigo_empleado VARCHAR(25) NOT NULL UNIQUE,
    turno VARCHAR(30) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE caja (
    id_caja INT PRIMARY KEY AUTO_INCREMENT,
    numero_caja INT NOT NULL UNIQUE CHECK (numero_caja > 0),
    monto_inicial DECIMAL(11,2) NOT NULL DEFAULT 0 CHECK (monto_inicial >= 0),
    estado_abierta BOOLEAN NOT NULL DEFAULT FALSE
) ENGINE=InnoDB;

CREATE TABLE apertura_caja (
    id_apertura INT PRIMARY KEY AUTO_INCREMENT,
    id_caja INT NOT NULL,
    id_cajero INT NOT NULL,
    fecha_apertura DATETIME NOT NULL,
    monto_inicial DECIMAL(11,2) NOT NULL CHECK (monto_inicial >= 0),
    INDEX ix_apertura_caja (id_caja, id_apertura),
    CONSTRAINT fk_apertura_caja FOREIGN KEY (id_caja) REFERENCES caja(id_caja),
    CONSTRAINT fk_apertura_cajero FOREIGN KEY (id_cajero) REFERENCES cajero(id_cajero)
) ENGINE=InnoDB;

CREATE TABLE venta (
    id_venta INT PRIMARY KEY AUTO_INCREMENT,
    id_apertura INT NOT NULL,
    id_cliente INT,
    id_cajero INT NOT NULL,
    fecha_hora DATETIME NOT NULL,
    subtotal DECIMAL(11,2) NOT NULL CHECK (subtotal >= 0),
    total_descuento DECIMAL(11,2) NOT NULL CHECK (total_descuento BETWEEN 0 AND subtotal),
    total_final DECIMAL(11,2) NOT NULL CHECK (total_final = subtotal - total_descuento),
    metodo_pago ENUM('EFECTIVO','TARJETA','QR') NOT NULL,
    monto_recibido DECIMAL(11,2),
    cambio DECIMAL(11,2),
    ultimos4_digitos CHAR(4),
    tipo_tarjeta VARCHAR(30),
    numero_autorizacion VARCHAR(64),
    codigo_transaccion VARCHAR(64),
    banco_origen VARCHAR(60),
    INDEX ix_venta_cajero_fecha (id_cajero, fecha_hora, id_venta),
    INDEX ix_venta_apertura_fecha (id_apertura, fecha_hora, id_venta),
    CONSTRAINT fk_venta_apertura FOREIGN KEY (id_apertura) REFERENCES apertura_caja(id_apertura),
    CONSTRAINT fk_venta_cliente FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente),
    CONSTRAINT fk_venta_cajero FOREIGN KEY (id_cajero) REFERENCES cajero(id_cajero),
    CONSTRAINT ck_venta_pago CHECK (
        (metodo_pago = 'EFECTIVO' AND monto_recibido IS NOT NULL AND cambio IS NOT NULL
            AND monto_recibido >= total_final AND cambio = monto_recibido - total_final)
        OR (metodo_pago = 'TARJETA' AND ultimos4_digitos IS NOT NULL
            AND tipo_tarjeta IS NOT NULL AND numero_autorizacion IS NOT NULL)
        OR (metodo_pago = 'QR' AND codigo_transaccion IS NOT NULL AND banco_origen IS NOT NULL)
    )
) ENGINE=InnoDB;

CREATE TABLE detalle_venta (
    id_detalle INT PRIMARY KEY AUTO_INCREMENT,
    id_venta INT NOT NULL,
    id_producto INT NOT NULL,
    codigo_producto VARCHAR(32) NOT NULL,
    nombre_producto VARCHAR(120) NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    precio_unitario DECIMAL(11,2) NOT NULL CHECK (precio_unitario > 0),
    subtotal_linea DECIMAL(11,2) NOT NULL CHECK (subtotal_linea = cantidad * precio_unitario),
    CONSTRAINT fk_detalle_venta FOREIGN KEY (id_venta) REFERENCES venta(id_venta),
    CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto) REFERENCES producto(id_producto)
) ENGINE=InnoDB;

CREATE TABLE comprobante (
    id_comprobante INT PRIMARY KEY AUTO_INCREMENT,
    id_venta INT NOT NULL UNIQUE,
    tipo ENUM('FACTURA','TICKET') NOT NULL,
    numero VARCHAR(24) NOT NULL UNIQUE,
    fecha_emision DATETIME NOT NULL,
    monto_total DECIMAL(11,2) NOT NULL CHECK (monto_total >= 0),
    nit_cliente VARCHAR(25),
    codigo_control VARCHAR(64),
    codigo_autorizacion VARCHAR(64),
    leyenda_pie VARCHAR(120),
    texto MEDIUMTEXT NOT NULL,
    CONSTRAINT fk_comprobante_venta FOREIGN KEY (id_venta) REFERENCES venta(id_venta),
    CONSTRAINT ck_comprobante_datos CHECK (
        (tipo='FACTURA' AND nit_cliente IS NOT NULL AND codigo_control IS NOT NULL AND codigo_autorizacion IS NOT NULL)
        OR (tipo='TICKET' AND leyenda_pie IS NOT NULL)
    )
) ENGINE=InnoDB;

CREATE TABLE cierre_caja (
    id_cierre INT PRIMARY KEY AUTO_INCREMENT,
    id_apertura INT NOT NULL UNIQUE,
    fecha_cierre DATETIME NOT NULL,
    total_efectivo DECIMAL(14,2) NOT NULL CHECK (total_efectivo >= 0),
    total_tarjeta DECIMAL(14,2) NOT NULL CHECK (total_tarjeta >= 0),
    total_qr DECIMAL(14,2) NOT NULL CHECK (total_qr >= 0),
    total_general DECIMAL(14,2) NOT NULL CHECK (total_general = total_efectivo + total_tarjeta + total_qr),
    INDEX ix_cierre_fecha (fecha_cierre, id_cierre),
    CONSTRAINT fk_cierre_apertura FOREIGN KEY (id_apertura) REFERENCES apertura_caja(id_apertura)
) ENGINE=InnoDB;

START TRANSACTION;
SET @dia1 = DATE_SUB(CURDATE(), INTERVAL 2 DAY);
SET @dia2 = DATE_SUB(CURDATE(), INTERVAL 1 DAY);
INSERT INTO producto (id_producto,codigo,nombre,precio_unitario,stock) VALUES
(1,'7771000000019','Arroz Grano de Oro 1 kg',9.50,86),
(2,'7771000000026','Azúcar Guabirá 1 kg',7.80,90),
(3,'7771000000033','Aceite Fino 900 ml',14.50,44),
(4,'7771000000040','Fideo corbata 400 g',5.40,70),
(5,'7771000000057','Harina de trigo 1 kg',8.25,53),
(6,'7771000000064','Leche entera PIL 946 ml',7.60,62),
(7,'7771000000071','Yogur frutilla 1 L',13.50,27),
(8,'7771000000088','Queso fresco 250 g',18.90,24),
(9,'7771000000095','Pan molde 500 g',12.40,19),
(10,'7771000000101','Mantequilla sin sal 200 g',18.50,16),
(11,'7771000000118','Café instantáneo 85 g',28.00,28),
(12,'7771000000125','Té de manzanilla 25 sobres',9.90,40),
(13,'7771000000132','Avena instantánea 400 g',10.50,37),
(14,'7771000000149','Galletas de vainilla 150 g',6.30,56),
(15,'7771000000156','Chocolate amargo 80 g',12.00,33),
(16,'7771000000163','Atún en agua 170 g',16.50,42),
(17,'7771000000170','Sardinas en tomate 155 g',8.90,33),
(18,'7771000000187','Sal yodada 1 kg',3.30,59),
(19,'7771000000194','Agua sin gas 2 L',5.50,77),
(20,'7771000000200','Refresco de cola 2 L',12.80,32),
(21,'7771000000217','Detergente en polvo 800 g',21.90,31),
(22,'7771000000224','Jabón de tocador 90 g',5.90,42),
(23,'7771000000231','Papel higiénico 4 rollos',14.60,36),
(24,'7771000000248','Lenteja 500 g',9.20,41),
(25,'7771000000255','Quinua real 500 g',19.70,26);

INSERT INTO cliente (id_cliente,ci,nombre,nit,razon_social) VALUES
(1,'4872519 LP','Daniela Mamani','4872519017','Daniela Mamani'),
(2,'6412738 CB','Luis Vargas','6412738018','Luis Vargas'),
(3,'5874210 SC','María Flores','5874210011','María Flores'),
(4,'7348216 LP','Javier Rojas','7348216012','Distribuidora Illimani'),
(5,'6285137 CB','Lucía Quispe','6285137015','Lucía Quispe'),
(6,'7528641 SC','Camila Suárez','7528641013','Servicios Oriente');

INSERT INTO cajero (id_cajero,ci,nombre,codigo_empleado,turno) VALUES
(1,'6182047 LP','Ana Choque','CAJ-001','Mañana'),
(2,'7436952 CB','Diego Fernández','CAJ-002','Tarde'),
(3,'8295164 SC','Valeria Ríos','CAJ-003','Mixto');

INSERT INTO caja (id_caja,numero_caja,monto_inicial,estado_abierta) VALUES (1,1,250.00,FALSE);
INSERT INTO apertura_caja (id_apertura,id_caja,id_cajero,fecha_apertura,monto_inicial) VALUES
(1,1,1,DATE_ADD(@dia1, INTERVAL 8 HOUR),200.00),
(2,1,2,DATE_ADD(@dia2, INTERVAL 8 HOUR),250.00);

INSERT INTO venta (id_venta,id_apertura,id_cliente,id_cajero,fecha_hora,subtotal,total_descuento,total_final,
metodo_pago,monto_recibido,cambio,ultimos4_digitos,tipo_tarjeta,numero_autorizacion,codigo_transaccion,banco_origen) VALUES
(1,1,NULL,1,DATE_ADD(@dia1, INTERVAL 9 HOUR),26.80,0.00,26.80,'EFECTIVO',50.00,23.20,NULL,NULL,NULL,NULL,NULL),
(2,1,1,2,DATE_ADD(@dia1, INTERVAL 10 HOUR),37.25,2.25,35.00,'TARJETA',NULL,NULL,'1202','Débito','AUT-MUESTRA-2',NULL,NULL),
(3,1,2,1,DATE_ADD(@dia1, INTERVAL 12 HOUR),27.60,0.00,27.60,'QR',NULL,NULL,NULL,NULL,NULL,'QR-MUESTRA-3','Banco Unión'),
(4,1,3,3,DATE_ADD(@dia1, INTERVAL 17 HOUR),49.00,0.00,49.00,'EFECTIVO',100.00,51.00,NULL,NULL,NULL,NULL,NULL),
(5,2,4,2,DATE_ADD(@dia2, INTERVAL 9 HOUR),36.30,0.00,36.30,'QR',NULL,NULL,NULL,NULL,NULL,'QR-MUESTRA-5','Banco Nacional de Bolivia'),
(6,2,5,3,DATE_ADD(@dia2, INTERVAL 10 HOUR),33.70,3.00,30.70,'TARJETA',NULL,NULL,'1206','Débito','AUT-MUESTRA-6',NULL,NULL),
(7,2,NULL,1,DATE_ADD(@dia2, INTERVAL 12 HOUR),22.80,0.00,22.80,'EFECTIVO',30.00,7.20,NULL,NULL,NULL,NULL,NULL),
(8,2,6,2,DATE_ADD(@dia2, INTERVAL 17 HOUR),38.10,1.10,37.00,'QR',NULL,NULL,NULL,NULL,NULL,'QR-MUESTRA-8','Banco Nacional de Bolivia');

INSERT INTO detalle_venta
(id_detalle,id_venta,id_producto,codigo_producto,nombre_producto,cantidad,precio_unitario,subtotal_linea) VALUES
(1,1,1,'7771000000019','Arroz Grano de Oro 1 kg',2,9.50,19.00),
(2,1,2,'7771000000026','Azúcar Guabirá 1 kg',1,7.80,7.80),
(3,2,3,'7771000000033','Aceite Fino 900 ml',2,14.50,29.00),
(4,2,5,'7771000000057','Harina de trigo 1 kg',1,8.25,8.25),
(5,3,6,'7771000000064','Leche entera PIL 946 ml',2,7.60,15.20),
(6,3,9,'7771000000095','Pan molde 500 g',1,12.40,12.40),
(7,4,11,'7771000000118','Café instantáneo 85 g',1,28.00,28.00),
(8,4,13,'7771000000132','Avena instantánea 400 g',2,10.50,21.00),
(9,5,16,'7771000000163','Atún en agua 170 g',2,16.50,33.00),
(10,5,18,'7771000000187','Sal yodada 1 kg',1,3.30,3.30),
(11,6,21,'7771000000217','Detergente en polvo 800 g',1,21.90,21.90),
(12,6,22,'7771000000224','Jabón de tocador 90 g',2,5.90,11.80),
(13,7,19,'7771000000194','Agua sin gas 2 L',3,5.50,16.50),
(14,7,14,'7771000000149','Galletas de vainilla 150 g',1,6.30,6.30),
(15,8,24,'7771000000248','Lenteja 500 g',2,9.20,18.40),
(16,8,25,'7771000000255','Quinua real 500 g',1,19.70,19.70);

INSERT INTO comprobante
(id_comprobante,id_venta,tipo,numero,fecha_emision,monto_total,nit_cliente,codigo_control,codigo_autorizacion,leyenda_pie,texto) VALUES
(1,1,'TICKET','T-000001',DATE_ADD(@dia1, INTERVAL 9 HOUR),26.80,NULL,NULL,NULL,'Gracias por su compra.',CONCAT('TICKET T-000001
Fecha: ', DATE_ADD(@dia1, INTERVAL 9 HOUR), '
Cajero: Ana Choque

Producto | Cant. | P. unit. | Importe
Arroz Grano de Oro 1 kg | 2 | Bs 9.50 | Bs 19.00
Azúcar Guabirá 1 kg | 1 | Bs 7.80 | Bs 7.80

Subtotal: Bs 26.80
Descuento: Bs 0.00
Pago: EFECTIVO
Recibido: Bs 50.00
Cambio: Bs 23.20
Total: Bs 26.80
Gracias por su compra.
')),
(2,2,'FACTURA','F-000002',DATE_ADD(@dia1, INTERVAL 10 HOUR),35.00,'4872519017','DEMO-2','DEMO',NULL,CONCAT('FACTURA DE DEMOSTRACIÓN F-000002
Fecha: ', DATE_ADD(@dia1, INTERVAL 10 HOUR), '
Cajero: Diego Fernández
Razón social: Daniela Mamani

Producto | Cant. | P. unit. | Importe
Aceite Fino 900 ml | 2 | Bs 14.50 | Bs 29.00
Harina de trigo 1 kg | 1 | Bs 8.25 | Bs 8.25

Subtotal: Bs 37.25
Descuento: Bs 2.25
Pago: TARJETA
Total: Bs 35.00
NIT cliente: 4872519017
Código de control: DEMO-2
Autorización: DEMO
Sin validez fiscal.
')),
(3,3,'TICKET','T-000003',DATE_ADD(@dia1, INTERVAL 12 HOUR),27.60,NULL,NULL,NULL,'Gracias por su compra.',CONCAT('TICKET T-000003
Fecha: ', DATE_ADD(@dia1, INTERVAL 12 HOUR), '
Cajero: Ana Choque

Producto | Cant. | P. unit. | Importe
Leche entera PIL 946 ml | 2 | Bs 7.60 | Bs 15.20
Pan molde 500 g | 1 | Bs 12.40 | Bs 12.40

Subtotal: Bs 27.60
Descuento: Bs 0.00
Pago: QR
Total: Bs 27.60
Gracias por su compra.
')),
(4,4,'FACTURA','F-000004',DATE_ADD(@dia1, INTERVAL 17 HOUR),49.00,'5874210011','DEMO-4','DEMO',NULL,CONCAT('FACTURA DE DEMOSTRACIÓN F-000004
Fecha: ', DATE_ADD(@dia1, INTERVAL 17 HOUR), '
Cajero: Valeria Ríos
Razón social: María Flores

Producto | Cant. | P. unit. | Importe
Café instantáneo 85 g | 1 | Bs 28.00 | Bs 28.00
Avena instantánea 400 g | 2 | Bs 10.50 | Bs 21.00

Subtotal: Bs 49.00
Descuento: Bs 0.00
Pago: EFECTIVO
Recibido: Bs 100.00
Cambio: Bs 51.00
Total: Bs 49.00
NIT cliente: 5874210011
Código de control: DEMO-4
Autorización: DEMO
Sin validez fiscal.
')),
(5,5,'FACTURA','F-000005',DATE_ADD(@dia2, INTERVAL 9 HOUR),36.30,'7348216012','DEMO-5','DEMO',NULL,CONCAT('FACTURA DE DEMOSTRACIÓN F-000005
Fecha: ', DATE_ADD(@dia2, INTERVAL 9 HOUR), '
Cajero: Diego Fernández
Razón social: Distribuidora Illimani

Producto | Cant. | P. unit. | Importe
Atún en agua 170 g | 2 | Bs 16.50 | Bs 33.00
Sal yodada 1 kg | 1 | Bs 3.30 | Bs 3.30

Subtotal: Bs 36.30
Descuento: Bs 0.00
Pago: QR
Total: Bs 36.30
NIT cliente: 7348216012
Código de control: DEMO-5
Autorización: DEMO
Sin validez fiscal.
')),
(6,6,'TICKET','T-000006',DATE_ADD(@dia2, INTERVAL 10 HOUR),30.70,NULL,NULL,NULL,'Gracias por su compra.',CONCAT('TICKET T-000006
Fecha: ', DATE_ADD(@dia2, INTERVAL 10 HOUR), '
Cajero: Valeria Ríos

Producto | Cant. | P. unit. | Importe
Detergente en polvo 800 g | 1 | Bs 21.90 | Bs 21.90
Jabón de tocador 90 g | 2 | Bs 5.90 | Bs 11.80

Subtotal: Bs 33.70
Descuento: Bs 3.00
Pago: TARJETA
Total: Bs 30.70
Gracias por su compra.
')),
(7,7,'TICKET','T-000007',DATE_ADD(@dia2, INTERVAL 12 HOUR),22.80,NULL,NULL,NULL,'Gracias por su compra.',CONCAT('TICKET T-000007
Fecha: ', DATE_ADD(@dia2, INTERVAL 12 HOUR), '
Cajero: Ana Choque

Producto | Cant. | P. unit. | Importe
Agua sin gas 2 L | 3 | Bs 5.50 | Bs 16.50
Galletas de vainilla 150 g | 1 | Bs 6.30 | Bs 6.30

Subtotal: Bs 22.80
Descuento: Bs 0.00
Pago: EFECTIVO
Recibido: Bs 30.00
Cambio: Bs 7.20
Total: Bs 22.80
Gracias por su compra.
')),
(8,8,'FACTURA','F-000008',DATE_ADD(@dia2, INTERVAL 17 HOUR),37.00,'7528641013','DEMO-8','DEMO',NULL,CONCAT('FACTURA DE DEMOSTRACIÓN F-000008
Fecha: ', DATE_ADD(@dia2, INTERVAL 17 HOUR), '
Cajero: Diego Fernández
Razón social: Servicios Oriente

Producto | Cant. | P. unit. | Importe
Lenteja 500 g | 2 | Bs 9.20 | Bs 18.40
Quinua real 500 g | 1 | Bs 19.70 | Bs 19.70

Subtotal: Bs 38.10
Descuento: Bs 1.10
Pago: QR
Total: Bs 37.00
NIT cliente: 7528641013
Código de control: DEMO-8
Autorización: DEMO
Sin validez fiscal.
'));

INSERT INTO cierre_caja (id_cierre,id_apertura,fecha_cierre,total_efectivo,total_tarjeta,total_qr,total_general) VALUES
(1,1,DATE_ADD(@dia1, INTERVAL 19 HOUR),75.80,35.00,27.60,138.40),
(2,2,DATE_ADD(@dia2, INTERVAL 19 HOUR),22.80,30.70,73.30,126.80);
COMMIT;
