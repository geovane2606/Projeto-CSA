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
-- Table structure for table `historico_interacao_cartao`
--

DROP TABLE IF EXISTS `historico_interacao_cartao`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `historico_interacao_cartao` (
  `id_interacao_aluno` int NOT NULL AUTO_INCREMENT,
  `idSessao_Uso_Prancha` int NOT NULL,
  `idPictograma` int NOT NULL,
  `tipo_toque` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `toque_com_audio` tinyint(1) DEFAULT '1',
  `times_toque` datetime NOT NULL,
  `tempo_resposta` datetime NOT NULL,
  PRIMARY KEY (`id_interacao_aluno`),
  KEY `fk_hist_sessao` (`idSessao_Uso_Prancha`),
  KEY `fk_hist_pictograma` (`idPictograma`),
  CONSTRAINT `fk_hist_pictograma` FOREIGN KEY (`idPictograma`) REFERENCES `pictograma` (`Id_pictograma`) ON DELETE CASCADE,
  CONSTRAINT `fk_hist_sessao` FOREIGN KEY (`idSessao_Uso_Prancha`) REFERENCES `sessao_uso_prancha` (`Id_sessao`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=54 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `historico_interacao_cartao`
--

LOCK TABLES `historico_interacao_cartao` WRITE;
/*!40000 ALTER TABLE `historico_interacao_cartao` DISABLE KEYS */;
INSERT INTO `historico_interacao_cartao` VALUES (19,12,2,'Toque Único',1,'2026-11-14 16:16:29','2026-11-14 16:16:31'),(20,13,2,'Toque Único',1,'2026-11-14 16:16:33','2026-11-14 16:16:35'),(21,14,29,'Toque Único',1,'2026-11-14 16:16:40','2026-11-14 16:16:42'),(22,15,29,'Toque Único',1,'2026-11-14 16:16:46','2026-11-14 16:16:48'),(23,15,13,'Toque Único',1,'2026-11-14 16:16:46','2026-11-14 16:16:48'),(24,16,29,'Toque Único',1,'2026-11-14 16:16:47','2026-11-14 16:16:49'),(25,16,13,'Toque Único',1,'2026-11-14 16:16:47','2026-11-14 16:16:49'),(26,17,29,'Toque Único',1,'2026-11-14 16:16:48','2026-11-14 16:16:50'),(27,17,13,'Toque Único',1,'2026-11-14 16:16:48','2026-11-14 16:16:50'),(28,18,29,'Toque Único',1,'2026-11-14 16:16:48','2026-11-14 16:16:50'),(29,19,29,'Toque Único',1,'2026-11-14 16:16:48','2026-11-14 16:16:50'),(30,18,13,'Toque Único',1,'2026-11-14 16:16:48','2026-11-14 16:16:50'),(31,21,29,'Toque Único',1,'2026-11-14 16:16:48','2026-11-14 16:16:50'),(32,20,29,'Toque Único',1,'2026-11-14 16:16:48','2026-11-14 16:16:50'),(33,22,29,'Toque Único',1,'2026-11-14 16:16:48','2026-11-14 16:16:50'),(34,19,13,'Toque Único',1,'2026-11-14 16:16:49','2026-11-14 16:16:51'),(35,23,29,'Toque Único',1,'2026-11-14 16:16:49','2026-11-14 16:16:51'),(36,22,13,'Toque Único',1,'2026-11-14 16:16:49','2026-11-14 16:16:51'),(37,20,13,'Toque Único',1,'2026-11-14 16:16:49','2026-11-14 16:16:51'),(38,24,29,'Toque Único',1,'2026-11-14 16:16:49','2026-11-14 16:16:51'),(39,21,13,'Toque Único',1,'2026-11-14 16:16:49','2026-11-14 16:16:51'),(40,25,29,'Toque Único',1,'2026-11-14 16:16:49','2026-11-14 16:16:51'),(41,24,13,'Toque Único',1,'2026-11-14 16:16:49','2026-11-14 16:16:51'),(42,23,13,'Toque Único',1,'2026-11-14 16:16:50','2026-11-14 16:16:52'),(43,26,29,'Toque Único',1,'2026-11-14 16:16:50','2026-11-14 16:16:52'),(44,27,29,'Toque Único',1,'2026-11-14 16:16:50','2026-11-14 16:16:52'),(45,25,13,'Toque Único',1,'2026-11-14 16:16:50','2026-11-14 16:16:52'),(46,26,13,'Toque Único',1,'2026-11-14 16:16:50','2026-11-14 16:16:52'),(47,28,29,'Toque Único',1,'2026-11-14 16:16:50','2026-11-14 16:16:52'),(48,27,13,'Toque Único',1,'2026-11-14 16:16:51','2026-11-14 16:16:53'),(49,30,29,'Toque Único',1,'2026-11-14 16:16:51','2026-11-14 16:16:53'),(50,29,29,'Toque Único',1,'2026-11-14 16:16:51','2026-11-14 16:16:53'),(51,28,13,'Toque Único',1,'2026-11-14 16:16:51','2026-11-14 16:16:53'),(52,29,13,'Toque Único',1,'2026-11-14 16:16:51','2026-11-14 16:16:53'),(53,30,13,'Toque Único',1,'2026-11-14 16:16:51','2026-11-14 16:16:53');
/*!40000 ALTER TABLE `historico_interacao_cartao` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-16 22:12:10
