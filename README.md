# Gestionnaire de dépenses personnelles — Backend (phase 1)

API REST Spring Boot organisée en couches, avec persistance JPA/MariaDB. Spring Boot 2.7.18 cible Java 8 ; l’environnement local de validation utilise le JDK 22.

## Prérequis

- JDK 8 ou supérieur compatible avec Spring Boot 2.7
- Maven 3.5+
- MariaDB (XAMPP) ou MySQL

## Configuration et démarrage

Créer la base `gestion_depenses`. Le profil `local` utilise MariaDB sur `127.0.0.1:3306`, avec l'utilisateur `root` et un mot de passe vide par défaut (confirmé sur ce XAMPP). Les variables `DB_URL`, `DB_USERNAME` et `DB_PASSWORD` permettent de remplacer ces valeurs. Depuis ce dossier, lancer `mvn spring-boot:run -Dspring-boot.run.profiles=local`. JPA utilise `ddl-auto=update` dans ce profil ; en production, préférer des migrations versionnées.

Les paramètres communs sont dans `src/main/resources/application.properties`, ceux de MariaDB dans `src/main/resources/application-local.properties` et ceux de H2 dans `src/test/resources/application-test.properties`. `ApiIntegrationTest` active explicitement le profil `test`, indépendant de XAMPP.

## Endpoints

- `POST/GET /api/utilisateurs`, `GET /api/utilisateurs/{id}`
- `POST/GET /api/revenus`, `GET /api/revenus/{id}`
- `POST/GET /api/depenses`, `GET /api/depenses/{id}`
- `POST/GET /api/categories`, `GET /api/categories/{id}`

Les créations de revenu et dépense acceptent un `utilisateurId`; une dépense accepte aussi un `categorieId` facultatif. Le corps de création d’un utilisateur est `{}` car le diagramme UML ne définit aucun autre attribut.

Exemple : `{"montant":1250.00,"date":"2026-11-27","description":"Salaire","utilisateurId":1}`.

Les réponses d’erreur de validation utilisent HTTP 400, les ressources absentes HTTP 404 et les conflits de données HTTP 409.

## Tests

`mvn test` exécute les tests d’intégration sur H2 en mémoire ; aucune instance MariaDB/MySQL n’est nécessaire pour eux.
