import assert from 'node:assert/strict';
import test from 'node:test';

await import('@angular/compiler');
const [{ FormBuilder }, { createOperationForm }, { buildMonthlyCsv, filterOperations }] =
  await Promise.all([
    import('@angular/forms'),
    import('../src/app/features/transactions/operation-form.mjs'),
    import('../src/app/features/transactions/transaction-report.mjs'),
  ]);

const operations = [
  {
    idOperation: 1,
    montant: 125.5,
    date: '2026-11-03',
    description: 'Salaire',
    utilisateurId: 7,
    type: 'REVENU',
    categorieId: null,
    categorieNom: null,
  },
  {
    idOperation: 2,
    montant: 40,
    date: '2026-11-04',
    description: '=HYPERLINK("https://example.invalid")',
    utilisateurId: 7,
    type: 'DEPENSE',
    categorieId: 3,
    categorieNom: 'Courses',
  },
  {
    idOperation: 3,
    montant: 20,
    date: '2026-10-04',
    description: 'Transport',
    utilisateurId: 7,
    type: 'DEPENSE',
    categorieId: null,
    categorieNom: null,
  },
];

test('transaction form validation requires valid values and limits precision', () => {
  const form = createOperationForm(new FormBuilder(), '2026-11-07');
  assert.equal(form.valid, false);
  form.setValue({
    montant: 12.345,
    date: '2026-11-07',
    description: '  Courses  ',
    categorieId: null,
  });
  assert.equal(form.valid, true);
  form.controls.montant.setValue(12.3456);
  assert.equal(form.controls.montant.valid, false);
  form.controls.montant.setValue(12);
  form.controls.description.setValue('   ');
  assert.equal(form.controls.description.valid, false);
});

test('transaction filters combine the selected month and type', () => {
  assert.equal(filterOperations(operations, '2026-11', 'TOUTES').length, 2);
  assert.deepEqual(
    filterOperations(operations, '2026-11', 'DEPENSE').map((item) => item.idOperation),
    [2],
  );
  assert.deepEqual(
    filterOperations(operations, '2026-10', 'TOUTES').map((item) => item.idOperation),
    [3],
  );
});

test('monthly CSV uses server totals, escapes quotes and blocks formula injection', () => {
  const csv = buildMonthlyCsv(operations.slice(0, 2), {
    mois: 11,
    annee: 2026,
    totalRevenus: 125.5,
    totalDepenses: 40,
    solde: 85.5,
  });
  assert.equal(csv.startsWith('\uFEFF'), true);
  assert.equal(csv.includes('"Total revenus (TND)";"125.500"'), true);
  assert.equal(csv.includes(`"'=HYPERLINK(""https://example.invalid"")"`), true);
  assert.equal(csv.includes('"2026-11-03";"REVENU";"Salaire"'), true);
});
