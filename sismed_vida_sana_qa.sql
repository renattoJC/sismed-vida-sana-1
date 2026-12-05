-- Esquema vacio para QA. Solo crea la base QA y sus tablas; no elimina ni carga datos.
CREATE DATABASE IF NOT EXISTS `sismed_vida_sana_qa`
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE `sismed_vida_sana_qa`;

CREATE TABLE IF NOT EXISTS `medicos` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT,
    `activo` bit(1) NOT NULL,
    `apellidos` varchar(100) NOT NULL,
    `cmp` varchar(30) DEFAULT NULL,
    `correo` varchar(120) DEFAULT NULL,
    `dni` varchar(8) NOT NULL,
    `especialidad` varchar(100) NOT NULL,
    `fecha_registro` datetime(6) NOT NULL,
    `nombres` varchar(100) NOT NULL,
    `telefono` varchar(9) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UKs6hkfx3ekk3ydeddlrtliim3` (`dni`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `pacientes` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT,
    `activo` bit(1) NOT NULL,
    `apellidos` varchar(100) NOT NULL,
    `correo` varchar(120) DEFAULT NULL,
    `direccion` varchar(200) DEFAULT NULL,
    `dni` varchar(8) NOT NULL,
    `fecha_nacimiento` date DEFAULT NULL,
    `fecha_registro` datetime(6) NOT NULL,
    `nombres` varchar(100) NOT NULL,
    `sexo` varchar(20) DEFAULT NULL,
    `telefono` varchar(9) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UKhol387x0ourgruynyqewdhv37` (`dni`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `usuarios` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT,
    `activo` bit(1) NOT NULL,
    `fecha_registro` datetime(6) NOT NULL,
    `nombre_completo` varchar(100) NOT NULL,
    `nombre_usuario` varchar(50) NOT NULL,
    `password` varchar(255) NOT NULL,
    `rol` varchar(30) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UKof5vabgukahdwmgxk4kjrbu98` (`nombre_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `citas` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT,
    `estado` varchar(30) NOT NULL,
    `fecha_hora` datetime(6) NOT NULL,
    `fecha_registro` datetime(6) NOT NULL,
    `motivo` varchar(250) DEFAULT NULL,
    `medico_id` bigint(20) NOT NULL,
    `paciente_id` bigint(20) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKbfl57ey8hx1a3ubtrpy8x9ll` (`medico_id`),
    KEY `FKnqrsxxcuysfcxiekvixm7h8r1` (`paciente_id`),
    CONSTRAINT `FKbfl57ey8hx1a3ubtrpy8x9ll`
        FOREIGN KEY (`medico_id`) REFERENCES `medicos` (`id`),
    CONSTRAINT `FKnqrsxxcuysfcxiekvixm7h8r1`
        FOREIGN KEY (`paciente_id`) REFERENCES `pacientes` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `atenciones` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT,
    `estado` varchar(30) NOT NULL,
    `fecha_atencion` datetime(6) NOT NULL,
    `observaciones` varchar(1000) DEFAULT NULL,
    `sintomas` varchar(500) NOT NULL,
    `cita_id` bigint(20) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UKla54nggjma4yqh8e6wig49h56` (`cita_id`),
    CONSTRAINT `FKjbyr5v2p28qftsx56gwdismh1`
        FOREIGN KEY (`cita_id`) REFERENCES `citas` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `diagnosticos` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT,
    `descripcion` varchar(500) NOT NULL,
    `fecha_registro` datetime(6) NOT NULL,
    `tratamiento` varchar(500) DEFAULT NULL,
    `atencion_id` bigint(20) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKrq1wgammh1nh5l5kv38hgjttn` (`atencion_id`),
    CONSTRAINT `FKrq1wgammh1nh5l5kv38hgjttn`
        FOREIGN KEY (`atencion_id`) REFERENCES `atenciones` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `pagos` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT,
    `concepto` varchar(200) DEFAULT NULL,
    `estado` varchar(30) NOT NULL,
    `fecha_pago` datetime(6) NOT NULL,
    `metodo_pago` varchar(30) NOT NULL,
    `monto` decimal(10,2) NOT NULL,
    `cita_id` bigint(20) DEFAULT NULL,
    `paciente_id` bigint(20) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKdyyqrbd5gg0lhhcijte5qkt88` (`cita_id`),
    KEY `FKtrjk63m5s2jlwfdvx16p8ehbi` (`paciente_id`),
    CONSTRAINT `FKdyyqrbd5gg0lhhcijte5qkt88`
        FOREIGN KEY (`cita_id`) REFERENCES `citas` (`id`),
    CONSTRAINT `FKtrjk63m5s2jlwfdvx16p8ehbi`
        FOREIGN KEY (`paciente_id`) REFERENCES `pacientes` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
