import { FormBuilder, FormControl, FormGroup } from '@angular/forms';

interface OperationFormControls {
  montant: FormControl<number | null>;
  date: FormControl<string | null>;
  description: FormControl<string | null>;
  categorieId: FormControl<number | null>;
}

export declare function createOperationForm(
  formBuilder: FormBuilder,
  today: string,
): FormGroup<OperationFormControls>;
