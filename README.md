# ChâTop – API back-end

API REST du portail de location ChâTop, développée avec Spring Boot. Elle remplace le serveur simulé par
Mockoon et alimente le front Angular du projet, qui n'est pas modifié.

- Java 21, Spring Boot 4.0, Spring Web, Spring Data JPA, Spring Security
- Authentification par JWT (signature HS256)
- Base de données MySQL 8
- Documentation OpenAPI / Swagger

## Prérequis

- JDK 21 ou plus récent
- Maven 3.9 ou plus récent (ou le wrapper `./mvnw` fourni)
- MySQL 8, ou Docker pour en lancer un
- Pour utiliser l'application complète : le dépôt du front Angular, avec Node.js

## Installation

### 1. Récupérer le projet

```bash
git clone https://github.com/n-ypy/chatop-back.git
cd chatop-back
```

### 2. Configurer les identifiants

Les identifiants de la base et la clé de signature des JWT ne sont jamais écrits dans le code. Ils sont lus depuis
des variables d'environnement, ou depuis un fichier `.env` à la racine du projet (ignoré par git).

```bash
cp .env.example .env
```

Éditez ensuite `.env` :

| Variable | Rôle |
|---|---|
| `MYSQL_DATABASE` | Nom de la base (`chatop_db`) |
| `MYSQL_USER` | Utilisateur MySQL de l'application |
| `MYSQL_PASSWORD` | Mot de passe de cet utilisateur |
| `MYSQL_ROOT_PASSWORD` | Mot de passe root, utilisé uniquement par `docker compose` |
| `JWT_SECRET` | Clé de signature des JWT, 32 caractères minimum (`openssl rand -hex 32`) |
| `MYSQL_HOST`, `MYSQL_PORT` | Facultatifs, `localhost` et `3306` par défaut |

### 3. Créer la base de données

Le schéma est fourni dans [`ressources/sql/script.sql`](ressources/sql/script.sql) : trois tables (`USERS`,
`RENTALS`, `MESSAGES`), leurs clés étrangères et un index unique sur l'e-mail des utilisateurs. Hibernate ne crée
pas les tables, il vérifie seulement qu'elles correspondent aux entités au démarrage.

**Option A : avec Docker (recommandé)**

```bash
docker compose up -d
```

Cette commande démarre MySQL 8.4 sur `127.0.0.1:3306`, crée la base `chatop_db` et l'utilisateur défini dans `.env`
(des droits uniquement sur cette base), puis exécute le script SQL.

**Option B : avec un MySQL déjà installé**

