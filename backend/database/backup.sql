-- MySQL Workbench Forward Engineering

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema minesweeper
-- -----------------------------------------------------
DROP SCHEMA IF EXISTS `minesweeper` ;

-- -----------------------------------------------------
-- Schema minesweeper
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `minesweeper` DEFAULT CHARACTER SET utf8mb3 ;
USE `minesweeper` ;

-- -----------------------------------------------------
-- Table `gamemode`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `gamemode` ;

CREATE TABLE IF NOT EXISTS `gamemode` (
  `idModo` INT NOT NULL,
  `nombre` VARCHAR(45) NULL DEFAULT NULL,
  `descripcion` TEXT NULL DEFAULT NULL,
  PRIMARY KEY (`idModo`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `usuarios`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `usuarios` ;

CREATE TABLE IF NOT EXISTS `usuarios` (
  `idUsuarios` INT NOT NULL AUTO_INCREMENT,
  `nombreUsuarios` VARCHAR(45) NULL DEFAULT NULL,
  `correo` VARCHAR(45) NULL DEFAULT NULL,
  `password` VARCHAR(75) NULL DEFAULT NULL,
  `foto` VARCHAR(255) NULL DEFAULT NULL,
  `fechaInicio` DATE NULL DEFAULT NULL,
  `experiencia` INT NULL DEFAULT NULL,
  `pais` CHAR(2) NULL DEFAULT NULL,
  `activo` TINYINT(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`idUsuarios`))
ENGINE = InnoDB
AUTO_INCREMENT = 4
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `clasificacion`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `clasificacion` ;

CREATE TABLE IF NOT EXISTS `clasificacion` (
  `mejor_tiempo` DECIMAL(10,3) NULL DEFAULT NULL,
  `fecha_record` DATETIME NULL DEFAULT NULL,
  `Usuarios_idUsuarios` INT NOT NULL,
  `Gamemode_idModo` INT NOT NULL,
  PRIMARY KEY (`Usuarios_idUsuarios`, `Gamemode_idModo`),
  CONSTRAINT `fk_Clasificacion_Gamemode1`
    FOREIGN KEY (`Gamemode_idModo`)
    REFERENCES `gamemode` (`idModo`),
  CONSTRAINT `fk_Clasificacion_Usuarios1`
    FOREIGN KEY (`Usuarios_idUsuarios`)
    REFERENCES `usuarios` (`idUsuarios`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;

CREATE INDEX `fk_Clasificacion_Usuarios1_idx` ON `clasificacion` (`Usuarios_idUsuarios` ASC) VISIBLE;

CREATE INDEX `fk_Clasificacion_Gamemode1_idx` ON `clasificacion` (`Gamemode_idModo` ASC) VISIBLE;


-- -----------------------------------------------------
-- Table `partidas`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `partidas` ;

CREATE TABLE IF NOT EXISTS `partidas` (
  `idPartida` INT NOT NULL AUTO_INCREMENT,
  `Usuarios_idUsuarios` INT NOT NULL,
  `semilla` TEXT NOT NULL,
  `fecha_partida` TIMESTAMP NOT NULL,
  `tiempo` DECIMAL(10,3) UNSIGNED NOT NULL,
  `estado` ENUM('EN_CURSO', 'GANADA', 'PERDIDA') NOT NULL DEFAULT 'EN_CURSO',
  `click_izq` INT NULL DEFAULT NULL,
  `click_der` INT NULL DEFAULT NULL,
  `Gamemode_idModo` INT NOT NULL,
  PRIMARY KEY (`idPartida`, `Usuarios_idUsuarios`),
  CONSTRAINT `fk_Partidas_Gamemode1`
    FOREIGN KEY (`Gamemode_idModo`)
    REFERENCES `gamemode` (`idModo`),
  CONSTRAINT `fk_Partidas_Usuarios`
    FOREIGN KEY (`Usuarios_idUsuarios`)
    REFERENCES `usuarios` (`idUsuarios`))
ENGINE = InnoDB
AUTO_INCREMENT = 306
DEFAULT CHARACTER SET = utf8mb3;

CREATE INDEX `fk_Partidas_Usuarios_idx` ON `partidas` (`Usuarios_idUsuarios` ASC) VISIBLE;

CREATE INDEX `fk_Partidas_Gamemode1_idx` ON `partidas` (`Gamemode_idModo` ASC) VISIBLE;

USE `minesweeper` ;

-- -----------------------------------------------------
-- procedure sp_acumular_experiencia
-- -----------------------------------------------------

USE `minesweeper`;
DROP procedure IF EXISTS `sp_acumular_experiencia`;

DELIMITER $$
USE `minesweeper`$$
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_acumular_experiencia`(
	IN p_idUsuario INT,
    IN p_xp INT 
)
BEGIN
UPDATE  Usuarios  SET experiencia = COALESCE(experiencia, 0) + p_xp WHERE idUsuarios = p_idUsuario;
END$$

DELIMITER ;

SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;



##Ahora hay que agregar un atributo adicional para verificar el correo:
ALTER TABLE usuarios 
ADD COLUMN correo_verificado BOOLEAN NOT NULL DEFAULT FALSE;

DESCRIBE usuarios;


#Ahora crear la base de datos para el código de verificación.
CREATE TABLE Verificacion (
	id INT AUTO_INCREMENT PRIMARY KEY,
    Usuarios_idUsuarios INT NOT NULL,
    code_hash VARCHAR(255) NOT NULL,
    fecha_expiracion DATETIME NOT NULL,
    intentos INT NOT NULL DEFAULT 0,
    usado BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_creacion DATETIME NOT NULL,
    
    #Regla: No puede existir una fila de email sin existir un usuario previamente., relación mandatoria.
    CONSTRAINT fk_verificacion_usuario
		FOREIGN KEY (Usuarios_idUsuarios)
        REFERENCES usuarios(idUsuarios)
);

CREATE INDEX verificacion_usuario ON Verificacion(Usuarios_idUsuarios);



