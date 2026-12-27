-- ====================================================================================
-- Schéma Relationnel MySQL 8.0 / 5.7 Unifié — « Metarab × FiboTri-Tachkil Hybrid »
-- ====================================================================================
-- Base de données hybride unifiant :
--   1. Le référentiel prosodique et métrique d'Al-Khalil de l'application METARAB :
--      (`ref_bahr`, `ref_rhythm`, `type_tb`, `ref_alphabet`, `bahr_combine`, `bahr_combine_bis`)
--   2. L'architecture Neuro-Symbolique FIBOTRI-TACHKIL (bornée à N_max = 200 lettres) :
--      (`datasets`, `training_samples`, `training_runs`, `epoch_metrics`, `bayt_scansion_logs`)
--
-- References:
--   • Rhythms of Arabic words and Fibonacci words (Benkoudad, Azizi & El Amrani, 2021)
--   • From the Fibonacci Sequence to Tripolar Modal Logic (Kharbach, Benkoudad & Kaddari, 2026)
-- ====================================================================================

CREATE DATABASE IF NOT EXISTS `metarab`
  /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_bin */;
USE `metarab`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ====================================================================================
-- PARTIE I : TABLES PROSODIQUES & MÉTRIQUES DE L'APPLICATION « METARAB » (MySQL InnoDB)
-- ====================================================================================

