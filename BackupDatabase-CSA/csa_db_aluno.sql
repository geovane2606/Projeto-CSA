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
-- Table structure for table `aluno`
--

DROP TABLE IF EXISTS `aluno`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `aluno` (
  `Id_aluno` int NOT NULL AUTO_INCREMENT,
  `nome` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `matricula` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `NivelCognitivo` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `idTurma` int NOT NULL,
  `email` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `senha` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT '1234',
  `status_acesso` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT 'Ativo',
  `prancha_ativa` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT 'Aula de Ciências — Animais',
  `tamanho_cartao` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'Médio',
  `modo_voz` tinyint(1) DEFAULT '1',
  `interacoes_hoje` int DEFAULT '0',
  `historico_recente` text COLLATE utf8mb4_unicode_ci,
  PRIMARY KEY (`Id_aluno`),
  UNIQUE KEY `matricula` (`matricula`),
  KEY `fk_aluno_turma` (`idTurma`),
  CONSTRAINT `fk_aluno_turma` FOREIGN KEY (`idTurma`) REFERENCES `turma` (`Id_turma`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `aluno`
--

LOCK TABLES `aluno` WRITE;
/*!40000 ALTER TABLE `aluno` DISABLE KEYS */;
INSERT INTO `aluno` VALUES (7,'Sayan','ALU-2026-0111','TEA',6,'sayan@uern.com','555','Ativo','Vogais','Médio',1,19,'16:16|Letra U, Letra E|Comunicação|Vogais;16:16|Letra U, Letra E|Comunicação|Vogais;16:16|Letra U, Letra E|Comunicação|Vogais;16:16|Letra U, Letra E|Comunicação|Vogais;16:16|Letra U, Letra E|Comunicação|Vogais;16:16|Letra U, Letra E|Comunicação|Vogais;16:16|Letra U, Letra E|Comunicação|Vogais;16:16|Letra U, Letra E|Comunicação|Vogais;16:16|Letra U, Letra E|Comunicação|Vogais;16:16|Letra U, Letra E|Comunicação|Vogais;16:16|Letra U, Letra E|Comunicação|Vogais;16:16|Letra U, Letra E|Comunicação|Vogais;16:16|Letra U, Letra E|Comunicação|Vogais;16:16|Letra U, Letra E|Comunicação|Vogais;16:16|Letra U, Letra E|Comunicação|Vogais;16:16|Letra U, Letra E|Comunicação|Vogais;16:16|Letra U|Comunicação|Vogais;16:16|Vogais (A, E, I, O, U)|Comunicação|Vogais;16:16|Vogais (A, E, I, O, U)|Comunicação|Vogais'),(8,'Lucas','ALU-2026-0112','TEA',6,'lucas@uern.com','lucas','Ativo','Nenhuma','Médio',1,0,''),(9,'Antoniel','ALU-2026-020','TEA Nível 1',5,'lucas.mendes@aluno.csa.br','1234','Ativo','Aula de Ciências — Animais','Médio',1,0,NULL);
/*!40000 ALTER TABLE `aluno` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-16 22:12:11
