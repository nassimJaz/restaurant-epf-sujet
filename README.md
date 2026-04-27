# Restaurant EPF — Système de Gestion

Application de gestion d'un restaurant : commandes clients, commandes fournisseurs et gestion du stock.

- **Backend** : Java 21 · Spring 6 · JDBC · H2 in-memory · Tomcat embarqué
- **Frontend** : Angular 21 · Vite

---

## Sommaire

1. [Prérequis](#prérequis)
2. [Lancement avec Docker](#lancement-avec-docker)
3. [Lancement manuel](#lancement-manuel)

---

## Prérequis

### Pour Docker

- [Docker](https://docs.docker.com/get-docker/) ≥ 24
- [Docker Compose](https://docs.docker.com/compose/) ≥ 2

### Pour le lancement manuel

- [Java 21](https://adoptium.net/)
- [Maven](https://maven.apache.org/download.cgi) ≥ 3.9
- [Node.js](https://nodejs.org/) ≥ 22 et npm ≥ 11

---

## Lancement avec Docker

La façon la plus simple : un seul `docker compose up` démarre le backend et le frontend ensemble.

```bash
docker compose up -d
```

| Service  | URL                           |
|----------|-------------------------------|
| Frontend | http://localhost:4200         |
| Backend  | http://localhost:8080         |
| Swagger  | http://localhost:8080/swagger |

Pour arrêter et supprimer les conteneurs :

```bash
docker compose down
```

---

## Lancement manuel

### Backend

```bash
# Compiler et tester
mvn clean test

# Créer le jar exécutable
mvn clean package

# Lancer le serveur (port 8080)
java -jar target/restaurant-epf-1.0-SNAPSHOT.jar
```

Le serveur démarre sur **http://localhost:8080**.
La base H2 est initialisée automatiquement (`schema.sql` + `data.sql`).  
La documentation API Swagger est accessible sur **http://localhost:8080/swagger**.


### Frontend

> Le backend doit être démarré avant de lancer le frontend.

```bash
cd frontend

# Installer les dépendances (première fois uniquement)
npm install

# Lancer le serveur de développement (port 4200)
npm start
```

Le frontend démarre sur **http://localhost:4200** et se connecte automatiquement au backend sur `http://localhost:8080`.

Autres commandes :

```bash
npm run build   # Build de production (génère frontend/dist/)
npm test        # Lancer les tests unitaires (Vitest)
```

## Architecture

```
Spring Framework 6 (sans Spring Boot)
├── config/
│   ├── AppConfig        – scan des beans, DataSource H2, JdbcTemplate
│   ├── DatabaseConfig   – TransactionManager, @EnableTransactionManagement
│   └── WebConfig        – MVC, CORS, Jackson, ressources statiques
├── dao/                 – accès données via JdbcTemplate (patron DAO)
├── service/             – logique métier avec @Transactional
├── controller/          – API REST JSON (@RestController)
└── Main                 – démonstration (4 scénarios) + Tomcat embarqué
```


## Qualité du code — Checkstyle

Checkstyle s'exécute automatiquement à chaque `mvn compile` / `mvn test` (phase `validate`) et affiche les violations dans la console sans bloquer le build.

```bash
# Lancer Checkstyle seul et afficher les violations
mvn checkstyle:check

# Générer un rapport HTML dans target/site/checkstyle.html
mvn checkstyle:checkstyle
```

Les règles sont définies dans `checkstyle.xml` à la racine du projet. 
