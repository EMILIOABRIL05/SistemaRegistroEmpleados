CREATE DATABASE IF NOT EXISTS sistema_empleados
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE sistema_empleados;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS descuentos;
DROP TABLE IF EXISTS rostros_empleados;
DROP TABLE IF EXISTS asistencias;
DROP TABLE IF EXISTS empleados;
DROP TABLE IF EXISTS usuarios;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE usuarios (
    usuId INT AUTO_INCREMENT PRIMARY KEY,
    usuCedula VARCHAR(10) NOT NULL UNIQUE,
    usuContrasena VARCHAR(100) NOT NULL,
    usuRol ENUM('administrador','empleado') NOT NULL,
    usuActivo TINYINT(1) NOT NULL DEFAULT 1,
    INDEX idx_usuarios_cedula (usuCedula),
    INDEX idx_usuarios_rol (usuRol)
) ENGINE=InnoDB;

CREATE TABLE empleados (
    estId INT AUTO_INCREMENT PRIMARY KEY,
    usuId INT NOT NULL UNIQUE,
    estCedula VARCHAR(10) NOT NULL UNIQUE,
    estNombre VARCHAR(60) NOT NULL,
    estApellido VARCHAR(60) NOT NULL,
    estTelefono VARCHAR(15),
    estDepartamento VARCHAR(80) NOT NULL,
    estTipo ENUM('tiempo_completo','tiempo_parcial') NOT NULL,
    estSueldoBase DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    estTarifaHora DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    estFechaIngreso DATE NOT NULL,
    estActivo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT fk_empleados_usuarios
      FOREIGN KEY (usuId) REFERENCES usuarios(usuId)
      ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_empleados_cedula (estCedula),
    INDEX idx_empleados_tipo (estTipo),
    INDEX idx_empleados_activo (estActivo)
) ENGINE=InnoDB;

CREATE TABLE asistencias (
    asiId INT AUTO_INCREMENT PRIMARY KEY,
    estId INT NOT NULL,
    asiFecha DATE NOT NULL,
    asiHoraEntrada TIME,
    asiHoraSalidaAlmuerzo TIME,
    asiHoraRegresoAlmuerzo TIME,
    asiHoraSalida TIME,
    asiJornada ENUM('manana','tarde','completa') NOT NULL DEFAULT 'completa',
    asiMinutosAtraso INT NOT NULL DEFAULT 0,
    asiMinutosSalidaAnticipada INT NOT NULL DEFAULT 0,
    asiDescuentoTotal DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    asiHorasTrabajadas DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_asistencias_empleados
      FOREIGN KEY (estId) REFERENCES empleados(estId)
      ON UPDATE CASCADE ON DELETE RESTRICT,
    UNIQUE KEY uq_asistencia_empleado_fecha (estId, asiFecha),
    INDEX idx_asistencias_fecha (asiFecha)
) ENGINE=InnoDB;

CREATE TABLE descuentos (
    desId INT AUTO_INCREMENT PRIMARY KEY,
    asiId INT NOT NULL,
    desTipo ENUM('atraso','salida_anticipada') NOT NULL,
    desMinutos INT NOT NULL,
    desValor DECIMAL(10,2) NOT NULL,
    desDescripcion VARCHAR(200),
    CONSTRAINT fk_descuentos_asistencias
      FOREIGN KEY (asiId) REFERENCES asistencias(asiId)
      ON UPDATE CASCADE ON DELETE CASCADE,
    INDEX idx_descuentos_tipo (desTipo)
) ENGINE=InnoDB;

CREATE TABLE rostros_empleados (
    rosId INT AUTO_INCREMENT PRIMARY KEY,
    estId INT NOT NULL UNIQUE,
    rosRutaCarpeta VARCHAR(255) NOT NULL,
    rosRutaModelo VARCHAR(255) NOT NULL,
    rosCantidadMuestras INT NOT NULL DEFAULT 0,
    rosFechaRegistro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    rosActivo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT fk_rostros_empleados
      FOREIGN KEY (estId) REFERENCES empleados(estId)
      ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_rostros_activo (rosActivo)
) ENGINE=InnoDB;

INSERT INTO usuarios (usuCedula, usuContrasena, usuRol, usuActivo) VALUES
('1800000000','admin123','administrador',1),
('1800000001','emp123','empleado',1),
('1800000002','emp123','empleado',1),
('1800000003','emp123','empleado',1),
('1800000004','emp123','empleado',1),
('1800000005','emp123','empleado',1),
('1800000006','emp123','empleado',1),
('1800000007','emp123','empleado',1),
('1800000008','emp123','empleado',1),
('1800000009','emp123','empleado',1),
('1800000010','emp123','empleado',1);

