# Gestionnaire de dépenses personnelles

Le dépôt contient le backend Spring Boot dans [`backend/`](backend/) et le frontend Angular dans [`frontend/`](frontend/).

## Démarrage local

Démarrez MySQL dans XAMPP et créez la base `gestion_depenses`, puis lancez chaque partie dans un terminal séparé, depuis la racine du dépôt.

**Backend**

```powershell
cd backend
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
```

**Frontend**

```powershell
cd frontend
npm install   # première fois seulement
npm start
```

L'interface sera disponible sur <http://localhost:4200> et l'API sur <http://localhost:8081>. Le frontend transmet les appels `/api/**` au backend.

Pour les détails de l'API, de la configuration et des tests, consultez le [README du backend](backend/README.md). Pour le frontend, consultez le [README Angular](frontend/README.md).

Le compte XAMPP `root` sans mot de passe est réservé au développement local. Avant le premier démarrage sur une base MySQL existante, exécutez la migration `backend/src/main/resources/db/manual/20261207_auth_budgets_reports.sql`. La configuration de production requiert des variables d’environnement dédiées; voir le README backend.
