export interface ExpenseCategory {
  idCategorie: number;
  nom: string;
  utilisateurId: number | null;
}

export interface CreateCategoryRequest {
  nom: string;
}