-- 1. Table des 16 Mers Poétiques (Buḥūr) et leurs 93 déclinaisons (TAME, WAFI, MAJZOE, MACHTOR, MANHOK)
CREATE TABLE IF NOT EXISTS `ref_bahr` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `code` VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
  `name` VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
  `signature` VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
  `style` VARCHAR(32) COLLATE utf8mb4_bin NOT NULL COMMENT 'TAME, WAFI, MAJZOE, MACHTOR, MANHOK',
  `parent_id` BIGINT(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_ref_bahr_code` (`code`),
  KEY `fk_ref_bahr_parent_id` (`parent_id`),
  CONSTRAINT `fk_ref_bahr_parent_id` FOREIGN KEY (`parent_id`) REFERENCES `ref_bahr` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

-- 2. Table des 47 Pieds Métriques (Tafā'īl : T1..T8) et leurs 28 Transformations (Ziḥāfāt & 'Ilal)
CREATE TABLE IF NOT EXISTS `ref_rhythm` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `code` VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
  `name` VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
  `transform` VARCHAR(64) COLLATE utf8mb4_bin NOT NULL COMMENT 'IDENTITE, KABD, KHABN, TAY, HATHF, KATAE, etc.',
  `valeur` VARCHAR(100) COLLATE utf8mb4_bin NOT NULL COMMENT 'Signature binaire RTL de Fibonacci (0=sākin, 1=mutaḥarrik)',
  `parent_id` BIGINT(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_ref_rhythm_code` (`code`),
  KEY `idx_ref_rhythm_valeur` (`valeur`),
  KEY `fk_ref_rhythm_parent_id` (`parent_id`),
  CONSTRAINT `fk_ref_rhythm_parent_id` FOREIGN KEY (`parent_id`) REFERENCES `ref_rhythm` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

-- 3. Table d'Association Positionnelle Bahr <-> Taf'īla (HACHW, AROUD, DARB, RYTHME, MESURE)
CREATE TABLE IF NOT EXISTS `type_tb` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `code` VARCHAR(32) COLLATE utf8mb4_bin NOT NULL,
  `ordre` VARCHAR(2) COLLATE utf8mb4_bin NOT NULL,
  `type` VARCHAR(32) COLLATE utf8mb4_bin DEFAULT NULL COMMENT 'HACHW, AROUD, DARB, RYTHME, MESURE',
  `ref_bahr_id` BIGINT(20) DEFAULT NULL,
  `ref_rhythm_id` BIGINT(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_type_tb_bahr` (`ref_bahr_id`),
  KEY `idx_type_tb_rhythm` (`ref_rhythm_id`),
  CONSTRAINT `fk_type_tb_bahr` FOREIGN KEY (`ref_bahr_id`) REFERENCES `ref_bahr` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_type_tb_rhythm` FOREIGN KEY (`ref_rhythm_id`) REFERENCES `ref_rhythm` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

-- 4. Table de l'Alphabet Arabe enrichie par la classification Solaire/Lunaire & Tripolaire
CREATE TABLE IF NOT EXISTS `ref_alphabet` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `code` VARCHAR(32) COLLATE utf8mb4_bin NOT NULL,
  `name` VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
  `rhythm` VARCHAR(16) COLLATE utf8mb4_bin NOT NULL COMMENT 'SOLAIRE, LUNAIRE, MADD, HAMZA',
  `language` VARCHAR(32) COLLATE utf8mb4_bin DEFAULT 'ARABIC',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

-- 5. Table des Combinaisons Binaires d'Hémistiches (7 521 signatures pour B1..B16)
CREATE TABLE IF NOT EXISTS `bahr_combine_bis` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `code_bahr` VARCHAR(16) COLLATE utf8mb4_bin NOT NULL,
  `taille` INT(11) NOT NULL,
  `valeur_rhythm` VARCHAR(100) COLLATE utf8mb4_bin NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bahr_combine_bis_vr` (`valeur_rhythm`),
  KEY `idx_bahr_combine_bis_code` (`code_bahr`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

-- 6. Table des Combinaisons Binaires de Vers Complets (Bayt = Ṣadr + 'Ajuz)
CREATE TABLE IF NOT EXISTS `bahr_combine` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `code_bahr` VARCHAR(16) COLLATE utf8mb4_bin NOT NULL,
  `taille` INT(11) NOT NULL,
  `valeur_rhythm` VARCHAR(120) COLLATE utf8mb4_bin NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bahr_combine_vr` (`valeur_rhythm`),
  KEY `idx_bahr_combine_code` (`code_bahr`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;


-- ====================================================================================
-- PARTIE II : TABLES NEURO-SYMBOLIQUES « FIBOTRI-TACHKIL » (MySQL InnoDB, N_max = 200)
-- ====================================================================================

-- 7. Table des Corpus d'Entraînement (MSA, Classique, Poésie d'Al-Khalil / Metarab)
CREATE TABLE IF NOT EXISTS `datasets` (
  `dataset_id` INT(11) NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(160) COLLATE utf8mb4_bin NOT NULL,
  `source_type` VARCHAR(50) COLLATE utf8mb4_bin NOT NULL DEFAULT 'Poetry_Aroud',
  `total_samples` INT(11) NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`dataset_id`),
  UNIQUE KEY `uk_datasets_name` (`name`),
  CONSTRAINT `chk_datasets_source_type` CHECK (`source_type` IN ('MSA', 'Classical', 'Poetry_Aroud', 'Metarab_Bahr', 'Custom'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

-- 8. Table des Échantillons Vectorisés Bornés à N_max = 200 Lettres Arabes
CREATE TABLE IF NOT EXISTS `training_samples` (
  `sample_id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `dataset_id` INT(11) NOT NULL,
  `raw_unvocalized_text` VARCHAR(200) COLLATE utf8mb4_bin NOT NULL,
  `vocalized_reference_text` VARCHAR(600) COLLATE utf8mb4_bin NOT NULL,
  `letter_count` SMALLINT(6) NOT NULL,
  `binary_length_l` SMALLINT(6) NOT NULL,
  `char_ids_json` JSON NOT NULL COMMENT 'Vecteur char_ids borné à N_max = 200',
  `binary_rhythm_codes_json` JSON NOT NULL COMMENT 'Vecteur Y_bin in {0..6}^200 (Article 1)',
  `tripolar_modal_codes_json` JSON NOT NULL COMMENT 'Vecteur Y_tri in {0..14}^200 sur V={0,1,2,3} (Article 2)',
  `bit_sequence_r_n` VARCHAR(400) COLLATE utf8mb4_bin NOT NULL COMMENT 'Signature binaire RTL r(n) compatible Metarab',
  `hamming_weight` SMALLINT(6) NOT NULL COMMENT 'Poids de Hamming B_(l)(1) in [ceil(n/2), n]',
  `is_fibonacci_valid` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '1 = Aucun motif interdit 00 (Automate Figure 3)',
  `sandhi_rules_json` JSON DEFAULT NULL COMMENT 'Règles de Sandhi (Table 12 & Éq. 20) appliquées',
  `bahr_code` VARCHAR(32) COLLATE utf8mb4_bin DEFAULT NULL COMMENT 'Lien optionnel vers ref_bahr (B1..B16)',
  `split_type` VARCHAR(10) COLLATE utf8mb4_bin NOT NULL DEFAULT 'train',
  PRIMARY KEY (`sample_id`),
  KEY `idx_samples_dataset_split` (`dataset_id`, `split_type`),
  KEY `idx_samples_fibo_valid` (`is_fibonacci_valid`),
  KEY `idx_samples_bit_seq` (`bit_sequence_r_n`(100)),
  CONSTRAINT `fk_samples_dataset` FOREIGN KEY (`dataset_id`) REFERENCES `datasets` (`dataset_id`) ON DELETE CASCADE,
  CONSTRAINT `chk_samples_letter_count` CHECK (`letter_count` BETWEEN 1 AND 200)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

-- 9. Table des Sessions d'Entraînement Neuro-Symboliques (FiboTri-Net-200 & Metarab-BiLSTM)
CREATE TABLE IF NOT EXISTS `training_runs` (
  `run_id` VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
  `model_name` VARCHAR(120) COLLATE utf8mb4_bin NOT NULL,
  `dataset_id` INT(11) DEFAULT NULL,
  `batch_size` SMALLINT(6) NOT NULL DEFAULT 128,
  `learning_rate` DECIMAL(6,5) NOT NULL DEFAULT 0.00100,
  `loss_alpha_tripolar` DECIMAL(4,2) NOT NULL DEFAULT 1.00,
  `loss_beta_binary` DECIMAL(4,2) NOT NULL DEFAULT 0.40,
  `loss_gamma_pi_consistency` DECIMAL(4,2) NOT NULL DEFAULT 0.30,
  `loss_delta_fibo_automaton` DECIMAL(4,2) NOT NULL DEFAULT 0.50,
  `best_der` DECIMAL(5,2) DEFAULT NULL,
  `best_wer` DECIMAL(5,2) DEFAULT NULL,
  `pvr_rate` DECIMAL(5,2) NOT NULL DEFAULT 0.00,
  `status` VARCHAR(20) COLLATE utf8mb4_bin NOT NULL DEFAULT 'COMPLETED',
  `started_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `completed_at` DATETIME DEFAULT NULL,
  PRIMARY KEY (`run_id`),
  KEY `fk_runs_dataset` (`dataset_id`),
  CONSTRAINT `fk_runs_dataset` FOREIGN KEY (`dataset_id`) REFERENCES `datasets` (`dataset_id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

-- 10. Journal des Métriques par Époque (Courbes Temps Réel)
CREATE TABLE IF NOT EXISTS `epoch_metrics` (
  `metric_id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `run_id` VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
  `epoch_num` SMALLINT(6) NOT NULL,
  `train_loss` DECIMAL(8,4) NOT NULL,
  `val_loss` DECIMAL(8,4) NOT NULL,
  `pi_consistency_loss` DECIMAL(8,4) NOT NULL,
  `val_der_with_case` DECIMAL(5,2) NOT NULL,
  `val_der_without_case` DECIMAL(5,2) NOT NULL,
  `val_wer_with_case` DECIMAL(5,2) NOT NULL,
  `val_wer_without_case` DECIMAL(5,2) NOT NULL,
  `val_pvr_violations` DECIMAL(5,2) NOT NULL,
  `baseline_der_with_case` DECIMAL(5,2) NOT NULL,
  `baseline_pvr_violations` DECIMAL(5,2) NOT NULL,
  PRIMARY KEY (`metric_id`),
  KEY `idx_metrics_run_epoch` (`run_id`, `epoch_num`),
  CONSTRAINT `fk_metrics_run` FOREIGN KEY (`run_id`) REFERENCES `training_runs` (`run_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

-- 11. Table Hybride d'Analyse Poétique & Scansion Neuro-Symbolique (Pont FiboTri <-> Metarab)
CREATE TABLE IF NOT EXISTS `bayt_scansion_logs` (
  `scansion_id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `sadr_raw` VARCHAR(200) COLLATE utf8mb4_bin NOT NULL COMMENT 'Premier hémistiche (الشطر الأول - الصدر)',
  `ajuz_raw` VARCHAR(200) COLLATE utf8mb4_bin DEFAULT '' COMMENT 'Second hémistiche (الشطر الثاني - العجز)',
  `sadr_vocalized` VARCHAR(400) COLLATE utf8mb4_bin NOT NULL,
  `ajuz_vocalized` VARCHAR(400) COLLATE utf8mb4_bin DEFAULT '',
  `sadr_rhythm_bits` VARCHAR(120) COLLATE utf8mb4_bin NOT NULL COMMENT 'Signature binaire RTL π(Y_tri) du Ṣadr',
  `ajuz_rhythm_bits` VARCHAR(120) COLLATE utf8mb4_bin DEFAULT '' COMMENT 'Signature binaire RTL π(Y_tri) de l''Ajuz',
  `sadr_y_tri_json` JSON NOT NULL,
  `ajuz_y_tri_json` JSON DEFAULT NULL,
  `detected_bahr_code` VARCHAR(32) COLLATE utf8mb4_bin DEFAULT NULL COMMENT 'Code B1..B16 identifié dans Metarab',
  `detected_bahr_name_ar` VARCHAR(64) COLLATE utf8mb4_bin DEFAULT NULL,
  `detected_style` VARCHAR(32) COLLATE utf8mb4_bin DEFAULT 'TAME',
  `confidence_score` DECIMAL(5,2) NOT NULL DEFAULT 100.00,
  `tafail_sadr_json` JSON DEFAULT NULL COMMENT 'Décomposition en Tafā''īl et Ziḥāfāt du Ṣadr',
  `tafail_ajuz_json` JSON DEFAULT NULL COMMENT 'Décomposition en Tafā''īl et Ziḥāfāt de l''Ajuz',
  `is_fibonacci_valid` TINYINT(1) NOT NULL DEFAULT 1,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`scansion_id`),
  KEY `idx_scansion_bahr` (`detected_bahr_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

-- ====================================================================================
-- PARTIE III : DONNÉES DE RÉFÉRENCE INITIALES (REF_BAHR, REF_RHYTHM, REF_ALPHABET)
-- ====================================================================================

INSERT IGNORE INTO `ref_bahr` (`id`, `code`, `name`, `signature`, `style`, `parent_id`) VALUES
(1,'B1-B1','الطويل','0101011/0101011','TAME',NULL),
(2,'B2-B2','المديد','01101/01101','TAME',NULL),
(3,'B3-B3','البسيط','01101/01101','TAME',NULL),
(4,'B4-B4','الوافر','0111011/0111011','TAME',NULL),
(5,'B5-B5','الكامل','0110111/0110111','TAME',NULL),
(6,'B6-B6','الهزج','0101011/0101011','TAME',NULL),
(7,'B7-B7','الرجز','0110101/0110101','TAME',NULL),
(8,'B8-B8','الرمل','0101101/0101101','TAME',NULL),
(9,'B9-B9','السريع','1010101/1010101','TAME',NULL),
(10,'B10-B10','المنسرح','0110101/0110101','TAME',NULL),
(11,'B11-B11','الخفيف','0101101/0101101','TAME',NULL),
(12,'B12-B12','المضارع','0101011/0101011','TAME',NULL),
(13,'B13-B13','المقتضب','0110101/0110101','TAME',NULL),
(14,'B14-B14','المجتث','0101101/0101101','TAME',NULL),
(15,'B15-B15','المتقارب','01011/01011','TAME',NULL),
(16,'B16-B16','المتدارك','01101/01101','TAME',NULL);

INSERT IGNORE INTO `ref_rhythm` (`id`, `code`, `name`, `transform`, `valeur`, `parent_id`) VALUES
(1,'T1','فعولن','IDENTITE','01011',NULL),
(2,'T2','فاعلن','IDENTITE','01101',NULL),
(3,'T3','مفاعيلن','IDENTITE','0101011',NULL),
(4,'T4','فاعلاتن','IDENTITE','0101101',NULL),
(5,'T5','مستفعلن','IDENTITE','0110101',NULL),
(6,'T6','مفعولات','IDENTITE','1010101',NULL),
(7,'T7','مفاعلتن','IDENTITE','0111011',NULL),
(8,'T8','متفاعلن','IDENTITE','0110111',NULL),
(9,'T11','فعول','KABD','1011',1),
(10,'T12','فعو','HATHF','011',1),
(11,'T13','فع','BATR','01',1),
(12,'T14','فعلن','KHARM','0111',1),
(13,'T21','فعلن','KHABN','0111',2),
(14,'T22','فاعلاتن','TARFIL','0101101',2),
(15,'T23','فعلن','KATAE','0101',2),
(16,'T31','مفاعلن','KABD','011011',3),
(17,'T32','مفاعيل','KAF','101011',3),
(18,'T33','فعولن','HATHF','01011',3),
(19,'T34','مفعولن','KHARM','010101',3),
(20,'T41','فعلاتن','KHABN','010111',4),
(21,'T42','فاعلات','KAF','101101',4),
(22,'T43','فعلات','CHAKL','10111',4),
(23,'T44','فاعلن','HATHF','01101',4),
(24,'T45','فعلن','BATR','0101',4),
(25,'T46','مفعولن','TACHEIT','010101',4),
(26,'T47','فاعلان','KASR','001101',4),
(27,'T51','مفاعلن','KHABN','011011',5),
(28,'T52','مفتعلن','TAY','011101',5),
(29,'T53','مفعلن','KHABL','01111',5),
(30,'T54','مستفعلاتن','TARFIL','010110101',5),
(31,'T55','مفعولن','KATAE','010101',5),
(32,'T56','فعولن','KABL','01011',5),
(33,'T61','فعولات','KHABN','101011',6),
(34,'T62','مفعلات','TAY','101101',6),
(35,'T63','فعلات','KHABL','10111',6),
(36,'T64','فعلن','SALAM','0111',6),
(37,'T65','مفعولن','KACHF','010101',6),
(38,'T71','مفاعلن','AKLE','011011',7),
(39,'T72','مفاعيلن','ASBE','0101011',7),
(40,'T73','فعولات','NAKS','101011',7),
(41,'T74','فعولن','KATF','01011',7),
(42,'T81','مفاعلن','WAKS','011011',8),
(43,'T82','مستفعلن','IDMAR','0110101',8),
(44,'T83','مفتعلن','KHAZL','011101',8),
(45,'T84','متفاعلاتن','TARFIL','010110111',8),
(46,'T85','متفاعل','KATAE','010111',8),
(47,'T86','فعلن','HATHATH','0111',8);

SET FOREIGN_KEY_CHECKS = 1;
