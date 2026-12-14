import { BadRequestException, ForbiddenException, NotFoundException } from '@nestjs/common';
import { OrderStatus, OrderType, PaymentMethod, PaymentStatus } from '@prisma/client';
import { OrdersService } from './orders.service';
import { PrismaService } from '../prisma/prisma.service';

describe('OrdersService', () => {
  let service: OrdersService;
  let prisma: {
    table: { findUnique: jest.Mock };
    product: { findMany: jest.Mock };
    order: {
      create: jest.Mock;
      findMany: jest.Mock;
      findUnique: jest.Mock;
      update: jest.Mock;
    };
    payment: { create: jest.Mock };
    $transaction: jest.Mock;
  };

  beforeEach(() => {
    prisma = {
      table: { findUnique: jest.fn() },
      product: { findMany: jest.fn() },
      order: {
        create: jest.fn(),
        findMany: jest.fn(),
        findUnique: jest.fn(),
        update: jest.fn(),
      },
      payment: { create: jest.fn() },
      $transaction: jest.fn(),
    };
    prisma.$transaction.mockImplementation(async (callback) => callback(prisma));
    service = new OrdersService(prisma as unknown as PrismaService);
  });

  it('calculates multi-item order subtotals and total accurately for dine-in orders', async () => {
    prisma.table.findUnique.mockResolvedValue({ id: 'tbl-1', tableNumber: 'Meja 01' });
    prisma.product.findMany.mockResolvedValue([
      { id: 'prod-1', name: 'Ayam Goreng Lengkuas', price: 24000, isAvailable: true },
      { id: 'prod-2', name: 'Es Teh Manis', price: 6000, isAvailable: true },
    ]);
    prisma.order.create.mockImplementation(async ({ data }) => ({
      id: 'ord-1',
      ...data,
      orderDetails: data.orderDetails.create,
      payments: [],
    }));

    const created = await service.createOrder({
      customerName: 'Rina',
      orderType: OrderType.DINE_IN,
      tableNumber: 'Meja 01',
      paymentMethod: PaymentMethod.QRIS,
      items: [
        { productId: 'prod-1', quantity: 2, notes: 'Sambal dipisah' },
        { productId: 'prod-2', quantity: 3 },
      ],
    });

    expect(created.subtotal).toBe(66000);
    expect(created.total).toBe(66000);
    expect(created.tableId).toBe('tbl-1');
    expect(created.paymentStatus).toBe(PaymentStatus.PENDING);
    expect(created.orderStatus).toBe(OrderStatus.MENUNGGU_PEMBAYARAN);
    expect(created.orderDetails).toHaveLength(2);
    expect(created.orderDetails[0].subtotal).toBe(48000);
    expect(created.orderDetails[1].subtotal).toBe(18000);
    expect(prisma.payment.create).not.toHaveBeenCalled();
  });

  it('creates an immediate payment record and queues kitchen ticket when cashier marks order PAID', async () => {
    prisma.product.findMany.mockResolvedValue([
      { id: 'prod-1', name: 'Paket Nasi Ayam', price: 32000, isAvailable: true },
    ]);
    prisma.order.create.mockImplementation(async ({ data }) => ({
      id: 'ord-cashier-1',
      ...data,
      orderDetails: data.orderDetails.create,
      payments: [],
    }));
    prisma.payment.create.mockResolvedValue({ id: 'pay-1' });

    const created = await service.createOrder(
      {
        customerName: 'Walk-in',
        orderType: OrderType.TAKE_AWAY,
        paymentMethod: PaymentMethod.CASH,
        paymentStatus: PaymentStatus.PAID,
        items: [{ productId: 'prod-1', quantity: 2 }],
      },
      'cashier-uid-1',
    );

    expect(created.total).toBe(64000);
    expect(created.paymentStatus).toBe(PaymentStatus.PAID);
    expect(created.orderStatus).toBe(OrderStatus.MENUNGGU_DIPROSES);
    expect(prisma.payment.create).toHaveBeenCalledWith(
      expect.objectContaining({
        data: expect.objectContaining({
          orderId: 'ord-cashier-1',
          amount: 64000,
          paymentMethod: PaymentMethod.CASH,
          status: PaymentStatus.PAID,
          confirmedByUserId: 'cashier-uid-1',
        }),
      }),
    );
  });

  it('rejects empty item lists, missing tables, and unavailable products', async () => {
    await expect(
      service.createOrder({
        orderType: OrderType.TAKE_AWAY,
        paymentMethod: PaymentMethod.CASH,
        items: [],
      }),
    ).rejects.toThrow(BadRequestException);

    await expect(
      service.createOrder({
        orderType: OrderType.DINE_IN,
        paymentMethod: PaymentMethod.QRIS,
        items: [{ productId: 'prod-1', quantity: 1 }],
      }),
    ).rejects.toThrow(BadRequestException);

    prisma.product.findMany.mockResolvedValue([
      { id: 'prod-sold-out', name: 'Tahu Tempe', price: 8000, isAvailable: false },
    ]);
    await expect(
      service.createOrder({
        orderType: OrderType.TAKE_AWAY,
        paymentMethod: PaymentMethod.CASH,
        items: [{ productId: 'prod-sold-out', quantity: 1 }],
      }),
    ).rejects.toThrow(BadRequestException);

    prisma.product.findMany.mockResolvedValue([]);
    await expect(
      service.createOrder({
        orderType: OrderType.TAKE_AWAY,
        paymentMethod: PaymentMethod.CASH,
        items: [{ productId: 'non-existent', quantity: 1 }],
      }),
    ).rejects.toThrow(NotFoundException);
  });

  it('blocks kitchen status transitions for unpaid orders and allows paid orders to progress', async () => {
    prisma.order.findUnique.mockResolvedValueOnce({
      id: 'ord-unpaid',
      paymentStatus: PaymentStatus.PENDING,
      orderStatus: OrderStatus.MENUNGGU_PEMBAYARAN,
    });

    await expect(
      service.updateOrderStatus('ord-unpaid', { orderStatus: OrderStatus.DIPROSES }),
    ).rejects.toThrow(BadRequestException);

    prisma.order.findUnique.mockResolvedValueOnce({
      id: 'ord-paid',
      paymentStatus: PaymentStatus.PAID,
      orderStatus: OrderStatus.MENUNGGU_DIPROSES,
    });
    prisma.order.update.mockResolvedValueOnce({
      id: 'ord-paid',
      paymentStatus: PaymentStatus.PAID,
      orderStatus: OrderStatus.DIPROSES,
    });

    const updated = await service.updateOrderStatus('ord-paid', {
      orderStatus: OrderStatus.DIPROSES,
    });
    expect(updated.orderStatus).toBe(OrderStatus.DIPROSES);
  });

  it('allows cancelling pending orders but blocks cancelling already-paid orders', async () => {
    prisma.order.findUnique.mockResolvedValueOnce({
      id: 'ord-paid',
      paymentStatus: PaymentStatus.PAID,
      orderStatus: OrderStatus.DIPROSES,
    });
    await expect(service.cancelOrder('ord-paid')).rejects.toThrow(BadRequestException);

    prisma.order.findUnique.mockResolvedValueOnce({
      id: 'ord-pending',
      paymentStatus: PaymentStatus.PENDING,
      orderStatus: OrderStatus.MENUNGGU_PEMBAYARAN,
    });
    prisma.order.update.mockResolvedValueOnce({
      id: 'ord-pending',
      paymentStatus: PaymentStatus.CANCELLED,
      orderStatus: OrderStatus.DIBATALKAN,
    });

    const cancelled = await service.cancelOrder('ord-pending');
    expect(cancelled.orderStatus).toBe(OrderStatus.DIBATALKAN);
    expect(cancelled.paymentStatus).toBe(PaymentStatus.CANCELLED);
  });

  it('builds a formatted receipt snapshot with store metadata and line items', async () => {
    const createdAt = new Date('2026-12-06T08:00:00.000Z');
    prisma.order.findUnique.mockResolvedValue({
      id: 'ord-rcpt',
      orderNumber: 'ORD-20261206-1234',
      createdAt,
      customerName: 'Budi',
      orderType: OrderType.DINE_IN,
      table: { tableNumber: 'Meja 03' },
      paymentMethod: PaymentMethod.QRIS,
      paymentStatus: PaymentStatus.PAID,
      total: 30000,
      orderDetails: [
        { productName: 'Ayam Lengkuas', price: 24000, quantity: 1, subtotal: 24000, notes: null },
        { productName: 'Es Teh', price: 6000, quantity: 1, subtotal: 6000, notes: 'Less sugar' },
      ],
    });

    const receipt = await service.getReceipt('ord-rcpt');
    expect(receipt.storeInfo.name).toBe('Ayam Goreng Lengkuas Aroma');
    expect(receipt.tableName).toBe('Meja 03');
    expect(receipt.items).toHaveLength(2);
    expect(receipt.total).toBe(30000);
  });

  it('rejects unauthenticated PAID order creation when confirmedByUserId is omitted', async () => {
    await expect(
      service.createOrder({
        orderType: OrderType.TAKE_AWAY,
        paymentMethod: PaymentMethod.CASH,
        paymentStatus: 'PAID',
        items: [{ productId: 'prod-1', quantity: 1 }],
      } as any),
    ).rejects.toThrow(ForbiddenException);
  });

  it('rejects dine-in orders referencing a non-existent tableId', async () => {
    prisma.table.findUnique.mockResolvedValueOnce(null);

    await expect(
      service.createOrder({
        orderType: OrderType.DINE_IN,
        tableId: 'missing-table-id',
        paymentMethod: PaymentMethod.QRIS,
        items: [{ productId: 'prod-1', quantity: 1 }],
      }),
    ).rejects.toThrow(BadRequestException);
  });

  it('enforces forward-only kitchen state transitions and rejects invalid date filters', async () => {
    prisma.order.findUnique.mockResolvedValueOnce({
      id: 'ord-done',
      paymentStatus: PaymentStatus.PAID,
      orderStatus: OrderStatus.SELESAI,
    });
    await expect(
      service.updateOrderStatus('ord-done', { orderStatus: OrderStatus.DIPROSES }),
    ).rejects.toThrow(BadRequestException);

    prisma.order.findUnique.mockResolvedValueOnce({
      id: 'ord-cooking',
      paymentStatus: PaymentStatus.PAID,
      orderStatus: OrderStatus.DIPROSES,
    });
    await expect(
      service.updateOrderStatus('ord-cooking', { orderStatus: OrderStatus.MENUNGGU_DIPROSES }),
    ).rejects.toThrow(BadRequestException);

    await expect(service.findAll(undefined, undefined, 'not-a-date')).rejects.toThrow(
      BadRequestException,
    );
  });
});
