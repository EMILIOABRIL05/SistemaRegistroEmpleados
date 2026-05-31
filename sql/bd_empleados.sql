-- ============================================================
-- BASE DE DATOS: Sistema de Registro de Empleados
-- Universidad Técnica de Ambato
-- Motor: MySQL (XAMPP / phpMyAdmin)
-- ============================================================

CREATE DATABASE IF NOT EXISTS bd_empleados
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE bd_empleados;

-- ============================================================
-- TABLA: usuarios  (perfiles: ADMIN / EMPLEADO)
-- ============================================================
CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario    INT          NOT NULL AUTO_INCREMENT,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,          -- SHA-256 en hex
    perfil        ENUM('ADMIN','EMPLEADO') NOT NULL DEFAULT 'EMPLEADO',
    activo        TINYINT(1)   NOT NULL DEFAULT 1,
    PRIMARY KEY (id_usuario)
) ENGINE=InnoDB;

-- ============================================================
-- TABLA: empleados
-- ============================================================
CREATE TABLE IF NOT EXISTS empleados (
    id_empleado   INT          NOT NULL AUTO_INCREMENT,
    cedula        VARCHAR(13)  NOT NULL UNIQUE,   -- cédula ecuatoriana (10 dígitos)
    nombres       VARCHAR(100) NOT NULL,
    apellidos     VARCHAR(100) NOT NULL,
    correo        VARCHAR(150)          DEFAULT NULL,
    telefono      VARCHAR(15)           DEFAULT NULL,
    cargo         VARCHAR(100)          DEFAULT NULL,
    tipo_jornada  ENUM('COMPLETO','PARCIAL') NOT NULL,
    -- COMPLETO: sueldo fijo 1500 USD/mes
    -- PARCIAL : 5 USD/hora, máx 8 h/día
    fecha_ingreso DATE         NOT NULL,
    activo        TINYINT(1)   NOT NULL DEFAULT 1,
    id_usuario    INT                   DEFAULT NULL,   -- cuenta de acceso (si aplica)
    PRIMARY KEY (id_empleado),
    CONSTRAINT fk_emp_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ============================================================
-- TABLA: asistencias
-- ============================================================
CREATE TABLE IF NOT EXISTS asistencias (
    id_asistencia  INT       NOT NULL AUTO_INCREMENT,
    id_empleado    INT       NOT NULL,
    fecha          DATE      NOT NULL,
    -- Jornada mañana
    entrada_manana TIME               DEFAULT NULL,   -- esperado 08:00
    salida_manana  TIME               DEFAULT NULL,   -- esperado 13:00
    -- Jornada tarde
    entrada_tarde  TIME               DEFAULT NULL,   -- esperado 14:00
    salida_tarde   TIME               DEFAULT NULL,   -- esperado 17:00
    -- Minutos de atraso calculados al registrar
    atraso_minutos INT       NOT NULL DEFAULT 0,
    -- Horas efectivas trabajadas (decimal)
    horas_trabajadas DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    observacion    VARCHAR(255)       DEFAULT NULL,
    PRIMARY KEY (id_asistencia),
    -- Sin duplicados por empleado-día
    UNIQUE KEY uk_asistencia_dia (id_empleado, fecha),
    CONSTRAINT fk_asist_emp FOREIGN KEY (id_empleado)
        REFERENCES empleados(id_empleado) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- ÍNDICES ADICIONALES
-- ============================================================
CREATE INDEX idx_asist_fecha      ON asistencias(fecha);
CREATE INDEX idx_asist_emp_fecha  ON asistencias(id_empleado, fecha);
CREATE INDEX idx_emp_cedula       ON empleados(cedula);
CREATE INDEX idx_emp_tipo         ON empleados(tipo_jornada);

-- ============================================================
-- DATOS INICIALES: usuario administrador
-- password: admin123  → SHA-256
-- ============================================================
INSERT INTO usuarios (username, password_hash, perfil, activo)
VALUES ('admin',
        '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
        'ADMIN', 1);

-- ============================================================
-- DATOS DE PRUEBA
-- ============================================================
INSERT INTO empleados (cedula, nombres, apellidos, correo, telefono,
                       cargo, tipo_jornada, fecha_ingreso, activo)
VALUES
('1804567890','Juan Carlos','Pérez López',   'jperez@uta.edu.ec', '0991234567','Docente',        'COMPLETO','2022-01-01',1),
('1802345678','María Elena', 'Salazar Torres','msalazar@uta.edu.ec','0987654321','Administrativo','COMPLETO','2021-06-15',1),
('1805678901','Pedro',       'Mora Vega',     'pmora@uta.edu.ec',  '0993456789','Auxiliar',       'PARCIAL', '2023-03-10',1);

-- usuario empleado de prueba (password: emp123)
INSERT INTO usuarios (username, password_hash, perfil, activo)
VALUES ('jperez',
        '6b86b273ff34fce19d6b804eff5a3f5747ada4eaa22f1d49c01e52ddb7875b4b',
        'EMPLEADO', 1);

UPDATE empleados SET id_usuario = 2 WHERE cedula = '1804567890';

-- ============================================================
-- VISTA: reporte mensual tiempo completo
-- ============================================================
CREATE OR REPLACE VIEW v_reporte_completo AS
SELECT
    e.cedula,
    CONCAT(e.nombres,' ',e.apellidos) AS nombre_completo,
    e.cargo,
    a.fecha,
    a.entrada_manana,
    a.salida_manana,
    a.entrada_tarde,
    a.salida_tarde,
    a.atraso_minutos,
    ROUND(a.atraso_minutos * 0.20, 2)   AS descuento_atraso,
    a.horas_trabajadas,
    1500.00                              AS sueldo_base,
    ROUND(1500.00 - (a.atraso_minutos * 0.20), 2) AS sueldo_neto
FROM empleados e
JOIN asistencias a ON e.id_empleado = a.id_empleado
WHERE e.tipo_jornada = 'COMPLETO';

-- ============================================================
-- VISTA: reporte mensual tiempo parcial
-- ============================================================
CREATE OR REPLACE VIEW v_reporte_parcial AS
SELECT
    e.cedula,
    CONCAT(e.nombres,' ',e.apellidos) AS nombre_completo,
    e.cargo,
    a.fecha,
    a.entrada_manana,
    a.salida_tarde,
    a.horas_trabajadas,
    ROUND(a.horas_trabajadas * 5.00, 2) AS pago_dia
FROM empleados e
JOIN asistencias a ON e.id_empleado = a.id_empleado
WHERE e.tipo_jornada = 'PARCIAL';