Connectez-vous avec un compte administrateur, puis créez la base et un utilisateur dédié aux droits limités (pas de
compte root pour l'application) :

```sql
CREATE DATABASE chatop_db CHARACTER SET utf8mb4;
CREATE USER 'chatop_user'@'localhost' IDENTIFIED BY 'le-mot-de-passe-du-fichier-env';
GRANT ALL PRIVILEGES ON chatop_db.* TO 'chatop_user'@'localhost';
```

Puis chargez le schéma :

```bash
mysql -u chatop_user -p chatop_db < ressources/sql/script.sql
```

### 4. Lancer l'API

```bash
mvn spring-boot:run
```

L'API écoute sur **http://localhost:3001**, le port que le proxy du front Angular utilise pour Mockoon. Si Mockoon
tourne, arrêtez-le avant.

### 5. Lancer le front

Dans le dépôt du front (https://github.com/n-ypy/Mod-lisez-et-impl-mentez-le-back-end-en-utilisant-du-code-Java-maintenable),
qui n'est pas modifié :

```bash
npm install
npm run start
```

L'application est disponible sur http://localhost:4200. Les appels `/api/**` sont redirigés vers l'API.

## Documentation Swagger

Une fois l'API lancée :

- Interface Swagger UI : **http://localhost:3001/swagger-ui.html**
- Spécification OpenAPI (JSON) : http://localhost:3001/v3/api-docs

Pour essayer les routes protégées dans Swagger UI :

1. Appelez `POST /api/auth/register` ou `POST /api/auth/login` et copiez la valeur de `token` dans la réponse.
2. Cliquez sur **Authorize**, collez le token (sans le préfixe `Bearer`) et validez.

## Routes

Toutes les routes, sauf `register`, `login` et Swagger, exigent l'en-tête `Authorization: Bearer <token>`.
Sans token valide, la réponse est `401`.

| Méthode | URL | Description | Corps de la requête | Codes |
|---|---|---|---|---|
| POST | `/api/auth/register` | Créer un compte, renvoie un token | JSON `name`, `email`, `password` | 200, 400 |
| POST | `/api/auth/login` | Se connecter, renvoie un token | JSON `email`, `password` | 200, 401 |
| GET | `/api/auth/me` | Utilisateur connecté | | 200, 401 |
| GET | `/api/rentals` | Liste des locations | | 200, 401 |
| GET | `/api/rentals/{id}` | Détail d'une location | | 200, 401, 404 |
| POST | `/api/rentals` | Créer une location | multipart `name`, `surface`, `price`, `description`, `picture` (fichier) | 200, 400, 401 |
| PUT | `/api/rentals/{id}` | Modifier une location (propriétaire uniquement) | multipart `name`, `surface`, `price`, `description` | 200, 400, 401, 403, 404 |
| GET | `/api/user/{id}` | Utilisateur par identifiant | | 200, 401, 404 |
| POST | `/api/messages` | Envoyer un message au propriétaire | JSON `rental_id`, `user_id`, `message` | 200, 400, 401, 403, 404 |

Les formats de réponse reprennent ceux de l'environnement Mockoon (propriétés en `snake_case`, dates au format
`yyyy/MM/dd`). Une erreur de validation renvoie `400` et `{}`.

Les codes `400` sur les créations et modifications, `403` et `404` complètent ceux de l'environnement Mockoon, qui
ne définit que `200` et `401` (et `400` pour l'inscription et les messages) :

- `404` : la location ou l'utilisateur demandé n'existe pas ;
- `403` : seul le propriétaire peut modifier une location, et un message ne peut être envoyé qu'au nom de
  l'utilisateur connecté.

## Configuration

Les propriétés se trouvent dans [`application.properties`](src/main/resources/application.properties) :

| Propriété | Valeur par défaut | Rôle |
|---|---|---|
| `server.port` | `3001` | Port de l'API |
| `app.jwt.expiration` | `PT24H` | Durée de validité d'un token |
| `app.storage.directory` | `uploads` | Dossier où sont enregistrées les images |
| `app.storage.public-url` | `http://localhost:3001/uploads` | URL publique des images |
| `spring.servlet.multipart.max-file-size` | `5MB` | Taille maximale d'une image |

Les images sont acceptées au format JPEG, PNG, GIF ou WebP. Elles sont enregistrées sous un nom généré par le
serveur et servies sous `/uploads/**` sans authentification, afin que le front puisse les afficher.

## Tests

```bash
mvn test
```

Les tests n'ont pas besoin de base de données : les services sont testés avec Mockito et les controllers avec
`@WebMvcTest`, en conservant la vraie configuration de sécurité JWT.

## Architecture

```
com.openclassrooms.chatop
├── config        sécurité, JWT, stockage des images, Swagger
├── controller    points d'entrée HTTP
├── dto           objets échangés avec le client (les entités ne sont jamais exposées)
├── entity        entités JPA : User, Rental, Message
├── exception     exceptions métier et gestionnaire d'erreurs global
├── mapper        entité vers DTO
├── repository    interfaces Spring Data JPA
└── service       logique métier
```

## Modèle de données

Le schéma MySQL (`ressources/sql/script.sql`) contient trois tables, chacune représentée par une entité JPA.

| Entité | Table | Champs |
|---|---|---|
| `User` | `USERS` | `id`, `email` (unique), `name`, `password` (haché avec BCrypt), `created_at`, `updated_at` |
| `Rental` | `RENTALS` | `id`, `name`, `surface`, `price`, `picture` (URL), `description`, `owner_id`, `created_at`, `updated_at` |
| `Message` | `MESSAGES` | `id`, `rental_id`, `user_id`, `message`, `created_at`, `updated_at` |

Relations :

- un utilisateur possède plusieurs locations (`RENTALS.owner_id` vers `USERS.id`) ;
- un utilisateur écrit plusieurs messages (`MESSAGES.user_id` vers `USERS.id`) ;
- une location reçoit plusieurs messages (`MESSAGES.rental_id` vers `RENTALS.id`).

Les entités ne sont jamais renvoyées telles quelles par l'API : les controllers échangent des DTO, ce qui évite
d'exposer par exemple le mot de passe haché.

## Sécurité

- Les mots de passe sont hachés avec BCrypt avant d'être enregistrés.
- Les tokens JWT sont signés en HS256 avec la clé `JWT_SECRET` ; le sujet du token est l'e-mail de l'utilisateur.
- Seul le propriétaire d'une location peut la modifier, et un message ne peut être envoyé qu'au nom de
  l'utilisateur connecté (`403` sinon).
- L'application se connecte à MySQL avec un utilisateur limité à la base `chatop_db`, jamais avec le compte root.
