import { Validators } from '@angular/forms';

export function createOperationForm(formBuilder, today) {
  return formBuilder.group({
    montant: [
      null,
      [Validators.required, Validators.min(0.001), Validators.pattern(/^\d+(\.\d{1,3})?$/)],
    ],
    date: [today, Validators.required],
    description: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(500)]],
    categorieId: [null],
  });
}
