export interface Budget {
  id: number;
  mois: number;
  annee: number;
  montantLimite: number;
  categorieId: number | null;
  categorieNom: string | null;
}

export interface BudgetRequest {
  mois: number;
  annee: number;
  montantLimite: number;
  categorieId: number | null;
}
