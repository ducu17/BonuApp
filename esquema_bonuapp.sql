CREATE DATABASE IF NOT EXISTS bonuapp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bonuapp;

CREATE TABLE usuarios (
                          id INT AUTO_INCREMENT PRIMARY KEY,
                          nombre VARCHAR(100) NOT NULL,
                          email VARCHAR(120) NOT NULL UNIQUE,
                          usuario VARCHAR(60) NOT NULL UNIQUE,
                          password VARCHAR(255) NOT NULL,
                          puntos INT DEFAULT 0,
                          fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE premios (
                         id INT AUTO_INCREMENT PRIMARY KEY,
                         nombre VARCHAR(120) NOT NULL,
                         descripcion VARCHAR(255),
                         comercio VARCHAR(100) NOT NULL,
                         puntos_requeridos INT NOT NULL,
                         valor_bono DECIMAL(10,2) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE busquedas (
                           id INT AUTO_INCREMENT PRIMARY KEY,
                           usuario_id INT NOT NULL,
                           termino_busqueda VARCHAR(150) NOT NULL,
                           comercio VARCHAR(100) NOT NULL,
                           fecha_busqueda TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                           CONSTRAINT fk_busquedas_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE historial_bonos (
                                 id INT AUTO_INCREMENT PRIMARY KEY,
                                 usuario_id INT NOT NULL,
                                 premio_id INT NULL,
                                 codigo_bono VARCHAR(30) NOT NULL UNIQUE,
                                 comercio VARCHAR(100) NOT NULL,
                                 monto DECIMAL(10,2) NOT NULL,
                                 estado VARCHAR(50) DEFAULT 'Disponible para canje',
                                 fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                 CONSTRAINT fk_bonos_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
                                 CONSTRAINT fk_bonos_premio FOREIGN KEY (premio_id) REFERENCES premios(id) ON DELETE SET NULL
) ENGINE=InnoDB;