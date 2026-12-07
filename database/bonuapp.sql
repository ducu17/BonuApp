CREATE DATABASE IF NOT EXISTS bonuapp;
USE bonuapp;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS bonos;
DROP TABLE IF EXISTS bono;
DROP TABLE IF EXISTS premios;
DROP TABLE IF EXISTS libreta;
DROP TABLE IF EXISTS usuarios;
DROP TABLE IF EXISTS usuario;
SET FOREIGN_KEY_CHECKS = 1;

-- --------------------------------------------------------
-- Tabla: usuarios (Unificada con UsuarioDAO: id, nombre, email, usuario, password)
-- --------------------------------------------------------
CREATE TABLE usuarios (
                          id INT AUTO_INCREMENT PRIMARY KEY,
                          nombre VARCHAR(100) NOT NULL,
                          email VARCHAR(100) NOT NULL UNIQUE,
                          usuario VARCHAR(50) NOT NULL UNIQUE,
                          password VARCHAR(255) NOT NULL,
                          puntos INT DEFAULT 0,
                          fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------
-- Tabla: premios (Entidad correspondiente a Premio.java y PremioDAO)
-- --------------------------------------------------------
CREATE TABLE premios (
                         id INT AUTO_INCREMENT PRIMARY KEY,
                         nombre VARCHAR(100) NOT NULL,
                         descripcion TEXT,
                         puntos_requeridos INT NOT NULL,
                         stock INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------
-- Tabla: bonos (Entidad relacional entre usuarios y premios)
-- --------------------------------------------------------
CREATE TABLE bonos (
                       id INT AUTO_INCREMENT PRIMARY KEY,
                       codigo VARCHAR(50) NOT NULL UNIQUE,
                       descripcion TEXT NOT NULL,
                       valor_puntos INT NOT NULL,
                       estado VARCHAR(20) DEFAULT 'ACTIVO',
                       usuario_id INT NOT NULL,
                       premio_id INT DEFAULT NULL,
                       fecha_asignacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       CONSTRAINT fk_bonos_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE ON UPDATE CASCADE,
                       CONSTRAINT fk_bonos_premio FOREIGN KEY (premio_id) REFERENCES premios(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------
-- Datos iniciales de prueba para validación
-- --------------------------------------------------------
INSERT INTO usuarios (nombre, email, usuario, password, puntos) VALUES
    ('Usuario Prueba', 'tortoladummy@gmail.com', 'tortoladummy', 'Brayan1709', 150);

INSERT INTO premios (nombre, descripcion, puntos_requeridos, stock) VALUES
                                                                        ('Bono Descuento 10%', 'Descuento aplicable en tiendas aliadas BonuApp', 100, 50),
                                                                        ('Bono Compra $20.000', 'Bono redimible por compras en comercios asociados', 200, 30);

-- Tabla de búsquedas realizadas por los usuarios
CREATE TABLE IF NOT EXISTS busquedas (
                                         id INT AUTO_INCREMENT PRIMARY KEY,
                                         usuario_id INT NOT NULL,
                                         termino_busqueda VARCHAR(150) NOT NULL,
                                         puntos_generados INT NOT NULL DEFAULT 0,
                                         fecha_busqueda TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                         CONSTRAINT fk_busquedas_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla de historial de movimientos de puntos (búsquedas, compras, canjes)
CREATE TABLE IF NOT EXISTS historial_puntos (
                                                id INT AUTO_INCREMENT PRIMARY KEY,
                                                usuario_id INT NOT NULL,
                                                puntos INT NOT NULL,
                                                tipo_operacion VARCHAR(50) NOT NULL,
                                                fecha_operacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                                CONSTRAINT fk_historial_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;