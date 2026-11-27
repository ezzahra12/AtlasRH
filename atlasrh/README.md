# AtlasRH — API de gestion des ressources humaines

AtlasRH est une API REST de gestion RH développée avec Spring Boot. Elle permet de gérer les
départements, les employés et leur hiérarchie (managers), les contrats de travail, les types de
congés et les demandes de congés avec leur cycle de validation par le manager
(création, acceptation, refus, annulation), ainsi que le suivi des soldes de congés et de
l'ancienneté des employés.

## Sommaire

1. [Technologies utilisées](#technologies-utilisées)
2. [Prérequis](#prérequis)
3. [Installation et configuration de Docker](#installation-et-configuration-de-docker)
4. [Configuration de la base PostgreSQL](#configuration-de-la-base-postgresql)
5. [Démarrage du projet](#démarrage-du-projet)
6. [Endpoints de l'API](#endpoints-de-lapi)
7. [Règles métier (US4, US5, US6)](#règles-métier-us4-us5-us6)
8. [Accès à Swagger](#accès-à-swagger)
9. [Tests](#tests)
10. [Structure du projet](#structure-du-projet)

## Technologies utilisées

| Technologie | Rôle |
|---|---|
| Java 17 | Langage |
| Spring Boot 4.0.8 | Framework (Web MVC, Data JPA, Validation) |
| PostgreSQL 16 | Base de données relationnelle |
| Liquibase | Création et versionnement du schéma de base de données |
| Jakarta Validation (`@Valid`, `@NotBlank`...) | Validation des entrées |
| springdoc-openapi 3.0.3 | Documentation OpenAPI 3 et interface Swagger UI |
| JUnit Jupiter (6.0.3) + Mockito + AssertJ | Tests et assertions |
| MockMvc, Testcontainers (PostgreSQL 16), JaCoCo | Tests HTTP, base jetable et couverture |
| Maven (wrapper `mvnw`) | Build |

## Prérequis

- **Java 17** ou supérieur (`java -version`)
- **Docker** (Docker Desktop sous Windows) avec le daemon démarré
- **Maven** : non nécessaire, le wrapper `mvnw.cmd` / `./mvnw` est fourni

## Installation et configuration de Docker

La base PostgreSQL est fournie par Docker Compose (fichier `compose.yaml` à la racine) :

```yaml
services:
  db:
    image: postgres:16
    container_name: atlasrh-db
    restart: unless-stopped
    environment:
      POSTGRES_DB: atlasrh
      POSTGRES_USER: atlasrh_user
      POSTGRES_PASSWORD: atlasrh123
    ports:
      - "5434:5432"
    volumes:
      - atlasrh_pgdata:/var/lib/postgresql/data

volumes:
  atlasrh_pgdata:
    external: true
    name: 664eea7d127cf2e3fcdad90567fc1a5f0c05c5b59c8c590d6e740ea69bf21ce1
```

Démarrage de la base :

```bash
docker compose up -d
```

Le volume externe `atlasrh_pgdata` persiste les données entre les redémarrages. S'il n'existe pas
encore sur votre machine, créez-le avant le premier lancement :

```bash
docker volume create 664eea7d127cf2e3fcdad90567fc1a5f0c05c5b59c8c590d6e740ea69bf21ce1
```

Vérifications utiles :

```bash
docker ps                          # le conteneur atlasrh-db doit être "Up"
docker logs atlasrh-db             # journal du serveur PostgreSQL
docker exec atlasrh-db pg_isready -U atlasrh_user -d atlasrh
```

## Configuration de la base PostgreSQL

La connexion est configurée dans `src/main/resources/application.yaml` :

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5434/atlasrh
    username: atlasrh_user
    password: atlasrh123
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: validate      # le schéma est géré uniquement par Liquibase
  liquibase:
    change-log: classpath:db/changelog/db.changelog-master.yaml
```

Points importants :

- Le port hôte est **5434** (mappé sur le 5432 interne du conteneur).
- `ddl-auto: validate` : Hibernate ne crée jamais les tables, il vérifie seulement que le schéma
  correspond aux entités.
- Au démarrage de l'application, **Liquibase** applique automatiquement les changesets du
  fichier `db/changelog/db.changelog-master.yaml` (création des tables `department`, `employee`,
  `contract`, `leave_type`, `leave_request`).

## Démarrage du projet

1. Démarrer la base de données (voir section Docker) :

   ```bash
   docker compose up -d
   ```

2. Lancer l'application :

   ```bash
   ./mvnw spring-boot:run          # Linux / macOS
   .\mvnw.cmd spring-boot:run      # Windows (PowerShell)
   ```

L'API est alors disponible sur <http://localhost:8081>.

## Endpoints de l'API

Base : `http://localhost:8081` — corps de requête et réponses en JSON.
Dates au format `yyyy-MM-dd` (ex. `2026-11-09`).

### Départements — `/api/departements`

| Méthode | Chemin | Description |
|---|---|---|
| GET | `/api/departements` | Liste tous les départements |
| POST | `/api/departements` | Crée un département |
| PUT | `/api/departements/{id}` | Modifie un département |
| DELETE | `/api/departements/{id}` | Supprime un département |

Exemple de création :

```bash
curl -X POST http://localhost:8081/api/departements \
  -H "Content-Type: application/json" \
  -d '{"nom": "Informatique", "description": "Développement et infrastructure"}'
```

Réponse :

```json
{
  "id": 1,
  "nom": "Informatique",
  "description": "Développement et infrastructure"
}
```

### Employés — `/api/employes`

| Méthode | Chemin | Description |
|---|---|---|
| GET | `/api/employes` | Liste tous les employés |
| GET | `/api/employes/{id}` | Détail d'un employé |
| POST | `/api/employes` | Crée un employé |
| PUT | `/api/employes/{id}` | Modifie un employé |
| DELETE | `/api/employes/{id}` | Supprime un employé |
| GET | `/api/employes/departement/{departementId}` | Employés d'un département |
| GET | `/api/employes/manager/{managerId}` | Collaborateurs directs d'un manager |
| GET | `/api/employes/{id}/soldes-conges` | Soldes de congés (US6) |
| GET | `/api/employes/{id}/anciennete` | Ancienneté en années et mois (US6) |

Exemple de création :

```bash
curl -X POST http://localhost:8081/api/employes \
  -H "Content-Type: application/json" \
  -d '{
    "matricule": "EMP001",
    "prenom": "Sara",
    "nom": "Amrani",
    "email": "sara.amrani@atlasrh.com",
    "poste": "Développeuse",
    "dateEmbauche": "2024-01-15",
    "departementId": 1,
    "managerId": 7
  }'
```

`departementId` est obligatoire, `managerId` est optionnel (un employé sans manager est
considéré comme un manager). Réponse :

```json
{
  "id": 10,
  "matricule": "EMP001",
  "prenom": "Sara",
  "nom": "Amrani",
  "email": "sara.amrani@atlasrh.com",
  "poste": "Développeuse",
  "dateEmbauche": "2024-01-15",
  "departementId": 1,
  "departementNom": "Informatique",
  "managerId": 7,
  "managerNomComplet": "Karim Haddad"
}
```

Exemples de réponses US6 :

```json
// GET /api/employes/10/soldes-conges
[
  { "typeCongeId": 2, "typeCongeNom": "Congé annuel", "joursParAn": 25, "joursUtilises": 10, "joursRestants": 15, "annee": 2026 }
]

// GET /api/employes/10/anciennete
{ "annees": 2, "mois": 9, "dateEmbauche": "2024-01-15" }
```

### Contrats — `/api/contrats`

| Méthode | Chemin | Description |
|---|---|---|
| GET | `/api/contrats` | Liste tous les contrats |
| GET | `/api/contrats/{id}` | Détail d'un contrat |
| POST | `/api/contrats` | Crée un contrat (type `CDI`, `CDD` ou `STAGE`) |
| GET | `/api/contrats/employe/{employeId}` | Historique des contrats d'un employé (du plus récent au plus ancien) |
| PATCH | `/api/contrats/{id}/terminer` | Termine un contrat (pose la date de fin à aujourd'hui) |

Exemple de création :

```bash
curl -X POST http://localhost:8081/api/contrats \
  -H "Content-Type: application/json" \
  -d '{
    "type": "CDI",
    "dateDebut": "2026-01-05",
    "dateFin": null,
    "salaireBrut": 3000.00,
    "employeId": 10
  }'
```

`dateFin` peut être `null` (contrat en cours). Un contrat déjà terminé ne peut pas être
terminé une seconde fois (erreur `409`).

### Types de congés — `/api/types-conges`

| Méthode | Chemin | Description |
|---|---|---|
| GET | `/api/types-conges` | Liste tous les types de congés |
| GET | `/api/types-conges/{id}` | Détail d'un type de congé |
| POST | `/api/types-conges` | Crée un type de congé (nom unique) |
| PUT | `/api/types-conges/{id}` | Modifie un type de congé |
| DELETE | `/api/types-conges/{id}` | Supprime un type de congé |

Exemple de création :

```bash
curl -X POST http://localhost:8081/api/types-conges \
  -H "Content-Type: application/json" \
  -d '{"nom": "Congé annuel", "joursParAn": 25}'
```

### Demandes de congés — `/api/demandes-conges`

| Méthode | Chemin | Description |
|---|---|---|
| GET | `/api/demandes-conges` | Liste toutes les demandes |
| GET | `/api/demandes-conges/{id}` | Détail d'une demande |
| POST | `/api/demandes-conges` | Crée une demande (employé) |
| GET | `/api/demandes-conges/employe/{employeId}` | Demandes d'un employé |
| GET | `/api/demandes-conges/statut/{status}` | Demandes par statut (`EN_ATTENTE`, `ACCEPTEE`, `REFUSEE`, `ANNULEE`) |
| GET | `/api/demandes-conges/manager/{managerId}/en-attente` | Demandes en attente des collaborateurs d'un manager (US4) |
| PATCH | `/api/demandes-conges/{id}/annuler` | Annule une demande (employé, si `EN_ATTENTE`) |
| PATCH | `/api/demandes-conges/{id}/accepter` | Accepte une demande (manager, US4) |
| PATCH | `/api/demandes-conges/{id}/refuser` | Refuse une demande (manager, US4) |

Exemple de création par un employé :

```bash
curl -X POST http://localhost:8081/api/demandes-conges \
  -H "Content-Type: application/json" \
  -d '{
    "employeId": 10,
    "typeCongeId": 2,
    "dateDebut": "2026-12-21",
    "dateFin": "2026-12-25",
    "reason": "Vacances de fin d'année"
  }'
```

Décision du manager :

```bash
# Accepter (commentaire optionnel)
curl -X PATCH http://localhost:8081/api/demandes-conges/15/accepter \
  -H "Content-Type: application/json" \
  -d '{"managerId": 7, "comment": "Validé, bon week-end"}'

# Refuser (commentaire OBLIGATOIRE)
curl -X PATCH http://localhost:8081/api/demandes-conges/15/refuser \
  -H "Content-Type: application/json" \
  -d '{"managerId": 7, "comment": "Trop de monde cette semaine"}'
```

Réponse d'une demande :

```json
{
  "id": 15,
  "employeId": 10,
  "employeNomComplet": "Sara Amrani",
  "typeCongeId": 2,
  "typeCongeNom": "Congé annuel",
  "dateDebut": "2026-12-21",
  "dateFin": "2026-12-25",
  "nbJoursOuvres": 5,
  "status": "EN_ATTENTE",
  "reason": "Vacances de fin d'année",
  "comment": null
}
```

### Format des erreurs

Toutes les erreurs suivent le même format :

```json
{
  "status": 404,
  "message": "Employé introuvable : 99",
  "erreurs": null
}
```

| Statut HTTP | Cas |
|---|---|
| 400 | Validation d'un champ invalide (`erreurs` contient alors champ → message), dates invalides, chevauchement, solde insuffisant |
| 403 | Un manager autre que celui de l'employé tente de traiter une demande |
| 404 | Ressource introuvable (employé, département, contrat, type de congé, demande) |
| 409 | Doublon (matricule, email, nom de type), contrat déjà terminé, décision sur une demande non `EN_ATTENTE`, employé sans date d'embauche |
| 500 | Erreur interne inattendue (détail dans les logs de l'application) |

## Règles métier (US4, US5, US6)

### US4 — Manager

- Le manager consulte les demandes **en attente** de ses collaborateurs directs :
  `GET /api/demandes-conges/manager/{managerId}/en-attente`.
- **Seul le manager de l'employé** peut accepter ou refuser une demande (sinon `403`).
- Une décision (acceptation ou refus) n'est possible que sur une demande `EN_ATTENTE` (sinon `409`).
- Le **commentaire est obligatoire pour un refus** (sinon `400`), optionnel pour une acceptation.
- L'identité du manager est passée dans le corps de la requête (`managerId`) car le projet
  n'a pas de module d'authentification.

### US5 — Demandes de congés

- La **date de début ne peut pas être dans le passé** et la date de fin ne peut pas précéder
  la date de début.
- Le **nombre de jours ouvrés** (lundi à vendredi, bornes incluses) est calculé et stocké dans
  `nbJoursOuvres`.
- **Chevauchement interdit** : un employé ne peut pas avoir deux demandes `EN_ATTENTE` ou
  `ACCEPTEE` sur des périodes qui se recouvrent (sinon `400`).
- **Solde respecté** : le total des jours ouvrés des demandes `ACCEPTEE` de l'année en cours
  ne doit pas dépasser `joursParAn` du type de congé (sinon `400`).
- L'employé peut **annuler** sa demande tant qu'elle est `EN_ATTENTE` (sinon `409`).
- Cycle de vie d'une demande : `EN_ATTENTE` → `ACCEPTEE` ou `REFUSEE` (décision du manager),
  `EN_ATTENTE` → `ANNULEE` (annulation par l'employé).

### US6 — Solde et ancienneté

- **Solde de congés** : `GET /api/employes/{id}/soldes-conges` retourne, pour chaque type de
  congé, le quota annuel, les jours utilisés (demandes `ACCEPTEE` de l'année en cours) et les
  jours restants. Le calcul est fait à la demande, pas stocké.
- **Ancienneté** : `GET /api/employes/{id}/anciennete` calcule l'ancienneté en années et mois
  complets depuis la date d'embauche. Si l'employé n'a pas de date d'embauche : erreur `409`.

## Accès à Swagger

L'API est documentée automatiquement par springdoc-openapi :

| URL | Contenu |
|---|---|
| <http://localhost:8081/swagger-ui.html> | Interface Swagger UI (test interactif des endpoints) |
| <http://localhost:8081/v3/api-docs> | Description OpenAPI 3 au format JSON |
| <http://localhost:8081/v3/api-docs.yaml> | Description OpenAPI 3 au format YAML |

Le titre et la description visibles dans Swagger sont configurés dans
`com.atlasrh.config.SwaggerConfig`.

## Tests

La suite combine les tests unitaires des services (Mockito), les tests des mappers et du calcul
des jours ouvrés, les tests des cinq contrôleurs (`@WebMvcTest` et MockMvc, services simulés),
les tests des repositories (`@DataJpaTest`) et les parcours HTTP complets (`@SpringBootTest`
et MockMvc, services et repositories réels).

Le moteur JUnit Jupiter 6.0.3 est celui géré par Spring Boot 4.0.8 et fonctionne sur Java 17.
JUnit Jupiter 5.14.3 n'est pas compatible avec l'extension Spring Test de cette version.

Démarrer Docker, puis lancer depuis la racine du projet :

```bash
mvn test          # toute la suite, intégrations incluses
mvn clean verify  # toute la suite et rapports JaCoCo
```

Remplacer `mvn` par `./mvnw` (Linux/macOS) ou `.\mvnw.cmd` (Windows) si Maven n'est pas installé.
Le rapport HTML est `target/site/jacoco/index.html`. Le rapport XML utilisé par SonarQube
est `target/site/jacoco/jacoco.xml` ; les détails par classe sont aussi disponibles en CSV.

Résultats mesurés avec `mvn clean verify` (Java 17) : **149 tests réussis**, aucun échec,
aucune erreur, aucun test ignoré. JaCoCo : **94,70 % des lignes** (768/811), **94,22 % des
instructions** (2 526/2 681) et **82,81 % des branches** (106/128). Les classes les moins
couvertes en lignes sont `AtlasrhApplication` (33,33 %, méthode `main` non exécutée),
`Departement` (68,75 %), `EmployeService` (82,26 %) et `LeaveRequestService` (84,96 %).

### Intégration et isolation PostgreSQL

```bash
mvn "-Dtest=AtlasRhIntegrationTest,AtlasRhRepositoryTest,AtlasrhApplicationTests" test
```

Le profil `test` utilise `@ServiceConnection` pour connecter Spring et Liquibase à un conteneur
PostgreSQL 16 par contexte : base `atlasrh_test`, port hôte dynamique et aucun montage du volume
de développement. Sans conteneur, la suite échoue au démarrage : l'URL de secours du profil est
invalide. Il n'est pas nécessaire de lancer `docker compose up`. `@DataJpaTest` annule ses
transactions ; les tests HTTP vérifient les écritures validées en SQL puis nettoient leurs données.

### Écarts constatés par rapport au brief V2

- Les créations renvoient actuellement `200 OK`, et non `201 Created`.
- L'unicité d'un contrat en cours par employé n'est contrôlée ni par le service ni par le schéma.
- La suppression d'un département occupé est refusée par la clé étrangère PostgreSQL ; l'API
  renvoie `500`. Le test vérifie la cause et la conservation du département et de ses employés.

### SonarQube local

1. Démarrer une instance locale (par exemple `docker run --rm --name atlasrh-sonar -p 127.0.0.1:9000:9000 sonarqube:community` pour une instance de démonstration).
2. Ouvrir <http://localhost:9000>, créer un projet de clé `atlasrh` et générer un jeton d'analyse. Charger ce jeton dans la variable d'environnement `SONAR_TOKEN` hors du dépôt.
3. Exécuter cette commande depuis la racine (le scanner importe le XML JaCoCo produit par `verify`) :

```bash
mvn clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:5.3.0.6276:sonar "-Dsonar.host.url=http://localhost:9000" "-Dsonar.projectKey=atlasrh" "-Dsonar.qualitygate.wait=true"
```

Consulter **Issues** et **Quality Gate** dans le tableau de bord pour vérifier la fiabilité,
la sécurité, la maintenabilité et la couverture. L'instance locale était indisponible lors
de la vérification : aucune analyse ni validation du Quality Gate n'a été obtenue.

## Structure du projet

```
src/main/java/com/atlasrh/
├── AtlasrhApplication.java    # Point d'entrée Spring Boot
├── config/                     # SwaggerConfig (titre, description OpenAPI)
├── controller/                 # 5 controllers REST (départements, employés, contrats,
│                               #   types de congés, demandes de congés)
├── dto/                        # DTOs de requête et de réponse
├── exception/                  # Exceptions métier + GlobalExceptionHandler
├── mapper/                     # Mappers entités <-> DTOs
├── model/                      # Entités JPA (Employe, Departement, Contrat,
│                               #   LeaveType, LeaveRequest)
├── repository/                # Spring Data JPA
├── service/                    # Logique métier
└── util/                       # JoursOuvresUtil (jours ouvrés lundi-vendredi)

src/main/resources/
├── application.yaml            # Configuration (datasource, port 8081, springdoc)
└── db/changelog/               # Changesets Liquibase (schéma de la base)

src/test/java/com/atlasrh/      # Tests unitaires, MockMvc, JPA et intégration
compose.yaml                     # Conteneur PostgreSQL 16 (port hôte 5434)
pom.xml                          # Dépendances Maven
```
![img.png](img.png)
