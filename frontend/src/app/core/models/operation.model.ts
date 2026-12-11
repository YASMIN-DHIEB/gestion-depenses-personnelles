export type OperationType = 'REVENU' | 'DEPENSE';

export interface Operation {
  idOperation: number;
  montant: number;
  date: string;
  description: string;
  utilisateurId: number;
  type: OperationType;
  categorieId: number | null;
  categorieNom: string | null;
}

export interface OperationRequest {
  montant: number;
  date: string;
  description: string;
  categorieId?: number | null;
}
