/** Sum TND amounts at millime precision to avoid floating point drift. */
export function sumAmounts(amounts: number[]): number {
  const totalMillimes = amounts.reduce((total, amount) => total + Math.round(amount * 1_000), 0);
  return totalMillimes / 1_000;
}
