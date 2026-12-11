# Clair — Frontend

Interface Angular de gestion des revenus et dépenses personnelles.

Les comptes utilisent une session sécurisée; les opérations, catégories personnelles et budgets sont cloisonnés par profil. Le tableau de bord présente les dépenses par catégorie, filtrables par mois, et compare sur six mois les dépenses au budget général ou à un budget de catégorie. L’application comprend aussi les modifications/suppressions, les budgets mensuels, le rapport mensuel backend et son export CSV. Les montants sont affichés en dinars tunisiens (TND), avec une précision maximale de trois décimales pour les millimes.

## Démarrage local

1. Depuis la racine du dépôt, démarrez le backend sur le profil XAMPP :

   ```powershell
   cd backend
   mvn spring-boot:run "-Dspring-boot.run.profiles=local"
   ```

2. Dans un deuxième terminal, installez les dépendances et démarrez Angular :

   ```powershell
   cd frontend
   npm install
   npm start
   ```

3. Ouvrez <http://localhost:4200>. Le serveur Angular transmet les requêtes `/api/**` au backend sur le port `8081` via `proxy.conf.json`.

À la première ouverture, créez un compte ou connectez-vous. Pour compiler l’interface, exécutez `npm run build`; pour les tests automatisés, `npm test`.

## Organisation

```text
src/app/
├── core/
│   ├── layout/       # Navigation et structure de page
│   ├── models/       # Types de l’API
│   └── services/     # Accès HTTP au backend
├── features/
│   ├── auth/         # Inscription et connexion
│   ├── budgets/      # Limites mensuelles et suivi
│   ├── categories/   # Liste, création et gestion des catégories
│   ├── dashboard/    # Totaux, graphiques et activité récente
│   └── transactions/ # Historique et création de revenus/dépenses
└── shared/
    └── components/  # Composants réutilisables
```

L’application utilise des composants standalone, le chargement différé des pages, des formulaires réactifs, les signals Angular et des styles SCSS sans dépendance UI externe. Les tests Node couvrent la validation du formulaire, les filtres et calculs de dépenses par mois/catégorie, les dépassements de budget et la génération CSV.
