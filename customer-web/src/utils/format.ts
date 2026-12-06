export function formatRupiah(amount: number): string {
  return new Intl.NumberFormat('id-ID', {
    style: 'currency',
    currency: 'IDR',
    minimumFractionDigits: 0,
    maximumFractionDigits: 0,
  }).format(amount);
}

export function formatDate(dateString: string): string {
  const date = new Date(dateString);
  return new Intl.DateTimeFormat('id-ID', {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(date);
}

/**
 * Formats a raw table identifier ("1", "07", "Meja 3") consistently as "Meja 1", "Meja 07", "Meja 3".
 */
export function formatTableLabel(raw?: string | null): string {
  if (!raw) return '';
  const trimmed = raw.trim();
  if (!trimmed) return '';
  if (/^meja\b/i.test(trimmed)) {
    return trimmed.replace(/^meja\b/i, 'Meja');
  }
  return `Meja ${trimmed}`;
}

/**
 * Formats short uppercase ticket stub text ("MEJA 01", "MEJA 12").
 */
export function formatTableStub(raw?: string | null): string {
  if (!raw) return '';
  const trimmed = raw.trim().replace(/^meja\s*/i, '');
  if (!trimmed) return '';
  const padded = /^\d$/.test(trimmed) ? `0${trimmed}` : trimmed;
  return `MEJA ${padded.toUpperCase()}`;
}

/**
 * Detects obvious placeholder/test descriptions in live database entries so UI can stay crisp.
 */
export function cleanDishDescription(desc?: string | null): string | null {
  if (!desc) return null;
  const trimmed = desc.trim();
  if (trimmed.length < 6) return null;
  if (/^(tes|test|testing|asdf|todo|placeholder)$/i.test(trimmed)) return null;
  return trimmed;
}
