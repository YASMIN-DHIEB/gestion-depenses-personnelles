CREATE TABLE IF NOT EXISTS comptes (
    id INT NOT NULL AUTO_INCREMENT,
    nom_utilisateur VARCHAR(50) NOT NULL,
    mot_de_passe_hash VARCHAR(100) NOT NULL,
    id_utilisateur INT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_comptes_nom_utilisateur (nom_utilisateur),
    UNIQUE KEY uk_comptes_utilisateur (id_utilisateur),
    CONSTRAINT fk_comptes_utilisateur
        FOREIGN KEY (id_utilisateur) REFERENCES utilisateurs (id_utilisateur)
);

SET @category_owner_column_exists = (
    SELECT COUNT(*) FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'categories_depense'
      AND column_name = 'id_utilisateur'
);
SET @category_owner_sql = IF(
    @category_owner_column_exists = 0,
    'ALTER TABLE categories_depense ADD COLUMN id_utilisateur INT NULL',
    'SELECT 1'
);
PREPARE category_owner_statement FROM @category_owner_sql;
EXECUTE category_owner_statement;
DEALLOCATE PREPARE category_owner_statement;

SET @legacy_category_index = (
    SELECT s.index_name
    FROM information_schema.statistics s
    WHERE s.table_schema = DATABASE()
      AND s.table_name = 'categories_depense'
      AND s.column_name = 'nom'
      AND s.non_unique = 0
      AND s.index_name <> 'PRIMARY'
      AND (
          SELECT COUNT(*)
          FROM information_schema.statistics s2
          WHERE s2.table_schema = s.table_schema
            AND s2.table_name = s.table_name
            AND s2.index_name = s.index_name
      ) = 1
    LIMIT 1
);
SET @drop_category_index_sql = IF(
    @legacy_category_index IS NULL,
    'SELECT 1',
    CONCAT('ALTER TABLE categories_depense DROP INDEX `', @legacy_category_index, '`')
);
PREPARE drop_category_index_statement FROM @drop_category_index_sql;
EXECUTE drop_category_index_statement;
DEALLOCATE PREPARE drop_category_index_statement;

SET @category_owner_index_exists = (
    SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = 'categories_depense'
      AND index_name = 'uk_categories_owner_name'
);
SET @category_owner_index_sql = IF(
    @category_owner_index_exists = 0,
    'ALTER TABLE categories_depense ADD UNIQUE KEY uk_categories_owner_name (id_utilisateur, nom)',
    'SELECT 1'
);
PREPARE category_owner_index_statement FROM @category_owner_index_sql;
EXECUTE category_owner_index_statement;
DEALLOCATE PREPARE category_owner_index_statement;

SET @category_owner_fk_exists = (
    SELECT COUNT(*) FROM information_schema.table_constraints
    WHERE constraint_schema = DATABASE()
      AND table_name = 'categories_depense'
      AND constraint_name = 'fk_categories_utilisateur'
);
SET @category_owner_fk_sql = IF(
    @category_owner_fk_exists = 0,
    'ALTER TABLE categories_depense ADD CONSTRAINT fk_categories_utilisateur FOREIGN KEY (id_utilisateur) REFERENCES utilisateurs (id_utilisateur)',
    'SELECT 1'
);
PREPARE category_owner_fk_statement FROM @category_owner_fk_sql;
EXECUTE category_owner_fk_statement;
DEALLOCATE PREPARE category_owner_fk_statement;

CREATE TABLE IF NOT EXISTS budgets_mensuels (
    id INT NOT NULL AUTO_INCREMENT,
    mois INT NOT NULL,
    annee INT NOT NULL,
    montant_limite DECIMAL(12, 3) NOT NULL,
    id_utilisateur INT NOT NULL,
    id_categorie INT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_budget_user_month_category (id_utilisateur, annee, mois, id_categorie),
    CONSTRAINT fk_budgets_utilisateur
        FOREIGN KEY (id_utilisateur) REFERENCES utilisateurs (id_utilisateur),
    CONSTRAINT fk_budgets_categorie
        FOREIGN KEY (id_categorie) REFERENCES categories_depense (id_categorie)
);

CREATE TABLE IF NOT EXISTS rapports_mensuels (
    id INT NOT NULL AUTO_INCREMENT,
    mois INT NOT NULL,
    annee INT NOT NULL,
    total_revenus DECIMAL(12, 3) NOT NULL,
    total_depenses DECIMAL(12, 3) NOT NULL,
    solde DECIMAL(12, 3) NOT NULL,
    id_utilisateur INT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_rapport_user_month (id_utilisateur, mois, annee),
    CONSTRAINT fk_rapports_utilisateur
        FOREIGN KEY (id_utilisateur) REFERENCES utilisateurs (id_utilisateur)
);
