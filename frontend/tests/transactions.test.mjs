import assert from 'node:assert/strict';
import test from 'node:test';

await import('@angular/compiler');
const [
  { FormBuilder },
  { createOperationForm },
  { buildMonthlyCsv, filterOperations },
  { buildBudgetHistory, getLastSixMonths, summarizeCategoryExpenses },
] = await Promise.all([
  import('@angular/forms'),
  import('../src/app/features/transactions/operation-form.mjs'),
  import('../src/app/features/transactions/transaction-report.mjs'),
  import('../src/app/features/dashboard/dashboard-analytics.mjs'),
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

test('category spending uses only expenses in the selected month and includes zero categories', () => {
  const summaries = summarizeCategoryExpenses(
    [
      ...operations,
      {
        idOperation: 4,
        montant: 999,
        date: '2025-11-04',
        description: 'Ancienne dépense',
        utilisateurId: 7,
        type: 'DEPENSE',
        categorieId: 3,
        categorieNom: 'Courses',
      },
    ],
    [
      { idCategorie: 3, nom: 'Courses', utilisateurId: 7 },
      { idCategorie: 4, nom: 'Transport', utilisateurId: 7 },
    ],
    '2026-11',
  );

  assert.deepEqual(summaries, [
    { key: 'category-3', label: 'Courses', amount: 40, percentage: 100 },
    { key: 'category-4', label: 'Transport', amount: 0, percentage: 0 },
  ]);
});

test('category spending handles uncategorized expenses and empty months', () => {
  const uncategorized = summarizeCategoryExpenses(operations, [], '2026-10');
  assert.deepEqual(uncategorized, [
    { key: 'uncategorized', label: 'Sans catégorie', amount: 20, percentage: 100 },
  ]);
  assert.deepEqual(summarizeCategoryExpenses([], [], '2026-12'), []);
});

test('budget history compares matching category or general spending and marks overruns', () => {
  const months = getLastSixMonths(new Date(2026, 10, 15));
  assert.deepEqual(
    months.map((month) => month.key),
    ['2026-06', '2026-07', '2026-08', '2026-09', '2026-10', '2026-11'],
  );
  const budgets = [
    {
      id: 1,
      mois: 11,
      annee: 2026,
      montantLimite: 30,
      categorieId: 3,
      categorieNom: 'Courses',
    },
    {
      id: 2,
      mois: 11,
      annee: 2026,
      montantLimite: 45,
      categorieId: null,
      categorieNom: null,
    },
  ];
  const categoryHistory = buildBudgetHistory(months, budgets, operations, 'category-3');
  const novemberCategory = categoryHistory.at(-1);
  assert.equal(novemberCategory.budget, 30);
  assert.equal(novemberCategory.spent, 40);
  assert.equal(novemberCategory.difference, -10);
  assert.equal(novemberCategory.exceeded, true);

  const generalHistory = buildBudgetHistory(months, budgets, operations, 'general');
  const novemberGeneral = generalHistory.at(-1);
  assert.equal(novemberGeneral.budget, 45);
  assert.equal(novemberGeneral.spent, 40);
  assert.equal(novemberGeneral.difference, 5);
  assert.equal(novemberGeneral.exceeded, false);
});

test('budget history returns zero activity when no budgets or expenses exist', () => {
  const history = buildBudgetHistory(getLastSixMonths(new Date(2026, 10, 15)), [], [], 'general');
  assert.equal(history.length, 6);
  assert.equal(
    history.every((month) => month.budget === null && month.spent === 0),
    true,
  );
  assert.equal(
    history.every((month) => month.difference === null && !month.exceeded),
    true,
  );
});
