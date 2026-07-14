/** Formats a number as money with thousands separators (currency shown separately). */
export function money(value, currency) {
  const n = Number(value ?? 0);
  const formatted = n.toLocaleString(undefined, {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });
  return currency ? `${currency} ${formatted}` : formatted;
}

export function statusBadgeClass(status) {
  switch (status) {
    case 'CONFIRMED':
    case 'COMPLETED':
    case 'ACTIVE':
      return 'green';
    case 'CANCELLED':
      return 'red';
    case 'DRAFT':
      return 'gray';
    default:
      return 'blue';
  }
}
