import { useState, useEffect, useCallback, useMemo } from 'react';
import { Category, Product, CartItem, OrderType, Order, PaymentMethod } from '../types';
import { fetchCategories, fetchProducts, createOrder, trackOrder } from '../api';

const ACTIVE_ORDER_STORAGE_KEY = 'kuliner_active_order_number';
const CART_STORAGE_KEY = 'aroma_customer_nota_v2';

function buildDevMockOrder(mode: string): Order {
  const now = new Date().toISOString();
  const baseDetails = [
    {
      id: 'demo-d1',
      productId: 'demo-p1',
      productName: 'Nasi + Ayam Goreng Lengkuas + Sambal + Lalapan',
      price: 25000,
      quantity: 2,
      notes: 'Sambal dipisah, bagian paha',
      subtotal: 50000,
    },
    {
      id: 'demo-d2',
      productId: 'demo-p2',
      productName: 'Es Teh Manis',
      price: 6000,
      quantity: 2,
      notes: 'Es sedikit',
      subtotal: 12000,
    },
  ];

  if (mode === 'cash') {
    return {
      id: 'demo-cash',
      orderNumber: 'ORD-20261206-014',
      customerName: 'Budi Santoso',
      orderType: 'DINE_IN',
      table: { id: 't-1', tableNumber: '1', qrCode: 'MEJA-1', isAvailable: true },
      paymentMethod: 'CASH',
      paymentStatus: 'PENDING',
      orderStatus: 'MENUNGGU_PEMBAYARAN',
      subtotal: 62000,
      total: 62000,
      createdAt: now,
      orderDetails: baseDetails,
    };
  }

  if (mode === 'cooking') {
    return {
      id: 'demo-cook',
      orderNumber: 'ORD-20261206-015',
      customerName: 'Siti Rahma',
      orderType: 'DINE_IN',
      table: { id: 't-7', tableNumber: '7', qrCode: 'MEJA-7', isAvailable: true },
      paymentMethod: 'QRIS',
      paymentStatus: 'PAID',
      orderStatus: 'DIPROSES',
      subtotal: 62000,
      total: 62000,
      createdAt: now,
      orderDetails: baseDetails,
    };
  }

  return {
    id: 'demo-qris',
    orderNumber: 'ORD-20261206-012',
    customerName: 'Andi Pratama',
    orderType: 'DINE_IN',
    table: { id: 't-1', tableNumber: '1', qrCode: 'MEJA-1', isAvailable: true },
    paymentMethod: 'QRIS',
    paymentStatus: 'PENDING',
    orderStatus: 'MENUNGGU_PEMBAYARAN',
    subtotal: 62000,
    total: 62000,
    createdAt: now,
    orderDetails: baseDetails,
  };
}

export interface CategorySectionGroup {
  category: Category;
  products: Product[];
}

export function isDrinkProduct(product: Product): boolean {
  const cat = (product.category?.name || '').toLowerCase();
  return (
    cat.includes('minum') ||
    /^(es |teh |kopi |air |jeruk |lemon |jus )/i.test(product.name)
  );
}

export function isExtraProduct(product: Product): boolean {
  const cat = (product.category?.name || '').toLowerCase();
  return (
    cat.includes('tambahan') ||
    cat.includes('pelengkap') ||
    cat.includes('camilan') ||
    cat.includes('lauk')
  );
}

