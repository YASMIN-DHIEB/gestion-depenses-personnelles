# Gestionnaire de dépenses personnelles — Backend (phase 1)

API REST Spring Boot organisée en couches, avec persistance JPA/MySQL. Spring Boot 2.7.18 cible Java 8 ; l’environnement local de validation utilise le JDK 22.

## Prérequis

- JDK 8 ou supérieur compatible avec Spring Boot 2.7
- Maven 3.5+
- MySQL dans XAMPP

## Configuration et démarrage

Créer la base `gestion_depenses` dans MySQL depuis phpMyAdmin ou le client MySQL. Le profil `local` se connecte au serveur MySQL de XAMPP sur `127.0.0.1:3306`, avec l'utilisateur `root` et un mot de passe vide par défaut. Les variables `DB_URL`, `DB_USERNAME` et `DB_PASSWORD` permettent de remplacer ces valeurs. Depuis ce dossier, lancer `mvn spring-boot:run "-Dspring-boot.run.profiles=local"`. JPA utilise `ddl-auto=update` dans ce profil ; en production, préférer des migrations versionnées.

Au premier démarrage avec le profil `local`, l'application crée deux comptes de démonstration et leurs catégories, revenus, dépenses, budgets mensuels et rapports pour le mois courant et le précédent. Identifiants : `demo.yasmine` ou `demo.sami`; mot de passe : `Demo123!`. Ces données sont réservées au développement local. Le chargement ne s'exécute pas en test ou en production et est ignoré lorsque les deux comptes existent déjà.

Pour vérifier dans phpMyAdmin, sélectionner `gestion_depenses`, puis ouvrir les tables `comptes`, `utilisateurs`, `categories_depense`, `operations`, `budgets_mensuels` et `rapports_mensuels`. La table `operations` contient les revenus et les dépenses; sa colonne `type_operation` distingue les deux (`REVENU`/`DEPENSE`).

Les paramètres communs sont dans `src/main/resources/application.properties`, ceux de MySQL dans `src/main/resources/application-local.properties` et ceux de H2 dans `src/test/resources/application-test.properties`. `ApiIntegrationTest` active explicitement le profil `test`, indépendant de XAMPP. Pour une base locale déjà créée avant la prise en charge des millimes TND, exécuter une seule fois `src/main/resources/db/manual/20261130_expand_tnd_precision.sql`; le changement élargit les colonnes décimales sans convertir ni supprimer les montants existants.

## Endpoints principaux

- Authentification : `GET /api/auth/csrf`, `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me`, `POST /api/auth/logout`
- Profil courant : `GET /api/utilisateurs`
- Revenus et dépenses : `POST/GET /api/revenus`, `GET/PUT/DELETE /api/revenus/{id}` et mêmes routes sous `/api/depenses`
- Catégories personnelles : `POST/GET /api/categories`, `GET/PUT/DELETE /api/categories/{id}`
- Budgets : `GET/POST /api/budgets`, `PUT/DELETE /api/budgets/{id}`
- Rapport mensuel : `PUT /api/rapports/mensuels/2026/11` génère et persiste l’instantané du profil courant

L’inscription crée automatiquement un profil personnel. Les opérations, catégories et budgets sont associés au compte connecté : le client ne transmet jamais `utilisateurId`. Les anciennes catégories sans propriétaire restent visibles comme catégories partagées en lecture seule.

Les principales routes privées comprennent `POST /api/revenus`, `PUT/DELETE /api/revenus/{id}`, leurs équivalents `/api/depenses`, les routes CRUD `/api/categories` et `/api/budgets`, ainsi que `PUT /api/rapports/mensuels/2026/11` pour générer un rapport. Les budgets peuvent être généraux pour un mois ou associés à une catégorie.

L’authentification utilise une session HTTP et un jeton CSRF : appeler d’abord `GET /api/auth/csrf`, puis `POST /api/auth/register` ou `/api/auth/login`. `GET /api/auth/me` retourne le compte connecté et `POST /api/auth/logout` ferme sa session.

Le compte XAMPP MySQL `root` sans mot de passe est réservé au profil local. Pour une base MySQL existante, exécuter une fois `src/main/resources/db/manual/20261207_auth_budgets_reports.sql` avant de démarrer la nouvelle version; cette migration ajoute les tables et le rattachement des catégories tout en conservant les anciennes catégories comme entrées partagées. Pour la production, activer le profil `prod` et fournir `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` et `APP_CORS_ALLOWED_ORIGINS`. La configuration de production exige HTTPS pour le cookie de session, désactive Swagger et utilise `ddl-auto=validate`; préparer le schéma par une migration avant le déploiement. Les opérations existantes liées à des profils sans compte ne sont pas automatiquement attribuées à un nouveau compte.

Les montants sont exprimés en dinars tunisiens (TND) et peuvent contenir jusqu’à trois décimales (millimes). Exemple : `{"montant":1250.000,"date":"2026-11-27","description":"Salaire","utilisateurId":1}`.

Les réponses d’erreur de validation utilisent HTTP 400, les ressources absentes HTTP 404 et les conflits de données HTTP 409.

## Swagger

Après avoir démarré l’application avec `mvn spring-boot:run "-Dspring-boot.run.profiles=local"`, ouvrir <http://localhost:8081/swagger-ui/index.html>.
La spécification OpenAPI est disponible sur <http://localhost:8081/v3/api-docs>.

## Tests

`mvn test` exécute les tests d’intégration sur H2 en mémoire ; aucune instance MySQL n’est nécessaire pour eux.

## Frontend Angular

Le frontend se trouve dans `frontend/` et utilise Angular 21. Il consomme l’API via un proxy de développement : lancez d’abord le backend avec le profil `local`, puis depuis `frontend/` exécutez `npm install` et `npm start`. L’interface sera disponible sur <http://localhost:4200> et les appels `/api/**` seront transmis à `http://localhost:8081`.

L’interface comprend le tableau de bord, l’historique des transactions et la gestion des catégories. Les montants sont formatés en TND, les totaux et le rapport CSV sont filtrés par mois. L’interface prend en charge les opérations de modification/suppression, les catégories personnelles, les budgets mensuels, l’export CSV et l’authentification.
