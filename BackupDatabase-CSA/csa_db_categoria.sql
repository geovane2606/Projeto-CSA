CREATE DATABASE  IF NOT EXISTS `csa_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `csa_db`;
-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: csa_db
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `categoria`
--

DROP TABLE IF EXISTS `categoria`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categoria` (
  `Id_categoria` int NOT NULL AUTO_INCREMENT,
  `nome_categoria` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `URL_icone` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `idPranchas` int DEFAULT NULL,
  PRIMARY KEY (`Id_categoria`),
  KEY `fk_categoria_prancha` (`idPranchas`),
  CONSTRAINT `fk_categoria_prancha` FOREIGN KEY (`idPranchas`) REFERENCES `pranchas` (`Id_prancha`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categoria`
--

LOCK TABLES `categoria` WRITE;
/*!40000 ALTER TABLE `categoria` DISABLE KEYS */;
INSERT INTO `categoria` VALUES (1,'Conjunto de Letras','https://static.arasaac.org/pictograms/3050/3050_500.png',1),(2,'Vogais','https://static.arasaac.org/pictograms/39533/39533_500.png',1),(3,'Consoantes','https://static.arasaac.org/pictograms/39535/39535_500.png',2),(4,'Vogais Acentuadas','https://static.arasaac.org/pictograms/36740/36740_500.png',2),(5,'Sinais de Pontuação','https://static.arasaac.org/pictograms/34629/34629_500.png',3),(6,'Caracteres Especiais','https://static.arasaac.org/pictograms/34769/34769_500.png',4),(7,'Números','https://static.arasaac.org/pictograms/2879/2879_500.png',1),(8,'Cores','https://static.arasaac.org/pictograms/7075/7075_500.png',2),(9,'Frutas','https://static.arasaac.org/pictograms/28339/28339_500.png',2),(10,'Legumes','https://static.arasaac.org/pictograms/29131/29131_500.png',2),(11,'Animais','https://static.arasaac.org/pictograms/8025/8025_500.png',1);
/*!40000 ALTER TABLE `categoria` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-16 22:12:09