INSERT INTO empleados
(usuId, estCedula, estNombre, estApellido, estTelefono, estDepartamento, estTipo, estSueldoBase, estTarifaHora, estFechaIngreso, estActivo)
SELECT usuId, usuCedula, 'Ana', 'Lopez', '0991000001', 'Administracion', 'tiempo_completo', 1500.00, 0.00, '2025-01-10', 1 FROM usuarios WHERE usuCedula='1800000001'
UNION ALL SELECT usuId, usuCedula, 'Carlos', 'Mora', '0991000002', 'Sistemas', 'tiempo_completo', 1500.00, 0.00, '2025-02-15', 1 FROM usuarios WHERE usuCedula='1800000002'
UNION ALL SELECT usuId, usuCedula, 'Diana', 'Perez', '0991000003', 'Contabilidad', 'tiempo_completo', 1500.00, 0.00, '2025-03-01', 1 FROM usuarios WHERE usuCedula='1800000003'
UNION ALL SELECT usuId, usuCedula, 'Luis', 'Vega', '0991000004', 'Talento Humano', 'tiempo_completo', 1500.00, 0.00, '2025-04-20', 1 FROM usuarios WHERE usuCedula='1800000004'
UNION ALL SELECT usuId, usuCedula, 'Maria', 'Silva', '0991000005', 'Ventas', 'tiempo_completo', 1500.00, 0.00, '2025-05-12', 1 FROM usuarios WHERE usuCedula='1800000005'
UNION ALL SELECT usuId, usuCedula, 'Jose', 'Castro', '0991000006', 'Soporte', 'tiempo_parcial', 0.00, 5.00, '2025-06-03', 1 FROM usuarios WHERE usuCedula='1800000006'
UNION ALL SELECT usuId, usuCedula, 'Elena', 'Ruiz', '0991000007', 'Marketing', 'tiempo_parcial', 0.00, 5.00, '2025-07-18', 1 FROM usuarios WHERE usuCedula='1800000007'
UNION ALL SELECT usuId, usuCedula, 'Pedro', 'Naranjo', '0991000008', 'Bodega', 'tiempo_parcial', 0.00, 5.00, '2025-08-22', 1 FROM usuarios WHERE usuCedula='1800000008'
UNION ALL SELECT usuId, usuCedula, 'Sofia', 'Mejia', '0991000009', 'Recepcion', 'tiempo_parcial', 0.00, 5.00, '2025-09-14', 1 FROM usuarios WHERE usuCedula='1800000009'
UNION ALL SELECT usuId, usuCedula, 'Miguel', 'Torres', '0991000010', 'Logistica', 'tiempo_parcial', 0.00, 5.00, '2025-10-05', 1 FROM usuarios WHERE usuCedula='1800000010';

INSERT INTO asistencias
(estId, asiFecha, asiHoraEntrada, asiHoraSalida, asiJornada, asiMinutosAtraso, asiMinutosSalidaAnticipada, asiDescuentoTotal, asiHorasTrabajadas)
SELECT estId, '2026-05-18', '08:00:00', '17:00:00', 'completa', 0, 0, 0.00, 8.00 FROM empleados WHERE estCedula='1800000001'
UNION ALL SELECT estId, '2026-05-18', '08:15:00', '17:00:00', 'completa', 15, 0, 3.00, 7.75 FROM empleados WHERE estCedula='1800000002'
UNION ALL SELECT estId, '2026-05-18', '08:00:00', '16:40:00', 'completa', 0, 20, 4.00, 7.67 FROM empleados WHERE estCedula='1800000003'
UNION ALL SELECT estId, '2026-05-19', '08:10:00', '16:45:00', 'completa', 10, 15, 5.00, 7.58 FROM empleados WHERE estCedula='1800000004'
UNION ALL SELECT estId, '2026-05-19', '08:00:00', '13:00:00', 'manana', 0, 0, 0.00, 5.00 FROM empleados WHERE estCedula='1800000006'
UNION ALL SELECT estId, '2026-05-19', '08:20:00', '12:50:00', 'manana', 20, 10, 6.00, 4.50 FROM empleados WHERE estCedula='1800000007'
UNION ALL SELECT estId, '2026-05-20', '13:00:00', '17:00:00', 'tarde', 300, 0, 60.00, 4.00 FROM empleados WHERE estCedula='1800000008';

INSERT INTO descuentos (asiId, desTipo, desMinutos, desValor, desDescripcion)
SELECT asiId, 'atraso', asiMinutosAtraso, asiMinutosAtraso * 0.20, 'Descuento por atraso' FROM asistencias WHERE asiMinutosAtraso > 0
UNION ALL
SELECT asiId, 'salida_anticipada', asiMinutosSalidaAnticipada, asiMinutosSalidaAnticipada * 0.20, 'Descuento por salida anticipada' FROM asistencias WHERE asiMinutosSalidaAnticipada > 0;
