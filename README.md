# Gestion des Stages Universitaires

## Présentation

**Gestion des Stages Universitaires** est une application web développée avec Spring Boot dans le cadre d'un projet universitaire. Elle a pour objectif de faciliter la gestion et le suivi des stages entre les étudiants, les enseignants encadrants et les entreprises.

L'application permet de structurer les informations relatives aux utilisateurs, aux stages et à leur suivi.

## Technologies utilisées

- **Backend :** Java 21, Spring Boot
- **Persistance :** Spring Data JPA, Hibernate
- **Base de données :** PostgreSQL
- **Base de données de test :** H2
- **Conteneurisation :** Docker, Docker Compose
- **Build et gestion des dépendances :** Maven
- **Sécurité :** Spring Security
- **Interface :** Thymeleaf

## Architecture du projet

Le projet adopte une organisation en couches :

```text
src/
├── main/
│   ├── java/com/universite/stages/
│   │   ├── business/
│   │   │   ├── impl/
│   │   │   └── service/
│   │   ├── config/
│   │   ├── data/
│   │   │   ├── entity/
│   │   │   └── repository/
│   │   └── exception/
│   └── resources/
│       └── application.yaml
└── test/
    └── java/com/universite/stages/
        └── data/repository/
```

### Principales fonctionnalités métier

- Gestion des étudiants.
- Gestion des enseignants et des encadrants.
- Gestion des entreprises.
- Création et suivi des stages.
- Déclaration de l'avancement des stages.
- Gestion des observations.
- Planification des réunions.
- Dépôt et gestion des livrables.

## Configuration et lancement

### Prérequis

- Java 21
- Docker et Docker Compose
- Maven (le projet inclut Maven Wrapper)

### 1. Cloner le projet

```bash
git clone <URL_DU_DEPOT>
cd gestion-stages-universite
```

### 2. Lancer l'application avec Docker

```bash
docker compose up -d --build
```

Cette commande construit l'image de l'application et démarre les conteneurs PostgreSQL et Spring Boot.

### 3. Accéder à l'application

- Application : http://localhost:8090
- PostgreSQL : localhost:5433

La configuration Docker utilise les variables d'environnement suivantes :

| Variable | Valeur par défaut |
|---|---|
| DB_URL | jdbc:postgresql://db:5432/stages_db |
| DB_USERNAME | postgres |
| DB_PASSWORD | postgres |
| SPRING_PROFILES_ACTIVE | dev |

Le profil `dev` active l'initialisation des données de démonstration.

### 4. Arrêter les conteneurs

```bash
docker compose down
```

Cette commande arrête les conteneurs sans supprimer le volume de données PostgreSQL.

## Exécution des tests

Sous Windows (CMD) :

```cmd
.\mvnw.cmd clean test
```

Sous Linux :

```bash
./mvnw clean test
```

Les tests utilisent le profil `test` et une base de données H2 en mémoire.

## Gestion des branches

Le développement est organisé autour de branches individuelles afin de faciliter le travail collaboratif.

Branche de développement personnelle : `rihem`

## Auteurs

Projet universitaire réalisé dans le cadre du cursus Génie Logiciel et Informatique Décisionnelle.

Institut International de Technologie (IIT) – Sfax.