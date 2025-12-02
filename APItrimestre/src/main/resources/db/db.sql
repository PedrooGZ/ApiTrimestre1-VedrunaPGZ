-- -----------------------------------------------------
-- MySQL Workbench Forward Engineering
-- -----------------------------------------------------

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema ProjectsDB
-- -----------------------------------------------------
DROP SCHEMA IF EXISTS `ProjectsDB`;

CREATE SCHEMA IF NOT EXISTS `ProjectsDB` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `ProjectsDB`;

-- -----------------------------------------------------
-- Table `status`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `status`;

CREATE TABLE IF NOT EXISTS `status` (
  `status_id` INT NOT NULL AUTO_INCREMENT,
  `status_name` VARCHAR(50) NOT NULL UNIQUE,
  PRIMARY KEY (`status_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- -----------------------------------------------------
-- Table `projects`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `projects`;

CREATE TABLE IF NOT EXISTS `projects` (
  `project_id` INT NOT NULL AUTO_INCREMENT,
  `project_name` VARCHAR(100) NOT NULL,
  `description` TEXT,
  `start_date` DATE,
  `end_date` DATE,
  `repository_url` VARCHAR(255),
  `demo_url` VARCHAR(255),
  `picture` VARCHAR(255),
  `status_status_id` INT,
  PRIMARY KEY (`project_id`),
  CONSTRAINT `fk_projects_status`
    FOREIGN KEY (`status_status_id`)
    REFERENCES `status` (`status_id`)
    ON DELETE SET NULL
    ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- -----------------------------------------------------
-- Table `developers`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `developers`;

CREATE TABLE IF NOT EXISTS `developers` (
  `dev_id` INT NOT NULL AUTO_INCREMENT,
  `dev_name` VARCHAR(50) NOT NULL,
  `dev_surname` VARCHAR(50),
  `email` VARCHAR(100) UNIQUE,
  `linkedin_url` VARCHAR(255),
  `github_url` VARCHAR(255),
  `demo_url` VARCHAR(255),
  PRIMARY KEY (`dev_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- -----------------------------------------------------
-- Table `technologies`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `technologies`;

CREATE TABLE IF NOT EXISTS `technologies` (
  `tech_id` INT NOT NULL AUTO_INCREMENT,
  `tech_name` VARCHAR(100) NOT NULL UNIQUE,
  PRIMARY KEY (`tech_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- -----------------------------------------------------
-- Table `developers_worked_on_projects` (N:M)
-- -----------------------------------------------------
DROP TABLE IF EXISTS `developers_worked_on_projects`;

CREATE TABLE IF NOT EXISTS `developers_worked_on_projects` (
  `developers_dev_id` INT NOT NULL,
  `projects_project_id` INT NOT NULL,
  PRIMARY KEY (`developers_dev_id`, `projects_project_id`),
  CONSTRAINT `fk_dwp_developer`
    FOREIGN KEY (`developers_dev_id`)
    REFERENCES `developers` (`dev_id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE,
  CONSTRAINT `fk_dwp_project`
    FOREIGN KEY (`projects_project_id`)
    REFERENCES `projects` (`project_id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- -----------------------------------------------------
-- Table `technologies_used_in_projects` (N:M)
-- -----------------------------------------------------
DROP TABLE IF EXISTS `technologies_used_in_projects`;

CREATE TABLE IF NOT EXISTS `technologies_used_in_projects` (
  `technologies_tech_id` INT NOT NULL,
  `projects_project_id` INT NOT NULL,
  PRIMARY KEY (`technologies_tech_id`, `projects_project_id`),
  CONSTRAINT `fk_tup_technology`
    FOREIGN KEY (`technologies_tech_id`)
    REFERENCES `technologies` (`tech_id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE,
  CONSTRAINT `fk_tup_project`
    FOREIGN KEY (`projects_project_id`)
    REFERENCES `projects` (`project_id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
