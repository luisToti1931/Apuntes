SET NAMES utf8mb4;
USE poblado;
ALTER DATABASE poblado CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE TABLE monitores (
 id INT AUTO_INCREMENT PRIMARY KEY,
 nombre VARCHAR(80) NOT NULL,
 apellidos VARCHAR(100) NOT NULL,
 email VARCHAR(120) NOT NULL UNIQUE,
 telefono VARCHAR(20) NOT NULL,
 especialidad VARCHAR(80) NOT NULL,
 activo BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE participantes (
 id INT AUTO_INCREMENT PRIMARY KEY,
 nombre VARCHAR(80) NOT NULL,
 apellidos VARCHAR(100) NOT NULL,
 edad INT NOT NULL CHECK (edad BETWEEN 3 AND 100),
 email VARCHAR(120) NOT NULL UNIQUE,
 telefono VARCHAR(20) NOT NULL,
 municipio VARCHAR(80) NOT NULL
);
CREATE TABLE talleres (
 id INT AUTO_INCREMENT PRIMARY KEY,
 nombre VARCHAR(100) NOT NULL UNIQUE,
 descripcion VARCHAR(200) NOT NULL,
 monitor_id INT NOT NULL,
 fecha DATE NOT NULL,
 ubicacion VARCHAR(80) NOT NULL,
 precio DECIMAL(8,2) NOT NULL CHECK (precio >= 0),
 capacidad INT NOT NULL CHECK (capacidad > 0),
 plazas_disponibles INT NOT NULL,
 CONSTRAINT chk_plazas CHECK (plazas_disponibles BETWEEN 0 AND capacidad),
 FOREIGN KEY (monitor_id) REFERENCES monitores(id)
);
CREATE TABLE inscripciones (
 id INT AUTO_INCREMENT PRIMARY KEY,
 taller_id INT NOT NULL,
 participante_id INT NOT NULL,
 fecha_inscripcion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 importe DECIMAL(8,2) NOT NULL CHECK (importe >= 0),
 referencia VARCHAR(40) NOT NULL UNIQUE,
 CONSTRAINT uq_inscripcion UNIQUE (taller_id, participante_id),
 FOREIGN KEY (taller_id) REFERENCES talleres(id),
 FOREIGN KEY (participante_id) REFERENCES participantes(id)
);
INSERT INTO monitores (id,nombre,apellidos,email,telefono,especialidad,activo) VALUES
(1,'Lucía','García Ruiz','lucia@example.test','600000001','Repostería',1),
(2,'Álvaro','Martín Díaz','alvaro@example.test','600000002','Carpintería',1),
(3,'Inés','Pérez León','ines@example.test','600000003','Artesanía',1),
(4,'Hugo','Sánchez Gil','hugo@example.test','600000004','Música',1),
(5,'Nerea','López Cano','nerea@example.test','600000005','Decoración',1);
INSERT INTO participantes (id,nombre,apellidos,edad,email,telefono,municipio) VALUES
(1,'Ángela','Ruiz','12','p01@example.test','611000001','Granada'),
(2,'Mario','Díaz',10,'p02@example.test','611000002','Armilla'),
(3,'Claudia','Pérez',9,'p03@example.test','611000003','Granada'),
(4,'José','León',14,'p04@example.test','611000004','Maracena'),
(5,'Sara','Gómez',11,'p05@example.test','611000005','Ogíjares'),
(6,'Óscar','López',13,'p06@example.test','611000006','Granada'),
(7,'Elena','Torres',8,'p07@example.test','611000007','La Zubia'),
(8,'Pablo','Molina',15,'p08@example.test','611000008','Granada'),
(9,'Irene','Navarro',12,'p09@example.test','611000009','Albolote'),
(10,'Raúl','Romero',16,'p10@example.test','611000010','Granada'),
(11,'Ana','Ortega',9,'p11@example.test','611000011','Armilla'),
(12,'Mateo','Vega',10,'p12@example.test','611000012','Granada');
INSERT INTO talleres (id,nombre,descripcion,monitor_id,fecha,ubicacion,precio,capacidad,plazas_disponibles) VALUES
(1,'Galletas de jengibre','Decoración de galletas',1,'2026-12-20','Cabaña dulce',8.50,8,5),
(2,'Juguetes de madera','Fabricación de juguetes',2,'2026-12-21','Taller del duende',12.00,6,3),
(3,'Adornos del árbol','Bolas y estrellas',3,'2026-12-22','Cabaña artesanal',6.00,3,0),
(4,'Villancicos en familia','Ensayo musical',4,'2026-12-23','Escenario',0.00,12,10),
(5,'Coronas navideñas','Decoración de puertas',5,'2026-12-24','Cabaña verde',9.50,8,8),
(6,'Cartas a los Reyes','Caligrafía creativa',3,'2026-12-26','Buzón real',4.00,5,3),
(7,'Chocolatería mágica','Elaboración de chocolate',1,'2026-12-27','Cabaña dulce',7.50,6,5),
(8,'Farolillos de invierno','Faroles de papel',5,'2026-12-28','Cabaña verde',5.00,6,6),
(9,'Campanas y ritmo','Percusión navideña',4,'2026-12-29','Escenario',3.50,5,4);
INSERT INTO inscripciones (taller_id,participante_id,fecha_inscripcion,importe,referencia) VALUES
(1,1,'2026-12-01 10:00:00',8.50,'NAV-001'),(1,2,'2026-12-01 10:05:00',8.50,'NAV-002'),(1,3,'2026-12-01 10:10:00',8.50,'NAV-003'),
(2,4,'2026-12-02 10:00:00',12.00,'NAV-004'),(2,5,'2026-12-02 10:05:00',12.00,'NAV-005'),(2,6,'2026-12-02 10:10:00',12.00,'NAV-006'),
(3,1,'2026-12-03 10:00:00',6.00,'NAV-007'),(3,7,'2026-12-03 10:05:00',6.00,'NAV-008'),(3,8,'2026-12-03 10:10:00',6.00,'NAV-009'),
(4,9,'2026-12-04 10:00:00',0.00,'NAV-010'),(4,10,'2026-12-04 10:05:00',0.00,'NAV-011'),
(6,2,'2026-12-05 10:00:00',4.00,'NAV-012'),(6,11,'2026-12-05 10:05:00',4.00,'NAV-013'),
(7,12,'2026-12-06 10:00:00',7.50,'NAV-014'),(9,8,'2026-12-07 10:00:00',3.50,'NAV-015');