export function useMenu() {
  const [categories, setCategories] = useState<Category[]>([]);
  const [allProducts, setAllProducts] = useState<Product[]>([]);
  const [searchResults, setSearchResults] = useState<Product[] | null>(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [isLoading, setIsLoading] = useState(true);
  const [isSearching, setIsSearching] = useState(false);
  const [loadError, setLoadError] = useState<string | null>(null);

  const loadInitial = useCallback(() => {
    let active = true;
    setIsLoading(true);
    setLoadError(null);

    Promise.all([fetchCategories(), fetchProducts()])
      .then(([cats, prods]) => {
        if (!active) return;
        setCategories(cats);
        setAllProducts(prods);
      })
      .catch((err) => {
        if (!active) return;
        console.error(err);
        setLoadError('Tidak dapat memuat daftar menu. Pastikan koneksi internet lancar.');
      })
      .finally(() => {
        if (active) setIsLoading(false);
      });

    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    return loadInitial();
  }, [loadInitial]);

  // Debounced search hitting existing GET /products?search= contract
  useEffect(() => {
    const trimmed = searchQuery.trim();
    if (!trimmed) {
      setSearchResults(null);
      setIsSearching(false);
      return;
    }

    let active = true;
    setIsSearching(true);

    const timer = setTimeout(() => {
      fetchProducts(undefined, trimmed)
        .then((data) => {
          if (active) setSearchResults(data);
        })
        .catch((err) => {
          console.error(err);
          if (active) {
            const q = trimmed.toLowerCase();
            setSearchResults(
              allProducts.filter(
                (p) =>
                  p.name.toLowerCase().includes(q) ||
                  (p.description || '').toLowerCase().includes(q)
              )
            );
          }
        })
        .finally(() => {
          if (active) setIsSearching(false);
        });
    }, 240);

    return () => {
      active = false;
      clearTimeout(timer);
    };
  }, [searchQuery, allProducts]);

  // Up to 3 signature hero dishes (prefer available non-drink dishes with photos first)
  const featuredProducts = useMemo(() => {
    if (allProducts.length === 0) return [];
    const availableWithPhoto = allProducts.filter((p) => p.isAvailable && Boolean(p.image));
    const foodWithPhoto = availableWithPhoto.filter((p) => !isDrinkProduct(p));
    const pool =
      foodWithPhoto.length > 0
        ? foodWithPhoto
        : availableWithPhoto.length > 0
        ? availableWithPhoto
        : allProducts.filter((p) => p.isAvailable);
    return (pool.length > 0 ? pool : allProducts).slice(0, 3);
  }, [allProducts]);

  const heroFeaturedProduct = featuredProducts[0] || null;

  // Group loaded products into ordered category sections for scroll-spy
  const sections: CategorySectionGroup[] = useMemo(() => {
    const byCat = new Map<string, Product[]>();
    for (const prod of allProducts) {
      const list = byCat.get(prod.categoryId) || [];
      list.push(prod);
      byCat.set(prod.categoryId, list);
    }

    const ordered: CategorySectionGroup[] = [];
    for (const cat of categories) {
      const list = byCat.get(cat.id) || [];
      if (list.length > 0) {
        ordered.push({ category: cat, products: list });
        byCat.delete(cat.id);
      }
    }

    byCat.forEach((list, catId) => {
      if (list.length > 0) {
        ordered.push({
          category: { id: catId, name: list[0].category?.name || 'Lainnya' },
          products: list,
        });
      }
    });

    return ordered;
  }, [categories, allProducts]);

  return {
    categories,
    allProducts,
    sections,
    searchResults,
    searchQuery,
    setSearchQuery,
    isLoading,
    isSearching,
    loadError,
    featuredProducts,
    heroFeaturedProduct,
    reload: loadInitial,
  };
}

export function useNota() {
  const [cartItems, setCartItems] = useState<CartItem[]>(() => {
    try {
      const saved = sessionStorage.getItem(CART_STORAGE_KEY);
      if (saved) {
        const parsed = JSON.parse(saved);
        if (Array.isArray(parsed)) return parsed;
      }
    } catch {
      // ignore storage errors
    }
    return [];
  });
  const [pulseCount, setPulseCount] = useState(0);

  useEffect(() => {
    try {
      sessionStorage.setItem(CART_STORAGE_KEY, JSON.stringify(cartItems));
    } catch {
      // ignore storage errors
    }
  }, [cartItems]);

  const addToCart = useCallback((product: Product, quantity: number, notes: string) => {
    setCartItems((prev) => {
      const existingIndex = prev.findIndex((item) => item.product.id === product.id);
      if (existingIndex > -1) {
        const updated = [...prev];
        updated[existingIndex] = {
          ...updated[existingIndex],
          quantity: updated[existingIndex].quantity + quantity,
          notes: notes || updated[existingIndex].notes,
        };
        return updated;
      }
      return [...prev, { product, quantity, notes }];
    });
    setPulseCount((c) => c + 1);
  }, []);

  const updateQuantity = useCallback((productId: string, newQuantity: number) => {
    if (newQuantity <= 0) {
      setCartItems((prev) => prev.filter((item) => item.product.id !== productId));
      return;
    }
    setCartItems((prev) =>
      prev.map((item) =>
        item.product.id === productId ? { ...item, quantity: newQuantity } : item
      )
    );
    setPulseCount((c) => c + 1);
  }, []);

  const updateItemNotes = useCallback((productId: string, notes: string) => {
    setCartItems((prev) =>
      prev.map((item) =>
        item.product.id === productId ? { ...item, notes: notes.trim() } : item
      )
    );
  }, []);

  const removeItem = useCallback((productId: string) => {
    setCartItems((prev) => prev.filter((item) => item.product.id !== productId));
  }, []);

  const clearCart = useCallback(() => {
    setCartItems([]);
  }, []);

  const reorderFromOrder = useCallback((order: Order, catalog: Product[]) => {
    const productById = new Map(catalog.map((p) => [p.id, p]));
    let added = 0;
    setCartItems((prev) => {
      const next = [...prev];
      for (const detail of order.orderDetails) {
        const matched = productById.get(detail.productId);
        if (!matched || !matched.isAvailable) continue;
        const idx = next.findIndex((item) => item.product.id === matched.id);
        if (idx > -1) {
          next[idx] = {
            ...next[idx],
            quantity: next[idx].quantity + detail.quantity,
            notes: detail.notes || next[idx].notes,
          };
        } else {
          next.push({
            product: matched,
            quantity: detail.quantity,
            notes: detail.notes || '',
          });
        }
        added += 1;
      }
      return next;
    });
    if (added > 0) {
      setPulseCount((c) => c + 1);
    }
    return added;
  }, []);

  const totalCount = useMemo(
    () => cartItems.reduce((acc, item) => acc + item.quantity, 0),
    [cartItems]
  );

  const totalPrice = useMemo(
    () => cartItems.reduce((acc, item) => acc + item.product.price * item.quantity, 0),
    [cartItems]
  );

  return {
    cartItems,
    totalCount,
    totalPrice,
    pulseCount,
    addToCart,
    updateQuantity,
    updateItemNotes,
    removeItem,
    clearCart,
    reorderFromOrder,
  };
}

export function useOrderContext() {
  const [orderType, setOrderType] = useState<OrderType>('DINE_IN');
  const [tableNumber, setTableNumber] = useState<string | null>(null);
  const [activeOrder, setActiveOrder] = useState<Order | null>(null);
  const [isTrackingModalOpen, setIsTrackingModalOpen] = useState(false);
  const [isDemoOrder, setIsDemoOrder] = useState(false);

  useEffect(() => {
    const urlParams = new URLSearchParams(window.location.search);
    const tableParam = urlParams.get('table');
    if (tableParam) {
      setTableNumber(tableParam);
      setOrderType('DINE_IN');
    }

    if ((import.meta as any).env?.DEV) {
      const demoMode = urlParams.get('demo_order');
      if (demoMode) {
        setActiveOrder(buildDevMockOrder(demoMode));
        setIsDemoOrder(true);
        setIsTrackingModalOpen(true);
        return;
      }
    }

    const savedOrderNumber = localStorage.getItem(ACTIVE_ORDER_STORAGE_KEY);
    if (savedOrderNumber) {
      trackOrder(savedOrderNumber)
        .then((ord) => setActiveOrder(ord))
        .catch(() => localStorage.removeItem(ACTIVE_ORDER_STORAGE_KEY));
    }
  }, []);

  // Poll Active Order Status every 5 seconds
  useEffect(() => {
    if (!activeOrder || isDemoOrder) return;

    const interval = setInterval(() => {
      trackOrder(activeOrder.orderNumber)
        .then((updated) => setActiveOrder(updated))
        .catch(() => {});
    }, 5000);

    return () => clearInterval(interval);
  }, [activeOrder?.orderNumber, isDemoOrder]);

  const submitOrder = useCallback(
    async (
      cartItems: CartItem[],
      customerName: string,
      paymentMethod: PaymentMethod,
      manualTableNumber?: string,
      orderNotes?: string
    ) => {
      const payload = {
        customerName,
        orderType,
        tableNumber: orderType === 'DINE_IN' ? tableNumber || manualTableNumber : undefined,
        paymentMethod,
        notes: orderNotes?.trim() || undefined,
        items: cartItems.map((item) => ({
          productId: item.product.id,
          quantity: item.quantity,
          notes: item.notes,
        })),
      };

      const newOrder = await createOrder(payload);
      setIsDemoOrder(false);
      setActiveOrder(newOrder);
      localStorage.setItem(ACTIVE_ORDER_STORAGE_KEY, newOrder.orderNumber);
      setIsTrackingModalOpen(true);
      return newOrder;
    },
    [orderType, tableNumber]
  );

  const lookupOrder = useCallback(async (orderNumber: string) => {
    const cleaned = orderNumber.trim().toUpperCase();
    if (!cleaned) {
      throw new Error('Masukkan nomor tiket pesanan dulu ya.');
    }
    const found = await trackOrder(cleaned);
    setIsDemoOrder(false);
    setActiveOrder(found);
    localStorage.setItem(ACTIVE_ORDER_STORAGE_KEY, found.orderNumber);
    return found;
  }, []);

  const clearActiveOrder = useCallback(() => {
    setActiveOrder(null);
    setIsDemoOrder(false);
    localStorage.removeItem(ACTIVE_ORDER_STORAGE_KEY);
  }, []);

  return {
    orderType,
    setOrderType,
    tableNumber,
    activeOrder,
    isTrackingModalOpen,
    setIsTrackingModalOpen,
    submitOrder,
    lookupOrder,
    clearActiveOrder,
  };
}
