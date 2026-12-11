export function filterOperations(operations, month, filter) {
  return operations.filter(
    (operation) =>
      operation.date.startsWith(month) && (filter === 'TOUTES' || operation.type === filter),
  );
}

export function buildMonthlyCsv(operations, report) {
  const rows = [
    ['Rapport mensuel', `${report.annee}-${String(report.mois).padStart(2, '0')}`],
    ['Total revenus (TND)', report.totalRevenus.toFixed(3)],
    ['Total dépenses (TND)', report.totalDepenses.toFixed(3)],
    ['Solde (TND)', report.solde.toFixed(3)],
    [],
    ['Date', 'Type', 'Description', 'Catégorie', 'Montant (TND)'],
    ...operations.map((operation) => [
      operation.date,
      operation.type,
      operation.description,
      operation.categorieNom ?? '',
      operation.montant.toFixed(3),
    ]),
  ];
  return `\uFEFF${rows
    .map((row) =>
      row
        .map((value) => {
          const text = String(value ?? '');
          const safeText = /^[=+\-@]/.test(text.trimStart()) ? `'${text}` : text;
          return `"${safeText.replaceAll('"', '""')}"`;
        })
        .join(';'),
    )
    .join('\r\n')}`;
}
