# TP3 - Application Backend Java avec Logging et Observabilité

> **Master 2 Informatique - Évolution et Restructuration des Logiciels**

Application de gestion de produits multi-utilisateurs avec système avancé de logging, tracing distribué, et génération de profils utilisateurs basée sur l'analyse comportementale.

---

## 📋 Table des matières

- [Vue d'ensemble](#-vue-densemble)
- [Prérequis](#-prérequis)
- [Installation](#-installation)
- [Configuration](#-configuration)
- [Exécution](#-exécution)
- [Utilisation](#-utilisation)
- [Système de Logging](#-système-de-logging)
- [Observabilité et Tracing](#-observabilité-et-tracing)
- [Architecture](#-architecture)
- [Tests Automatisés](#-tests-automatisés)
- [Dépannage](#-dépannage)

---

## 🎯 Vue d'ensemble

### Fonctionnalités principales

- ✅ **Gestion d'utilisateurs et de produits** (CRUD complet)
- ✅ **Double interface**: CLI (Picocli) + REST API (Spring Boot)
- ✅ **Logging structuré**: SLF4J + Logback avec format JSON
- ✅ **Profils comportementaux**: Analyse automatique des logs pour identifier les patterns d'utilisation
- ✅ **Tracing distribué**: OpenTelemetry + Jaeger pour la corrélation des requêtes
- ✅ **Frontend React**: Interface web moderne pour la gestion des produits
- ✅ **Tests automatisés**: Suite de tests Selenium + Cucumber
- ✅ **Containerisation**: Déploiement Docker Compose

### Technologies utilisées

| Catégorie | Technologies                                    |
|-----------|-------------------------------------------------|
| **Backend** | Java 21, Spring Boot 3.5.7, Spring Data MongoDB |
| **CLI** | Picocli 4.7.5                                   |
| **Logging** | SLF4J, Logback, Logstash Logback Encoder        |
| **Observabilité** | OpenTelemetry 1.35.0, Jaeger, OTEL Collector    |
| **Base de données** | MongoDB Atlas (Cloud)                           |
| **Frontend** | React, JavaScript, Vite                         |
| **Tests** | Selenium WebDriver, Cucumber, TestNG            |
| **Containerisation** | Docker, Docker Compose                          |

---

## 🔧 Prérequis

### Logiciels requis

- **Java 21** ou supérieur ([Télécharger OpenJDK](https://adoptium.net/))
- **Maven 3.9+** ([Installation](https://maven.apache.org/install.html))
- **Docker & Docker Compose** ([Installation](https://docs.docker.com/get-docker/))
- **Git** (pour cloner le dépôt)
- **Node.js 16+** (pour le frontend)

---

## 📥 Installation

### 1. Cloner le dépôt

```bash
git clone <url-du-depot>
cd logging-project
```

### 2. Vérifier les prérequis

```bash
# Vérifier Java
java -version
# Attendu: Java 21 ou supérieur

# Vérifier Maven
mvn -version

# Vérifier Docker
docker --version
docker compose version
```

### 3. Build du backend (optionnel si vous utilisez Docker)

```bash
cd backend
mvn clean package -DskipTests
cd ..
```

---

## ⚙️ Configuration

### 1. Créer le fichier `.env`

Créez un fichier `.env` à la racine du projet:

```env
MONGO_URI=mongodb+srv://<username>:<password>@<cluster>.mongodb.net/<database>?retryWrites=true&w=majority
```

Un accès en lecture/écriture a été configuré sur la base de données MongoDB Atlas de ce projet. Récupérez l'URI de connexion depuis le fichier .env.example et créez votre propre fichier `.env` avec les informations d'authentification.

---

## 🚀 Exécution

### Docker Compose 

Cette méthode démarre tous les services (backend, frontend, Jaeger, OTEL Collector):

```bash
# Démarrer tous les services
docker compose up -d

# Vérifier l'état des conteneurs
docker compose ps

# Voir les logs en temps réel
docker compose logs -f backend

# Arrêter tous les services
docker compose down
```

**Services démarrés:**
- Backend API: http://localhost:8080
- Frontend Web: http://localhost:5174
- Jaeger UI: http://localhost:16686
- OTEL Collector: ports 4317 (gRPC), 4318 (HTTP)

---

## 💡 Utilisation

### Interface CLI

#### Commandes disponibles

```bash
# === Gestion des produits ===

# Lister tous les produits
java -jar app.jar product --list --userId=<userId>

# Obtenir un produit spécifique
java -jar app.jar product --get=<productId> --userId=<userId>

# Ajouter un nouveau produit
java -jar app.jar product --add \
  --name="Laptop" \
  --price=1299.99 \
  --expiration=2025-12-31 \
  --userId=<userId>

# Mettre à jour un produit
java -jar app.jar product --update=<productId> \
  --name="New Name" \
  --price=999.99 \
  --userId=<userId>

# Supprimer un produit
java -jar app.jar product --delete=<productId> --userId=<userId>

# Rechercher des produits chers (prix >= minPrice)
java -jar app.jar product --minPrice=1000 --userId=<userId>

# === Simulation de logs ===

# Générer des logs de test
java -jar app.jar simulate \
  --highPriceThreshold=500 \
```

### API REST

#### Endpoints disponibles

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| `GET` | `/api/users/{userId}/products` | Lister tous les produits |
| `GET` | `/api/users/{userId}/products/{productId}` | Obtenir un produit spécifique |
| `POST` | `/api/users/{userId}/products` | Ajouter un nouveau produit |
| `PUT` | `/api/users/{userId}/products/{productId}` | Mettre à jour un produit |
| `DELETE` | `/api/users/{userId}/products/{productId}` | Supprimer un produit |
| `GET` | `/api/users/{userId}/products/expensive?minPrice=X` | Rechercher produits chers |

#### Exemples cURL

```bash
# Lister les produits de l'utilisateur 1
curl http://localhost:8080/api/users/1/products

# Ajouter un produit
curl -X POST http://localhost:8080/api/users/1/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Wireless Mouse",
    "price": 29.99,
    "description": "Ergonomic wireless mouse"
  }'

# Rechercher produits >= 1000€
curl "http://localhost:8080/api/users/1/products/expensive?minPrice=1000"
```

### Frontend Web

1. Ouvrez http://localhost:5174 dans votre navigateur
2. L'interface permet de:
   - Visualiser la liste des produits
   - Ajouter de nouveaux produits via un formulaire
   - Modifier des produits existants
   - Supprimer des produits
   - Filtrer par prix minimum

---

## 📊 Système de Logging

### Configuration

Le logging est configuré dans `backend/src/main/resources/logback-spring.xml`:

- **Format**: JSON structuré (facile à parser)
- **Destination**: Console + Fichier (`/logs/user-operations.json`)
- **Niveau**: INFO et supérieur

### Structure des logs

Chaque événement loggé contient:

```json
{
  "timestamp": "2025-12-21T12:00:01.234",
  "userId": "1",
  "userName": "Alice",
  "userEmail": "alice@example.com",
  "operationType": "READ",
  "action": "display",
  "productId": "101",
  "productName": "Laptop",
  "productPrice": 1299.99,
  "status": "SUCCESS",
  "executionTimeMs": 45
}
```

#### Types d'opérations

- **READ**: Consultation (display, fetch, view)
- **WRITE**: Modification (add, update, delete)
- **SEARCH**: Recherche avancée (expensive products, filtering)

### Génération de profils utilisateurs

Le `LogParser` analyse les logs et génère des profils comportementaux:

**Profils générés** (dans `/profiles/`):

1. **READ_HEAVY**: Utilisateur qui consulte principalement (ratio lecture > 60%)
2. **WRITE_HEAVY**: Utilisateur qui modifie fréquemment (ratio écriture > 30%)
3. **PRICE_SEARCHER**: Utilisateur focalisé sur les recherches de prix (ratio search > 20%)
4. **BALANCED**: Comportement équilibré

---

## 🔍 Observabilité et Tracing

### Jaeger UI

Accédez à l'interface Jaeger pour visualiser les traces distribuées:

```
http://localhost:16686
```

**Fonctionnalités:**
- Visualisation des traces de bout en bout
- Analyse des latences par service
- Détection des goulots d'étranglement
- Corrélation entre requêtes frontend et backend

---

## 🏗️ Architecture

### Vue d'ensemble

```
┌─────────────┐         ┌─────────────┐
│  Frontend   │         │     CLI     │
│   (React)   │         │  (Picocli)  │
└──────┬──────┘         └──────┬──────┘
       │                       │
       │  HTTP REST            │  Direct
       └───────┬───────────────┘
               │
       ┌───────▼────────┐
       │  Controllers   │  ← Spring MVC
       └───────┬────────┘
               │
       ┌───────▼────────┐
       │   Services     │  ← Business Logic + Logging
       └───────┬────────┘
               │
       ┌───────▼────────┐
       │  Repositories  │  ← Spring Data MongoDB
       └───────┬────────┘
               │
       ┌───────▼────────┐
       │  MongoDB Atlas │  ← Cloud Database
       └────────────────┘
```

### Structure du projet

```
logging-project/
├── backend/                      # Application Spring Boot
│   ├── src/main/
│   │   ├── java/.../loggingproject/
│   │   │   ├── LoggingProjectApplication.java
│   │   │   ├── cli/          # CLI commands (Picocli)
│   │   │   ├── controller/   # REST controllers
│   │   │   ├── service/      # Business logic
│   │   │   ├── repository/   # Data access layer
│   │   │   ├── model/        # Domain models
│   │   │   ├── logging/      # Logging infrastructure
│   │   │   └── config/       # Spring configuration
│   │   └── resources/
│   │       ├── application.yml
│   │       └── logback-spring.xml
│   ├── pom.xml
│   └── Dockerfile
├── frontend/                     # React application
├── logging-project-tests/        # Cucumber test suite
├── logs/                         # Generated logs
├── profiles/                     # Generated user profiles
├── docker-compose.yml
├── README.md                     # This file
└── rapport.tex                   # LaTeX report
```

---

## 🧪 Tests Automatisés

### Exécuter les tests Selenium + Cucumber

```bash
cd logging-project-tests

# Installer les dépendances (première fois)
mvn clean install

# Exécuter tous les tests
mvn clean test

# Exécuter uniquement les tests smoke
mvn test -Dcucumber.filter.tags="@smoke"
```

### Voir les rapports de tests

Les rapports sont générés dans:
```
logging-project-tests/target/cucumber-reports/cucumber.html
```

**Ouvrir le rapport:**
```bash
# macOS
open logging-project-tests/target/cucumber-reports/cucumber.html

# Linux
xdg-open logging-project-tests/target/cucumber-reports/cucumber.html
```

---

## 🛠️ Dépannage

### Problème: Les logs ne sont pas écrits dans le fichier

**Solution**: Vérifiez que le volume Docker est correctement monté:

```bash
# Vérifier les volumes montés
docker inspect logging-backend | grep -A 10 "Mounts"

# Recréer les conteneurs
docker compose down
docker compose up -d --build
```

### Problème: MongoDB connection refused

**Solutions:**

1. Vérifiez que l'URI MongoDB est correct dans `.env`
2. Vérifiez que votre IP est autorisée dans MongoDB Atlas (Network Access)

### Problème: Port already in use

```bash
# Trouver le processus utilisant le port
lsof -i :8080  # macOS/Linux

# Tuer le processus ou changer le port dans docker-compose.yml
```

### Problème: Frontend ne peut pas contacter le backend

1. Vérifiez que le backend est démarré:
   ```bash
   curl http://localhost:8080/api/users/1/products
   ```

2. Vérifiez la configuration CORS dans `WebConfig.java`

### Logs utiles pour le debugging

```bash
# Backend logs
docker compose logs -f backend

# Tous les services
docker compose logs -f

# OTEL Collector logs
docker compose logs -f otel-collector
```