# Attesta.ma

**Plateforme de gestion électronique de documents (GED) — Architecture microservices**

Attesta.ma est un projet de fin d'études visant à centraliser la gestion des documents professionnels, leur versionnement, leur sécurisation et leur archivage. Le backend repose sur Spring Boot et Spring Cloud, avec une architecture distribuée et une base de données indépendante par service métier.

## Sommaire

- [Fonctionnalités](#fonctionnalités)
- [Architecture](#architecture)
- [Stack technique](#stack-technique)
- [Structure du projet](#structure-du-projet)
- [Installation et démarrage](#installation-et-démarrage)
- [API REST](#api-rest)
- [Sécurité et données](#sécurité-et-données)
- [Tests](#tests)
- [Roadmap](#roadmap)

## Fonctionnalités

| Domaine | Fonctionnalités | État |
|---|---|---|
| Authentification | Inscription, connexion, JWT, rôles | Implémenté |
| Entreprises | Création, consultation, modification, gestion du statut | Implémenté |
| Documents | Métadonnées, recherche, filtrage, consultation | Implémenté |
| Versionnement | Dépôt et téléchargement de fichiers, historique, empreinte SHA-256 | Implémenté |
| Cycle documentaire | Brouillon, finalisation, archivage applicatif | Implémenté |
| Collaboration | Membres d'entreprise et permissions fines | À développer / valider |
| Signature et cachet électroniques | Signature, vérification et cachet d'entreprise | Prévu |
| Partage et notifications | Partage client et suivi | Prévu |
| Intelligence artificielle | OCR et assistant documentaire | Prévu |

Types documentaires : factures, devis, contrats, bons de commande, bons de livraison, reçus, bulletins de paie et autres documents.

## Architecture

### Architecture cible complète

Cette vue présente le périmètre final envisagé, et non uniquement les modules déjà développés. Les frontières des futurs microservices sont des propositions à valider avant leur implémentation.

```mermaid
flowchart TB
    U[Web et mobile - React Native envisagé] --> G[API Gateway]
    G --> A[Auth Service]
    G --> C[Company Service]
    G --> D[Document Service]
    G --> S[Signature Service - prévu]
    G --> H[Sharing Service - prévu]
    G --> N[Notification Service - prévu]
    G --> T[Audit Service - prévu]
    G --> I[AI Service - prévu]
    G --> R[Archive Service - prévu]
    A --> ADB[(Auth DB)]
    C --> CDB[(Company DB)]
    D --> DDB[(Document DB)]
    D --> F[(Stockage documentaire)]
    S --> SDB[(Signature DB)]
    H --> HDB[(Sharing DB)]
    N --> NDB[(Notification DB)]
    T --> TDB[(Audit DB)]
    I --> IDB[(AI DB)]
    R --> RDB[(Archive DB)]
    S --> D
    H --> D
    I --> D
    R --> D
    E[Eureka Discovery Server] -. Découverte .-> G
    classDef future stroke-dasharray: 5 5,stroke:#b7791f
    class S,H,N,T,I,R,SDB,HDB,NDB,TDB,IDB,RDB,U future
```

Les communications restent synchrones via REST, sans Kafka ni RabbitMQ dans le périmètre retenu. Eureka assure la découverte des services. Chaque service métier conserve la maîtrise de ses données. Les noms des futures bases et leurs moteurs seront validés lors de la conception détaillée.

| Service cible | Responsabilités | État |
|---|---|---|
| Auth Service | Identité, JWT, rôles, évolution de la gestion des sessions | Implémenté partiellement |
| Company Service | Entreprises, membres, invitations, permissions par entreprise | Socle implémenté |
| Document Service | Métadonnées, fichiers, versions, recherche et cycle de vie | Socle implémenté |
| Signature Service | Demandes de signature, signatures cryptographiques, cachets, vérification et preuves | Prévu |
| Sharing Service | Partage sécurisé, destinataires, expiration, révocation et suivi | Prévu |
| Notification Service | Notifications applicatives et email, suivi des envois | Prévu |
| Audit Service | Historique des actions, traçabilité et événements de sécurité | Prévu |
| Archive Service | Conservation, politiques de rétention, intégrité et restitution | Prévu |
| AI Service | OCR, extraction de métadonnées, recherche assistée et assistant LLM | Prévu, phase ultérieure |

### Parcours métier cible

```mermaid
flowchart LR
    A[Créer une entreprise] --> B[Inviter les collaborateurs]
    B --> C[Créer un document]
    C --> D[Déposer et versionner]
    D --> E[Finaliser]
    E --> F{Signature requise ?}
    F -->|Oui| G[Signer et vérifier]
    F -->|Non| H[Partager si nécessaire]
    G --> H
    H --> I[Archiver selon la politique]
    I --> J[Consulter et restituer]
```

Le contrôle d'accès et la traçabilité accompagnent toutes les étapes. La signature, le partage et les fonctions IA sont optionnels selon le document et les permissions.

### Acteurs et permissions cibles

| Acteur | Responsabilités envisagées |
|---|---|
| ADMIN | Administration de la plateforme et supervision autorisée |
| COMPANY_ADMIN | Administration de son entreprise, membres et documents |
| EMPLOYEE | Opérations documentaires selon les permissions attribuées |
| CLIENT | Consultation ou signature des documents explicitement partagés |

Un utilisateur pourra appartenir à plusieurs entreprises via des adhésions distinctes ; les permissions seront contrôlées dans le contexte de chaque entreprise. Ce modèle de collaboration est une proposition cible, pas une fonctionnalité actuellement validée.

### Architecture actuelle (implémentation locale)

```mermaid
flowchart TD
    C[Client API / Postman] --> G[API Gateway :8888]
    G --> A[Auth Service :8081]
    G --> E[Company Service :8082]
    G --> D[Document Service :8083]
    E -->|REST / JWT| A
    D -->|REST / JWT| A
    D -->|REST / contrôle entreprise| E
    A --> DB1[(attesta_auth_db)]
    E --> DB2[(attesta_company_db)]
    D --> DB3[(attesta_document_db)]
    D --> S[(Stockage local des fichiers)]
    G -. Découverte .-> R[Eureka :8761]
    A -. Enregistrement .-> R
    E -. Enregistrement .-> R
    D -. Enregistrement .-> R
```

### Responsabilités des services

| Composant | Port local | Responsabilité |
|---|---:|---|
| Discovery Server | 8761 | Registre Eureka et découverte des services |
| API Gateway | 8888 | Point d'entrée et routage des requêtes |
| Auth Service | 8081 | Identité, authentification et rôles |
| Company Service | 8082 | Gestion des entreprises et contrôle d'accès associé |
| Document Service | 8083 | Documents, versions, stockage et cycle de vie |

Les communications interservices sont synchrones via REST. Chaque service métier possède sa propre base ; les identifiants interservices ne constituent pas des clés étrangères entre bases.

### Consultation sécurisée d'un document

```mermaid
sequenceDiagram
    participant C as Client
    participant G as API Gateway
    participant D as Document Service
    participant A as Auth Service
    participant E as Company Service
    participant B as Document DB
    C->>G: GET /api/documents/1 + Bearer JWT
    G->>D: Routage de la requête
    D->>A: GET /api/auth/me
    A-->>D: Identité et rôle
    D->>B: Recherche du document
    B-->>D: Métadonnées et companyId
    D->>E: Vérification de l'accès à l'entreprise
    E-->>D: Entreprise autorisée
    D-->>G: DocumentResponse
    G-->>C: 200 OK
```

Le diagramme représente le chemin nominal ; les erreurs d'authentification, d'autorisation et d'indisponibilité doivent être traitées séparément.

### Cycle de vie documentaire

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> FINALIZED: Au moins une version
    FINALIZED --> ARCHIVED: Archivage
    FINALIZED --> SIGNED: Signature future
    SIGNED --> ARCHIVED: Archivage
    ARCHIVED --> [*]
```

L'état `SIGNED` est prévu dans le modèle ; la signature cryptographique effective reste à implémenter. L'archivage actuel est un changement de statut applicatif, et non une certification d'archivage légal.

### Modèle de données simplifié

```mermaid
erDiagram
    USERS {
        bigint id PK
        string email UK
        string password
        string role
        boolean enabled
    }
    COMPANIES {
        bigint id PK
        bigint owner_id
        string name
        string ice UK
        string status
    }
    DOCUMENTS {
        bigint id PK
        bigint company_id
        bigint created_by
        string reference
        string type
        string status
        int current_version
    }
    DOCUMENT_VERSIONS {
        bigint id PK
        bigint document_id FK
        int version_number
        string file_name
        string file_path
        bigint file_size
        string checksum
    }
    DOCUMENTS ||--o{ DOCUMENT_VERSIONS : versions
```

`owner_id`, `company_id` et `created_by` sont des références logiques interservices. Le couple entreprise/référence documentaire et le couple document/numéro de version sont uniques dans le modèle prévu.

## Stack technique

| Couche | Technologies |
|---|---|
| Langage | Java 17 (JDK 21 possible pour le développement) |
| Backend | Spring Boot, Spring MVC |
| Microservices | Spring Cloud, Eureka, Gateway WebFlux, LoadBalancer, RestClient |
| Persistance | Spring Data JPA, Hibernate, MySQL / MariaDB |
| Sécurité | Spring Security, JWT, BCrypt |
| Build | Maven, Maven Wrapper |
| Validation | Jakarta Bean Validation |
| Tests API | Postman, scripts PowerShell |
| Développement | IntelliJ IDEA, Git, GitHub |

### Technologies envisagées pour les phases suivantes

React Native pour le web et le mobile (à confirmer), stockage objet compatible S3, gestion des certificats et clés de signature, OCR et intégration LLM, Docker, CI/CD et infrastructure cloud. Les fournisseurs, outils et modalités de conformité restent à sélectionner. Aucun de ces composants n'est requis pour démarrer le backend actuel.

## Structure du projet

```text
Attesta.ma/
├── infrastructure/
│   ├── discovery-server/
│   └── api-gateway/
├── services/
│   ├── auth-service/
│   ├── company-service/
│   └── document-service/
├── qa/                      # Scripts de tests partageables
├── storage/                 # Données locales, exclues de Git
├── pom.xml
├── .gitignore
└── README.md
```

Les services métier suivent une organisation en couches : controllers, services, repositories, entities, DTOs, configuration, sécurité et exceptions. Le service documentaire comporte également des composants de stockage et des clients REST.

### Organisation cible proposée

```text
Attesta.ma/
├── infrastructure/
│   ├── discovery-server/
│   └── api-gateway/
├── services/
│   ├── auth-service/
│   ├── company-service/
│   ├── document-service/
│   ├── signature-service/       # Prévu
│   ├── sharing-service/         # Prévu
│   ├── notification-service/    # Prévu
│   ├── audit-service/           # Prévu
│   ├── archive-service/         # Prévu
│   └── ai-service/              # Prévu
├── frontend/                    # Prévu
├── deployment/                  # Prévu
├── qa/
├── storage/                     # Local, hors Git
├── pom.xml
└── README.md
```

## Installation et démarrage

### Prérequis

- JDK compatible avec les fichiers `pom.xml` (cible Java 17).
- Maven ou Maven Wrapper fourni par chaque module.
- Serveur MySQL ou MariaDB local.
- Git et Postman.

### 1. Cloner le repository

```bash
git clone https://github.com/xabde/Attesta.ma.git
cd Attesta.ma
```

Adapter l'URL si le nom du repository diffère. Un accès GitHub autorisé est nécessaire si le dépôt est privé.

### 2. Créer les bases de données

```sql
CREATE DATABASE IF NOT EXISTS attesta_auth_db CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS attesta_company_db CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS attesta_document_db CHARACTER SET utf8mb4;
```

### 3. Configurer l'environnement

Vérifier les fichiers `application.properties` de chaque module. Définir `DB_PASSWORD` selon la configuration locale et `JWT_SECRET` pour le service d'authentification. Utiliser une clé aléatoire Base64 d'au moins 32 octets pour HS256. Ne jamais publier les valeurs réelles.

Exemple de génération sous PowerShell :

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Définir les variables dans les configurations d'exécution IntelliJ si les services sont lancés depuis l'IDE. Configurer également le chemin de stockage local selon les propriétés du service documentaire.

### 4. Démarrer les services

Ordre recommandé : Discovery Server, Auth Service, Company Service, Document Service, API Gateway.

Depuis le dossier de chaque module, dans un terminal distinct :

```powershell
.\mvnw.cmd spring-boot:run
```

Sous Linux/macOS : `./mvnw spring-boot:run`.

Vérifier le registre Eureka à l'adresse `http://localhost:8761`. Les requêtes applicatives passent par `http://localhost:8888`.

## API REST

Exemples d'endpoints utilisés pendant le développement (liste non exhaustive).

| Méthode | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Inscription |
| POST | `/api/auth/login` | Connexion |
| GET | `/api/auth/me` | Utilisateur courant |
| GET | `/api/auth/users/{id}` | Consultation administrative |
| POST | `/api/companies` | Création d'entreprise |
| GET | `/api/companies/me` | Mes entreprises |
| GET | `/api/companies/{id}` | Consultation d'entreprise |
| PUT | `/api/companies/{id}` | Modification d'entreprise |
| GET | `/api/documents/{id}` | Consultation d'un document |
| PATCH | `/api/documents/{id}/status` | Modification du statut |
| GET | `/api/documents/{id}/versions/{version}/download` | Téléchargement d'une version |

### Exemple : authentification

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "email": "user@example.com",
  "password": "<mot-de-passe-de-test>"
}
```

Pour les routes protégées, transmettre `Authorization: Bearer <token>`.

### Exemple : archivage d'un document finalisé

```http
PATCH /api/documents/1/status
Authorization: Bearer <token>
Content-Type: application/json
```

```json
{
  "status": "ARCHIVED"
}
```

## Sécurité et données

- Authentification JWT et mots de passe hachés avec BCrypt.
- Rôles applicatifs : `ADMIN`, `COMPANY_ADMIN`, `EMPLOYEE`, `CLIENT`.
- Vérification de l'accès à l'entreprise avant les opérations documentaires.
- Empreinte SHA-256 des versions pour le contrôle d'intégrité ; elle ne constitue pas une signature électronique.
- Exclusion des secrets, fichiers personnels, données de stockage et résultats de tests sensibles du dépôt Git.

Le système est actuellement destiné au développement local. Le durcissement des accès, la gestion fine des permissions, les sauvegardes, la gestion des transactions concurrentes et la protection du stockage doivent être validés avant toute mise en production.

## Tests

Les tests manuels Postman ont notamment confirmé la connexion, la consultation de documents via Gateway, le téléchargement de versions et l'archivage direct via le service documentaire. Une consultation via Gateway a ensuite confirmé le statut `ARCHIVED`, ainsi que le téléchargement d'une version archivée.

Des erreurs de verrouillage SQL et de routage ont été rencontrées pendant les tests. Leur absence durable reste à vérifier par des tests de non-régression et de concurrence. La réussite de ces scénarios ne constitue pas une validation exhaustive du backend.

Pour compiler un module :

```powershell
.\mvnw.cmd clean compile
```

Pour lancer ses tests Maven, avec les dépendances et configurations nécessaires :

```powershell
.\mvnw.cmd test
```

## Roadmap

- [x] Infrastructure de découverte et routage
- [x] Authentification et gestion des utilisateurs
- [x] Gestion des entreprises
- [x] Gestion documentaire et versionnement
- [x] Finalisation et archivage applicatif
- [ ] Collaboration multi-utilisateurs et permissions granulaires
- [ ] Signature électronique et cachet d'entreprise
- [ ] Traçabilité avancée et audit
- [ ] Partage documentaire et notifications
- [ ] Interface web et mobile
- [ ] OCR et assistant documentaire IA
- [ ] Conteneurisation, CI/CD et déploiement cloud
- [ ] Validation de sécurité, performance et conformité réglementaire

## Exigences transversales et conformité cible

- Isolation des données entre entreprises et contrôle d'accès au niveau des ressources.
- Chiffrement des communications, protection des fichiers et gestion sécurisée des secrets.
- Journalisation des actions sans exposer de tokens ni de contenu confidentiel.
- Sauvegarde, restauration, rétention et contrôle d'intégrité des documents.
- Gestion des erreurs interservices, délais d'attente, concurrence et observabilité.
- Validation des exigences marocaines applicables, notamment protection des données personnelles (loi 09-08) et services de confiance pour les transactions électroniques (loi 43-20), selon les usages retenus.

La conformité juridique, la valeur probante des signatures et l'archivage légal nécessitent une validation spécifique ; le projet ne revendique aucune certification.

## Auteur

**Abderrahim Bajji** — Projet de fin d'études en ingénierie informatique.

GitHub : [xabde](https://github.com/xabde)

## Licence

Projet académique en cours de développement. Aucune licence open source n'est déclarée à ce stade ; la diffusion et la réutilisation restent soumises aux droits applicables.
