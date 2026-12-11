-- Upgrade existing local databases to preserve TND millimes.
-- Existing values are retained; this only widens decimal scale from 2 to 3.
ALTER TABLE operations
    MODIFY COLUMN montant DECIMAL(12, 3) NOT NULL;

ALTER TABLE rapports_mensuels
    MODIFY COLUMN total_revenus DECIMAL(12, 3) NOT NULL,
    MODIFY COLUMN total_depenses DECIMAL(12, 3) NOT NULL,
    MODIFY COLUMN solde DECIMAL(12, 3) NOT NULL;
