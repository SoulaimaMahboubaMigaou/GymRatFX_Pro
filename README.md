# 💪 GymRatFX Pro

> **Application desktop de gestion de salle de sport** — Java 17 · JavaFX 17 · MySQL · Maven · MVC

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk)
![JavaFX](https://img.shields.io/badge/JavaFX-17.0.10-blue?style=for-the-badge)
![MySQL](https://img.shields.io/badge/MySQL-9.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.x-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Platform](https://img.shields.io/badge/Platform-Windows-0078D6?style=for-the-badge&logo=windows)
![Version](https://img.shields.io/badge/Version-2.0.0-brightgreen?style=for-the-badge)

---

## 📌 À propos

**GymRatFX Pro** est une application desktop complète conçue pour simplifier la gestion quotidienne d'une salle de sport.  
Elle permet de gérer les clients, suivre les abonnements, visualiser les revenus et recevoir des alertes d'expiration — le tout **sans connexion internet**, directement depuis votre poste Windows.

Construite avec une architecture **MVC propre** (Model · View · Controller + DAO + Service Layer), elle illustre les bonnes pratiques du développement Java desktop : séparation des responsabilités, accès aux données centralisé via Singleton, validation métier et gestion d'exceptions personnalisées.

---

## ✨ Fonctionnalités

| Module | Description |
|---|---|
| 🔐 **Authentification** | Login sécurisé avec hachage SHA-256 |
| 📊 **Dashboard** | KPIs temps réel : clients, abonnements actifs, revenus, alertes J-7 |
| 👥 **Gestion Clients** | CRUD complet · recherche instantanée · code client auto-généré · export CSV |
| 📋 **Abonnements** | Création avec calcul auto date de fin · activation/désactivation · export CSV |
| ⚙️ **Paramètres** | Changement sécurisé du mot de passe administrateur |

---

## 📸 Aperçu de l'application

### 📊 Page Dashboard
> Vue d'ensemble en temps réel — KPIs financiers et alertes d'abonnements expirant sous 7 jours.

![Dashboard](images/dashboard.png)

### 👥 Gestion des clients

![Clients](images/clients.png)


### 📋 Page Gestion des Abonnements
> Création d'abonnements avec sélection de plan, calcul automatique de la date de fin et suivi du statut actif/inactif.

![Subscriptions](images/subscription.png)

### ⚙️ Page Paramètres
> Interface sécurisée pour la gestion du compte administrateur.

![Settings](images/settings.png)

## 🏗️ Architecture du projet

```
GymRatFX Pro
├── controller/                    # Couche présentation (MVC)
│   ├── LoginController.java
│   ├── HomeController.java        ← Dashboard & KPIs
│   ├── ClientsController.java     ← CRUD Clients + Export CSV
│   ├── SubscriptionsController.java
│   ├── DashboardController.java
│   └── SettingsController.java
│
├── model/                         # Entités métier
│   ├── Client.java
│   ├── Plan.java
│   └── Subscription.java
│
├── dao/                           # Accès aux données (DAO Pattern)
│   ├── ClientDao.java
│   ├── SubscriptionDao.java
│   ├── PlanDao.java
│   ├── AdminDao.java
│   └── SingletonConnection.java   ← Connexion MySQL unique (Singleton)
│
├── service/                       # Logique métier
│   ├── AuthService.java
│   ├── ClientService.java
│   └── SubscriptionService.java
│
├── util/                          # Utilitaires transversaux
│   ├── AlertUtil.java
│   ├── CsvUtil.java
│   ├── HashUtil.java              ← SHA-256
│   ├── Validator.java
│   ├── CodeGenerator.java         ← Génération codes clients uniques
│   └── DBUtil.java
│
└── resources/view/                # Interfaces déclaratives FXML
    ├── login.fxml
    ├── home.fxml
    ├── clients.fxml
    ├── subscriptions.fxml
    ├── settings.fxml
    └── styles.css
```

**Design Pattern :** MVC · DAO · Service Layer · Singleton · Exception personnalisées

---

## 🛠️ Stack Technique

| Technologie | Version | Rôle |
|---|---|---|
| Java | 17 | Langage principal |
| JavaFX | 17.0.10 | Framework UI desktop |
| FXML | — | Déclaration des interfaces |
| MySQL | 9.0 | Base de données relationnelle |
| Apache Maven | 3.x | Gestion des dépendances & build |
| mysql-connector-j | 9.0.0 | Connecteur JDBC |
| ControlsFX | 11.2.1 | Composants UI avancés |

---

## 🚀 Installation & Lancement

### Prérequis

- Java JDK 17+
- MySQL Server 8+ ou 9+
- Apache Maven 3.6+

### 1. Cloner le projet

```bash
git clone https://github.com/TON_USERNAME/GymRatFX-Pro.git
cd GymRatFX-Pro
```

### 2. Initialiser la base de données

```sql
CREATE DATABASE gymrat;
USE gymrat;

CREATE TABLE admin (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  username        VARCHAR(50)  NOT NULL UNIQUE,
  password_hash   VARCHAR(64)  NOT NULL
);

CREATE TABLE client (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  client_code  VARCHAR(20)  NOT NULL UNIQUE,
  first_name   VARCHAR(50)  NOT NULL,
  last_name    VARCHAR(50)  NOT NULL,
  phone        VARCHAR(20),
  email        VARCHAR(100),
  created_at   DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE plan (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  name             VARCHAR(50) NOT NULL,
  duration_months  INT         NOT NULL,
  price            DOUBLE      NOT NULL
);

CREATE TABLE subscription (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  client_id   INT  NOT NULL,
  plan_id     INT  NOT NULL,
  start_date  DATE NOT NULL,
  end_date    DATE NOT NULL,
  active      BOOLEAN DEFAULT TRUE,
  FOREIGN KEY (client_id) REFERENCES client(id),
  FOREIGN KEY (plan_id)   REFERENCES plan(id)
);
```

### 3. Lancer l'application

```bash
mvn javafx:run
```

> Au premier lancement, renseignez les paramètres de connexion MySQL depuis l'onglet **Paramètres**.

---

## 🔑 Mots-clés

`Java` `JavaFX` `MySQL` `Maven` `FXML` `MVC` `DAO` `JDBC` `Desktop Application`  
`Gestion de salle de sport` `CRUD` `Export CSV` `SHA-256` `Singleton` `ControlsFX`  
`Java 17` `Windows Desktop` `Application de gestion` `Abonnements` `Clients`

---

## 📄 Licence

Ce projet est développé à des fins éducatives.  
© 2025 — GymRatFX Pro
