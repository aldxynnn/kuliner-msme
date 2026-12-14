import { describe, expect, it } from 'vitest';
import {
  cleanDishDescription,
  formatRupiah,
  formatTableLabel,
  formatTableStub,
} from './format';

describe('customer-web format utilities', () => {
  it('formats IDR currency without decimals', () => {
    const formatted = formatRupiah(25000).replace(/\u00a0/g, ' ');
    expect(formatted).toBe('Rp 25.000');
  });

  it('normalizes table labels and compact ticket stubs', () => {
    expect(formatTableLabel('1')).toBe('Meja 1');
    expect(formatTableLabel('meja 07')).toBe('Meja 07');
    expect(formatTableLabel('  ')).toBe('');

    expect(formatTableStub('1')).toBe('MEJA 01');
    expect(formatTableStub('Meja 12')).toBe('MEJA 12');
    expect(formatTableStub(null)).toBe('');
  });

  it('filters placeholder test descriptions while keeping real dish copy', () => {
    expect(cleanDishDescription('tes')).toBeNull();
    expect(cleanDishDescription('placeholder')).toBeNull();
    expect(cleanDishDescription('abc')).toBeNull();
    expect(cleanDishDescription('  Ayam goreng lengkuas renyah  ')).toBe(
      'Ayam goreng lengkuas renyah',
    );
  });
});
