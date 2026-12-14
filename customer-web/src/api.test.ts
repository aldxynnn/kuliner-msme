import { describe, expect, it } from 'vitest';
import { BACKEND_URL, getImageUrl } from './api';
import { isDrinkProduct, isExtraProduct } from './hooks/useOrderFlow';
import { Product } from './types';

function makeProduct(overrides: Partial<Product>): Product {
  return {
    id: 'p-1',
    categoryId: 'c-1',
    name: 'Ayam Goreng Lengkuas',
    price: 25000,
    isAvailable: true,
    ...overrides,
  };
}

describe('customer-web API URL & menu classification helpers', () => {
  it('resolves absolute Cloudinary URLs and relative /uploads paths', () => {
    expect(getImageUrl(null)).toBe('');
    expect(getImageUrl('')).toBe('');
    expect(getImageUrl('https://res.cloudinary.com/demo/ayam.jpg')).toBe(
      'https://res.cloudinary.com/demo/ayam.jpg',
    );
    expect(getImageUrl('/uploads/menu.jpg')).toBe(`${BACKEND_URL}/uploads/menu.jpg`);
    expect(getImageUrl('uploads/menu.jpg')).toBe(`${BACKEND_URL}/uploads/menu.jpg`);
  });

  it('classifies drinks and extra side dishes cleanly', () => {
    expect(
      isDrinkProduct(
        makeProduct({ name: 'Es Teh Manis', category: { id: 'c2', name: 'Minuman' } }),
      ),
    ).toBe(true);
    expect(isDrinkProduct(makeProduct({ name: 'Kopi Hitam' }))).toBe(true);
    expect(
      isDrinkProduct(
        makeProduct({ name: 'Ayam Goreng Lengkuas', category: { id: 'c1', name: 'Makanan' } }),
      ),
    ).toBe(false);

    expect(
      isExtraProduct(
        makeProduct({ name: 'Tempe Mendoan', category: { id: 'c3', name: 'Tambahan' } }),
      ),
    ).toBe(true);
    expect(
      isExtraProduct(
        makeProduct({ name: 'Nasi Putih', category: { id: 'c1', name: 'Makanan' } }),
      ),
    ).toBe(false);
  });
});
