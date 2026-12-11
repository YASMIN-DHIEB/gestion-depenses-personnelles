export function getLastSixMonths(referenceDate = new Date()) {
  return Array.from({ length: 6 }, (_, index) => {
    const date = new Date(referenceDate.getFullYear(), referenceDate.getMonth() - 5 + index, 1);
    const month = date.getMonth() + 1;
    return {
      key: `${date.getFullYear()}-${String(month).padStart(2, '0')}`,
      year: date.getFullYear(),
      month,
      label: new Intl.DateTimeFormat('fr-TN', { month: 'short' }).format(date).replace('.', ''),
    };
  });
}

export function summarizeCategoryExpenses(operations, categories, month) {
  const amounts = new Map(
    categories.map((category) => [
      category.idCategorie,
      {
        key: `category-${category.idCategorie}`,
        label: category.nom,
        millimes: 0,
      },
    ]),
  );

  for (const operation of operations) {
    if (operation.type !== 'DEPENSE' || operation.date.slice(0, 7) !== month) continue;

    const key = operation.categorieId ?? 'uncategorized';
    let category = amounts.get(key);
    if (!category) {
      category = {
        key: operation.categorieId === null ? 'uncategorized' : `category-${operation.categorieId}`,
        label:
          operation.categorieId === null
            ? 'Sans catégorie'
            : operation.categorieNom || 'Autre catégorie',
        millimes: 0,
      };
      amounts.set(key, category);
    }
    category.millimes += Math.round(operation.montant * 1_000);
  }

  const totalMillimes = [...amounts.values()].reduce(
    (total, category) => total + category.millimes,
    0,
  );
  return [...amounts.values()]
    .map(({ key, label, millimes }) => ({
      key,
      label,
      amount: millimes / 1_000,
      percentage: totalMillimes === 0 ? 0 : Math.round((millimes / totalMillimes) * 10_000) / 100,
    }))
    .sort(
      (left, right) => right.amount - left.amount || left.label.localeCompare(right.label, 'fr'),
    );
}

export function buildBudgetHistory(months, budgets, operations, scope) {
  return months.map((month) => {
    const selectedBudget = budgets.find(
      (budget) =>
        budget.annee === month.year &&
        budget.mois === month.month &&
        (scope === 'general'
          ? budget.categorieId === null
          : `category-${budget.categorieId}` === scope),
    );
    const categoryId = scope === 'general' ? null : Number(scope.slice('category-'.length));
    const monthlyExpenses = operations.filter(
      (operation) =>
        operation.type === 'DEPENSE' &&
        operation.date.slice(0, 7) === month.key &&
        (scope === 'general' || operation.categorieId === categoryId),
    );
    const spent =
      monthlyExpenses.reduce(
        (total, operation) => total + Math.round(operation.montant * 1_000),
        0,
      ) / 1_000;
    const budget = selectedBudget?.montantLimite ?? null;

    return {
      key: month.key,
      label: month.label,
      budget,
      spent,
      difference: budget === null ? null : budget - spent,
      exceeded: budget !== null && spent > budget,
    };
  });
}
