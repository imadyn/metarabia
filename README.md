# Metarabia — Metarab × FiboTri-Tachkil

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.1.6-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Angular](https://img.shields.io/badge/Angular-8.0-DD0031?logo=angular&logoColor=white)](https://angular.io/)
[![Java](https://img.shields.io/badge/Java-8%20%2F%2011%20LTS-007396?logo=openjdk&logoColor=white)](https://adoptium.net/)
[![MySQL](https://img.shields.io/badge/MySQL-5.7%20%2F%208.0-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![JHipster](https://img.shields.io/badge/JHipster-6.2.0-3E8ACC?logo=jhipster&logoColor=white)](https://www.jhipster.tech/)

**Plateforme hybride de prosodie arabe (*'Ilm al-'Arūḍ*), d'identification des mètres poétiques d'Al-Khalīl et de vocalisation neuro-symbolique.**

Application web monolithique **Spring Boot 2.1.6 (Java 8 / compatible JDK 11 LTS)** et **Angular 8 (TypeScript / Webpack)** combinant :
1. **Le référentiel métrique et prosodique d'Al-Khalīl (*Metarab*)** : identification automatique des **16 metres poétiques arabes (*Buḥūr* `B1..B16`)**, de leurs **93 déclinaisons** (*Tāmm, Wāfī, Majzū', Mashṭūr, Manhūk*) et des **47 pieds métriques (*Tafā'īl* `T1..T8`)** munis de leurs **28 transformations (*Ziḥāfāt & 'Ilal*)**.
2. **Le moteur neuro-symbolique *FiboTri-Tachkil*** : encodage modal tripolaire sur $\mathcal{V} = \{0, 1, 2, 3, \varphi\}$, projection binaire surjective $\pi : Y_{\text{tri}} \twoheadrightarrow Y_{\text{bin}}$, transducteur *Sandhi* (14 lettres solaires et 14 lettres lunaires) et validation phonotactique stricte par l'**Automate de Fibonacci** (interdiction du *iltiqā' al-sākinayn* `00`, bornée à $N_{\max} = 200$ lettres arabes).

---

## Sommaire

- [Aperçu & Fonctionnalités Principales](#aperçu--fonctionnalités-principales)
- [1. Fondements Scientifiques & Architecture Hybride](#1-fondements-scientifiques--architecture-hybride)
- [2. Les 16 Mers Poétiques (*Buḥūr*) et les 8 Pieds Fondamentaux (*Uṣūl*)](#2-les-16-mers-poétiques-buḥūr-et-les-8-pieds-fondamentaux-uṣūl)
- [3. Prérequis & Installation](#3-prérequis--installation)
- [4. Compilation, Lancement & Déploiement](#4-compilation-lancement--déploiement)
- [5. Référence de l'API REST & WebSocket](#5-référence-de-lapi-rest--websocket)
- [6. Architecture & Structure du Projet](#6-architecture--structure-du-projet)
- [7. Synthèse Technique & Améliorations](#7-synthèse-technique--améliorations)
- [8. Contribution & Références](#8-contribution--références)

---

## Aperçu & Fonctionnalités Principales

| Module | Route / Accès | Description |
|:---|:---|:---|
| **Accueil & Chatbot Al-Khalīl AI** | `/` *(public)* | Assistant conversationnel bilingue (français / arabe) : questions sur *'Ilm al-'Arūḍ*, les 16 *Buḥūr*, les 8 *Tafā'īl*, la théorie *FiboTri-Tachkil* et scansion en direct de vers vocalisés (`الصدر / العجز`). |
| **Recherche de Baḥr par vers (*Bayt*)** | `/bahrbait` *(public)* | Identification des mers poétiques à partir d'un vers ou d'hémistiches et suggestions morpho-prosodiques. |
| **Recherche de Baḥr par *Tafā'īl*** | `/bahr` *(public)* | Construction et combinaison de pieds métriques pour retrouver le *Baḥr* correspondant. |
| **Chat temps réel (WebSocket)** | `/chat` *(authentifié `ROLE_USER`)* | Messagerie instantanée STOMP/SockJS sécurisée par JWT (`MESSAGE` et indicateurs `TYPING`). |
| **Administration & Référentiels** | `/admin` *(authentifié)* | Gestion des utilisateurs, métriques, documentation Swagger et entités prosodiques (`ref_bahr`, `ref_rhythm`, `ref_alphabet`, `type_tb`). |
| **Internationalisation (i18n)** | Global | Interface traduite en arabe (`ar-ly`), français (`fr`), anglais (`en`) et espagnol (`es`). |

---

## 1. Fondements Scientifiques & Architecture Hybride

Cette plateforme s'appuie sur deux cadres théoriques complémentaires :

- **Article 1 — *Rhythms of Arabic Words and Fibonacci Words*** *(Benkoudad, Azizi & El Amrani, 2021)* :
  - Codage binaire de droite à gauche (RTL) de tout mot ou hémistiche arabe : `1` = consonne vocalisée (*mutaḥarrik*), `0` = consonne quiescente (*sākin* ou lettre de prolongation *madd*).
  - **Théorème d'Isomorphisme de Fibonacci** : l'ensemble des signatures prosodiques arabes valides de longueur binaire $l$ sans rencontre de deux quiescentes consécutives (`00`) est en bijection avec les mots de Fibonacci, de cardinalité $F_{l+1}$.
- **Article 2 — *From the Fibonacci Sequence to Tripolar Modal Logic*** *(Kharbach, Benkoudad & Kaddari, 2026)* :
  - Raffinement de chaque bit `1` (*mutaḥarrik*) selon ses trois pôles vocaliques arabes sur $\mathcal{V} = \{0, 1, 2, 3, \varphi\}$ :
    - `0` : *Sukūn / Madd* (`ْ`)
    - `1` : *Fatḥa* (`َ`)
    - `2` : *Kasra* (`ِ`)
    - `3` : *Ḍamma* (`ُ`)
    - $\varphi$ : lettre élidée ou assimilée en liaison (*Sandhi* : *Hamzat al-Waṣl* et *Lām Shamsiyya*)
  - **Morphisme de projection surjective $\pi$** :
    $$\pi(0) = 0, \quad \pi(1) = \pi(2) = \pi(3) = 1$$
    reliant les codes modaux tripolaires aux 4 briques binaires de Fibonacci (`b='1'`, `c='01'`, `d='10'`, `e='010'`) et aux signatures rythmiques binaires de **Metarab**.

### Pont Neuro-Symbolique FiboTri ↔ Metarab

Lorsqu'un vers poétique (*Bayt* = *Ṣadr* + *'Ajuz*) est soumis :
1. Le moteur **FiboTri-Tachkil** (`FiboTriEngineService`) applique les règles phonétiques prosodiques (*Kitāba 'Arūḍiyya* : dédoublement de la *Shadda*, *Tanwīn* → *Nūn sākina*, assimilation solaire *Al-Ta'rīf* sur les 14 lettres solaires, *Iẓhār Qamarī* sur les 14 lettres lunaires, saturation *Ishbā'* (إشباع) de fin d'hémistiche) et produit les vecteurs tripolaires et la signature binaire RTL (`valeurRhythmRtl`).
2. L'**Automate de Fibonacci** vérifie l'absence du motif interdit `00` ainsi que le respect de la contrainte finale.
3. Le service **Metarab** (`BahrCombineService`) interroge les tables MySQL (`bahr_combine_bis` : 7 521 signatures d'hémistiches ; `bahr_combine` : 590 410 signatures de vers complets) pour identifier le metre poétique (*Baḥr* `B1..B16`).

---

## 2. Les 16 Metres Poétiques (*Buḥūr*) et les 8 Pieds Fondamentaux (*Uṣūl*)

### Les 16 Metres Poétiques (*Buḥūr* `B1..B16`)

| Code | Metre Poétique (*Baḥr*) | Nom Arabe | *Tafā'īl* de Référence | Signature de Référence |
|:---:|:---|:---|:---|:---:|
| `B1` | At-Tawīl (Le Long) | بحر الطويل | فَعُولُنْ مَفَاعِيلُنْ فَعُولُنْ مَفَاعِيلُنْ | `0101011 / 0101011` |
| `B2` | Al-Madīd (L'Étendu) | بحر المديد | فَاعِلَاتُنْ فَاعِلُنْ فَاعِلَاتُنْ | `01101 / 01101` |
| `B3` | Al-Basīṭ (L'Étalé) | بحر البسيط | مُسْتَفْعِلُنْ فَاعِلُنْ مُسْتَفْعِلُنْ فَاعِلُنْ | `01101 / 01101` |
| `B4` | Al-Wāfir (L'Abondant) | بحر الوافر | مُفَاعَلَتُنْ مُفَاعَلَتُنْ فَعُولُنْ | `0111011 / 0111011` |
| `B5` | Al-Kāmil (Le Parfait) | بحر الكامل | مُتَفَاعِلُنْ مُتَفَاعِلُنْ مُتَفَاعِلُنْ | `0110111 / 0110111` |
| `B6` | Al-Hazaj (Le Trille) | بحر الهزج | مَفَاعِيلُنْ مَفَاعِيلُنْ | `0101011 / 0101011` |
| `B7` | Ar-Rajaz (Le Cadencé) | بحر الرجز | مُسْتَفْعِلُنْ مُسْتَفْعِلُنْ مُسْتَفْعِلُنْ | `0110101 / 0110101` |
| `B8` | Ar-Ramal (Le Courant) | بحر الرمل | فَاعِلَاتُنْ فَاعِلَاتُنْ فَاعِلَاتُنْ | `0101101 / 0101101` |
| `B9` | As-Sarī' (Le Rapide) | بحر السريع | مُسْتَفْعِلُنْ مُسْتَفْعِلُنْ فَاعِلُنْ | `1010101 / 1010101` |
| `B10` | Al-Munsariḥ (Le Fluide) | بحر المنسرح | مُسْتَفْعِلُنْ مَفْعُولَاتُ مُسْتَفْعِلُنْ | `0110101 / 0110101` |
| `B11` | Al-Khafīf (Le Léger) | بحر الخفيف | فَاعِلَاتُنْ مُسْتَفْعِلُنْ فَاعِلَاتُنْ | `0101101 / 0101101` |
| `B12` | Al-Muḍāri' (Le Similaire) | بحر المضارع | مَفَاعِيلُنْ فَاعِلَاتُنْ | `0101011 / 0101011` |
| `B13` | Al-Muqtaḍab (Le Concis) | بحر المقتضب | مَفْعُولَاتُ مُسْتَفْعِلُنْ | `0110101 / 0110101` |
| `B14` | Al-Mujtathth (L'Écourté) | بحر المجتث | مُسْتَفْعِلُنْ فَاعِلَاتُنْ | `0101101 / 0101101` |
| `B15` | Al-Mutaqārib (Le Rapproché) | بحر المتقارب | فَعُولُنْ فَعُولُنْ فَعُولُنْ فَعُولُنْ | `01011 / 01011` |
| `B16` | Al-Mutadārak / Al-Khabab | بحر المتدارك | فَاعِلُنْ فَاعِلُنْ فَاعِلُنْ فَاعِلُنْ | `01101 / 01101` |

### Les 8 Pieds Fondamentaux (*Al-Uṣūl ath-Thamāniya*, `T1..T8`)

| Code | *Taf'īla* | Translittération | Signature Binaire RTL | Décomposition (*Sabab* / *Watid*) |
|:---:|:---:|:---|:---:|:---|
| `T1` | فَعُولُنْ | *Fa'ūlun* | `01011` | *Watid Majmū'* (`011`) + *Sabab Khafīf* (`01`) |
| `T2` | مَفَاعِيلُنْ | *Mafā'īlun* | `0101011` | *Watid Majmū'* (`011`) + 2 × *Sabab Khafīf* (`01`) |
| `T3` | مُفَاعَلَتُنْ | *Mufā'alatun* | `0111011` | *Watid Majmū'* (`011`) + *Sabab Thaqīl* (`11`) + *Sabab Khafīf* (`01`) |
| `T4` | فَاعِلُنْ | *Fā'ilun* | `01101` | *Sabab Khafīf* (`01`) + *Watid Majmū'* (`011`) |
| `T5` | فَاعِلَاتُنْ | *Fā'ilātun* | `0101101` | *Sabab Khafīf* (`01`) + *Watid Majmū'* (`011`) + *Sabab Khafīf* (`01`) |
| `T6` | مُسْتَفْعِلُنْ | *Mustaf'ilun* | `0110101` | 2 × *Sabab Khafīf* (`01`) + *Watid Majmū'* (`011`) |
| `T7` | مُتَفَاعِلُنْ | *Mutafā'ilun* | `0110111` | *Sabab Thaqīl* (`11`) + *Sabab Khafīf* (`01`) + *Watid Majmū'* (`011`) |
| `T8` | مَفْعُولَاتُ | *Maf'ūlātu* | `1010101` | 2 × *Sabab Khafīf* (`01`) + *Watid Mafrūq* (`101`) |

---

## 3. Prérequis & Installation

### Prérequis techniques

- **Java** : **JDK 8** ou **JDK 11 LTS** (bytecode cible `1.8` ; `jaxb-runtime` `2.3.2` est inclus dans `pom.xml` pour la compatibilité JDK 11).
  > ⚠️ Les versions récentes (**JDK 17+ / 27**) ne sont pas compatibles avec Spring Boot 2.1.6 / JHipster 6.2.0. Si une autre version est définie par défaut, pointez `JAVA_HOME` vers un JDK 8 ou 11.
- **Base de données** : **MySQL 5.7 ou 8.0** (port `3306`, encodage `utf8mb4`).
- **Node.js & npm** : **Node.js `v10.16.1`** (recommandé, `>= 8.9.0`) et **npm `6.x`**.
- **Elasticsearch** *(optionnel)* : non requis pour démarrer en mode autonome MySQL (le client Jest est tolérant aux pannes sur `localhost:9200`).
- **Maven** : inclus via le wrapper (`./mvnw` / `mvnw.cmd`).

### Cloner le dépôt GitHub

```bash
git clone https://github.com/imadyn/metarabia.git
cd metarabia
```

### Configuration de la base de données MySQL

1. Créez la base `metarab` et l'utilisateur associé (adaptez le mot de passe selon votre environnement) :
   ```sql
   CREATE DATABASE metarab CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE USER 'metarabuser'@'localhost' IDENTIFIED BY '<votre_mot_de_passe>';
   GRANT ALL PRIVILEGES ON metarab.* TO 'metarabuser'@'localhost';
   FLUSH PRIVILEGES;
   ```
2. Importez le dump initial de référence contenant les tables prosodiques (`ref_bahr`, `ref_rhythm`, `ref_alphabet`, `type_tb`, `bahr_combine`, `bahr_combine_bis`) :
   ```bash
   mysql -u metarabuser -p metarab < sql/metarab.sql
   ```
   > **Note GitHub** : `sql/metarab.sql` pèse environ **67 Mo** (au-dessus du seuil d'avertissement de 50 Mo de GitHub, sous la limite de 100 Mo). L'utilisation de [Git LFS](https://git-lfs.com/) est recommandée si vous versionnez ce fichier.
3. Les migrations incrémentales **FiboTri-Tachkil** sont gérées automatiquement au démarrage par **Liquibase** (`src/main/resources/config/liquibase/changelog/20261113000000_added_entity_FiboTri.xml`).

> [!IMPORTANT]
> **Identifiants & Secrets (Dépôt public / Production)** :
> Les valeurs présentes dans `src/main/resources/config/application-dev.yml` et `src/main/resources/config/application-prod.yml` (mots de passe MySQL, clé secrète JWT `jhipster.security.authentication.jwt.base64-secret`, et identifiants des comptes par défaut `admin` / `user`) sont uniquement destinées à un usage local de démonstration.
> **Vérifiez et changez impérativement toutes ces valeurs** (ou injectez-les via des variables d'environnement) avant toute utilisation sur un dépôt public ou un déploiement en production.

---

## 4. Compilation, Lancement & Déploiement

### 1. Compiler le backend Java (sans reconstruire Webpack)

**Linux / macOS :**
```bash
export JAVA_HOME=/chemin/vers/jdk11   # si votre JDK par défaut n'est pas 8 ou 11
./mvnw test-compile -Pdev,!webpack
```

**Windows (PowerShell) :**
```powershell
$env:JAVA_HOME = "C:\jdk11"
$env:PATH = "C:\jdk11\bin;" + $env:PATH
.\mvnw.cmd test-compile "-Pdev,!webpack"
```

### 2. Construire le frontend Angular 8 (Webpack)

**Linux / macOS (avec Node 10) :**
```bash
npm install
npm run webpack:build
```

**Windows (PowerShell, avec le binaire local `node\node.exe` si présent) :**
```powershell
$env:PATH = "$PWD\node;" + $env:PATH
.\node\node.exe .\node\node_modules\npm\bin\npm-cli.js install
.\node\node.exe .\node\node_modules\npm\bin\npm-cli.js run webpack:build
```

### 3. Lancer l'application complète (`http://localhost:8080`)

Une fois le bundle frontend généré dans `target/classes/static/` :

**Linux / macOS :**
```bash
./mvnw spring-boot:run -Pdev,!webpack
```

**Windows (PowerShell) :**
```powershell
$env:JAVA_HOME = "C:\jdk11"
$env:PATH = "C:\jdk11\bin;" + $env:PATH
.\mvnw.cmd spring-boot:run "-Pdev,!webpack"
```

- **Application Web** : [http://localhost:8080](http://localhost:8080)
- **Identifiants par défaut (profil `dev`)** :
  - Administrateur : `admin` / `admin`
  - Utilisateur : `user` / `user`

Pour le développement frontend avec rechargement à chaud (*Hot Reload* sur `http://localhost:9060`, proxifié vers `http://localhost:8080`) :
```bash
npm start
```

### 4. Tests automatisés

```bash
# Tests backend (Java / Spring Boot)
./mvnw test -Pdev,!webpack

# Lint + tests frontend (TSLint / Jest)
npm test
```

### 5. Build de production & déploiement Kubernetes

```bash
# Package JAR optimisé (profil prod + Webpack prod)
./mvnw -Pprod clean verify
```

Des manifestes Kubernetes pour le déploiement (application, MySQL, Elasticsearch, JHipster Registry) sont disponibles dans `metarab/`, `registry/`, `namespace.yml` et `kubectl-apply.sh`.

---

## 5. Référence de l'API REST & WebSocket

### A. Endpoints Neuro-Symboliques FiboTri-Tachkil & Chatbot (`/api/fibotri/*` & `/api/chatbot/*`) *(Accès public)*

| Méthode | Endpoint | Description |
|:---|:---|:---|
| `POST` | `/api/chatbot/ask` | **Chatbot Al-Khalīl AI** : répond en français et en arabe sur *'Ilm al-'Arūḍ*, les 16 *Buḥūr* (`B1..B16`), les 8 *Tafā'īl*, la théorie FiboTri et réalise la scansion en direct d'un vers ou d'un hémistiche soumis. |
| `GET` | `/api/chatbot/suggestions` | Retourne la liste des suggestions rapides affichées dans le chatbot de la page d'accueil. |
| `POST` | `/api/fibotri/vocalize` | Encode un texte ou hémistiche arabe vocalisé ($N \le 200$) en codes modaux tripolaires (`tripolarCodes`), projette vers la signature binaire RTL `valeurRhythmRtl` (option `ishbaaHemistichEnd`) et valide l'Automate de Fibonacci (`isFibonacciValid`). |
| `POST` | `/api/fibotri/analyse-bayt` | Analyse hybride complète d'un vers (*Ṣadr* + *'Ajuz*) : encodage FiboTri (`sadr`, `ajuz`) + identification des mers poétiques (`matchedBahrs`, `bahrCombine`) via `BahrCombineService.searchByKeyBahr(...)`. |

**Exemple de requête `curl` (`POST /api/fibotri/analyse-bayt`) :**

```bash
curl -X POST http://localhost:8080/api/fibotri/analyse-bayt \
  -H "Content-Type: application/json" \
  -d '{
    "sadr": "قِفَا نَبْكِ مِنْ ذِكْرَى حَبِيبٍ وَمَنْزِلِ",
    "ajuz": "بِسِقْطِ اللِّوَى بَيْنَ الدَّخُولِ فَحَوْمَلِ"
  }'
```

### B. Endpoints Prosodiques Metarab (`/api/_search/*` & `/api/*`) *(Accès public)*

| Méthode | Endpoint | Description |
|:---|:---|:---|
| `POST` | `/api/_search/ref-bahrs/baitbykey` | Identifie les mers poétiques (`B1..B16`) communes aux signatures binaires RTL `partie1` (*Ṣadr*) et `partie2` (*'Ajuz*) via `bahr_combine_bis`. |
| `POST` | `/api/_search/ref-bahrs/bahrbybait` | Identifie la mer poétique à partir d'une signature binaire complète issue d'une séquence de *Tafā'īl* (`bahr_combine`, avec repli automatique sur `bahr_combine_bis`). |
| `GET` | `/api/analyser-mot?mot=...` | Génère les suggestions morpho-prosodiques vocalisées d'un mot arabe selon les 4 déclinaisons finales (`ُ`, `َ`, `ِ`, `ْ`). |
| `GET` | `/api/ref-bahrs` | Liste paginée et filtrable des 93 déclinaisons des 16 *Buḥūr*. |
| `GET` | `/api/ref-rhythms` | Liste paginée des 47 *Tafā'īl* et leurs transformations (*Ziḥāfāt & 'Ilal*). |
| `GET` | `/api/type-tbs` | Associations positionnelles *Baḥr* ↔ *Taf'īla* (`HACHW`, `AROUD`, `DARB`). |
| `GET` | `/api/ref-alphabets` | Référentiel des lettres arabes et classification rythmique (`SOLAIRE`, `LUNAIRE`, `MADD`, `HAMZA`). |

### C. WebSocket — Chat Temps Réel (STOMP / SockJS)

| Élément | Valeur | Description |
|:---|:---|:---|
| **Endpoint SockJS** | `/websocket/chat` | Point d'entrée WebSocket avec authentification JWT au `CONNECT` STOMP (header `X-Authorization` ou `Authorization: Bearer <token>`). |
| **Destination d'envoi** | `/app/chat` | Reçoit un `MessageDTO` (`type`: `MESSAGE` ou `TYPING`, `message`). |
| **Topic de diffusion** | `/topic/chat` | Diffuse les événements validés et enrichis avec le nom d'utilisateur authentifié (`fromUserName`). |

---

## 6. Architecture & Structure du Projet

```text
metarabia/
├── src/
│   ├── main/
│   │   ├── java/ac/fidoteam/alkhalil/
│   │   │   ├── config/          # Spring Security, JWT, WebSocket STOMP, Liquibase, Elasticsearch
│   │   │   ├── domain/          # Entités JPA (RefBahr, RefRhythm, RefAlphabet, TypeTB, BahrCombine…)
│   │   │   ├── repository/      # Repositories Spring Data JPA & Elasticsearch
│   │   │   ├── service/
│   │   │   │   ├── dto/         # DTOs (BahrBaitSearchCriteria, MessageDTO…)
│   │   │   │   └── impl/        # FiboTriEngineService, PoetryChatbotService, BahrCombineServiceImpl
│   │   │   ├── web/rest/        # Contrôleurs REST & WebSocket (FiboTriResource, PoetryChatbotResource, ChatController…)
│   │   │   └── websocket/       # Écouteurs d'événements WebSocket
│   │   ├── resources/config/    # application-{dev,prod}.yml, changelog Liquibase & SQL
│   │   └── webapp/
│   │       ├── app/             # Modules Angular 8 (home, search-bahr, search-bahr-bait, chat, admin, entities)
│   │       └── i18n/            # Traductions (ar-ly, fr, en, es)
│   └── test/                    # Tests unitaires et d'intégration (Java & Jest)
├── sql/
│   ├── metarab.sql              # Dump MySQL complet des signatures prosodiques (~67 Mo)
│   └── metarab_fibotri_hybrid_mysql.sql
├── webpack/                     # Configuration Webpack (dev / prod)
├── metarab/                     # Manifestes Kubernetes (App, MySQL, Elasticsearch)
├── registry/                    # Manifestes JHipster Registry
├── pom.xml                      # Configuration Maven (Spring Boot 2.1.6 / JHipster 6.2.0)
└── package.json                 # Dépendances & scripts Angular 8 / Webpack
```

---

## 7. Synthèse Technique & Améliorations

### Backend (Java / Spring Boot / Liquibase)
- **Suppression de la dépendance système cassée (`pom.xml`)** et implémentation autonome de `FiboTriEngineService` (`analyzeWordSuggestions`, transducteur *Sandhi* pour l'article défini `ال`, assimilation solaire/lunaire et abrègement prosodique devant `ال`).
- **Alignement de `FiboTriResource.java`** sur `BahrBaitSearchCriteria` et `BahrCombineService.searchByKeyBahr(...)`.
- **Compatibilité JDK 8u331+ / JDK 11 & mode autonome MySQL** (`ElasticsearchIndexService` via `BeanUtils.getPropertyDescriptor`, tolérance aux pannes dans `ElasticsearchConfiguration`).
- **Correction des requêtes prosodiques** (`trim(b.valeurRhythm)` et repli sur `bahr_combine_bis` dans `BahrCombineRepository` / `BahrCombineServiceImpl`).
- **Alignement du schéma Liquibase & JPA** (`ref_alphabet.rhythm` en `VARCHAR(16)`, `ref_bahr.signature` en `VARCHAR(64)`, migration `20261113000000_added_entity_FiboTri.xml` avec préconditions compatibles MySQL / H2).
- **Sécurisation du chat WebSocket** (`WebSocketConfiguration`, `ChatController`) : résolution JWT via `X-Authorization` / `Authorization`, filtrage des types `MESSAGE` / `TYPING` et attribution serveur de `fromUserName`.

### Frontend (Angular 8 / Webpack / i18n)
- **Nettoyage de `package.json`** : suppression des générateurs JHipster dépréciés ou incompatibles Windows.
- **Correction de `SearchBahrComponent`** (`onChoise(position)`, réinitialisation de `refBahrListMap` et concaténation déterministe des pieds `1..typeBahr`).
- **Harmonisation i18n** (`ar-ly`, `fr`, `en`, `es`) des noms des 16 *Buḥūr* avec la table `ref_bahr`.
- **Nettoyage des fichiers dupliqués et sensibles** : suppression de `src/main/webapp/i18n/ar-ly2/`, d'un changelog Liquibase et d'un service Angular dupliqués, ainsi que de l'ancien jeton Jenkins exposé en clair.

---

## 8. Contribution & Références

### Contribuer

1. Forkez le dépôt : `https://github.com/imadyn/metarabia`
2. Créez une branche dédiée : `git checkout -b feat/ma-fonctionnalite`
3. Committez vos modifications : `git commit -m "feat: description concise"`
4. Poussez la branche : `git push origin feat/ma-fonctionnalite`
5. Ouvrez une **Pull Request** vers la branche principale.

### Références scientifiques

1. **Benkoudad, Azizi & El Amrani (2021)** — *Rhythms of Arabic Words and Fibonacci Words*.
2. **Kharbach, Benkoudad & Kaddari (2026)** — *From the Fibonacci Sequence to Tripolar Modal Logic*.
