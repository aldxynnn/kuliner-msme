import { BadRequestException, NotFoundException } from '@nestjs/common';
import { OrderStatus, PaymentMethod, PaymentStatus } from '@prisma/client';
import { PaymentsService } from './payments.service';
import { PrismaService } from '../prisma/prisma.service';

describe('PaymentsService', () => {
  let service: PaymentsService;
  let prisma: {
    order: { findUnique: jest.Mock; update: jest.Mock; updateMany: jest.Mock; findMany: jest.Mock };
    payment: { create: jest.Mock; findMany: jest.Mock };
    $transaction: jest.Mock;
  };

  beforeEach(() => {
    prisma = {
      order: { findUnique: jest.fn(), update: jest.fn(), updateMany: jest.fn(), findMany: jest.fn() },
      payment: { create: jest.fn(), findMany: jest.fn() },
      $transaction: jest.fn(),
    };
    prisma.$transaction.mockImplementation(async (callback) => callback(prisma));
    service = new PaymentsService(prisma as unknown as PrismaService);
  });

  it('confirms pending payment atomically and moves order to kitchen queue', async () => {
    prisma.order.updateMany.mockResolvedValue({ count: 1 });
    prisma.order.findUnique.mockResolvedValue({
      id: 'ord-1',
      total: 45000,
      paymentMethod: PaymentMethod.QRIS,
      paymentStatus: PaymentStatus.PENDING,
      orderStatus: OrderStatus.MENUNGGU_PEMBAYARAN,
      payments: [],
    });
    prisma.payment.create.mockResolvedValue({
      id: 'pay-1',
      orderId: 'ord-1',
      amount: 45000,
      paymentMethod: PaymentMethod.QRIS,
      status: PaymentStatus.PAID,
      confirmedByUserId: 'cashier-1',
    });
    prisma.order.update.mockResolvedValue({
      id: 'ord-1',
      paymentStatus: PaymentStatus.PAID,
      orderStatus: OrderStatus.MENUNGGU_DIPROSES,
    });

    const result = await service.confirmPayment({ orderId: 'ord-1' }, 'cashier-1');

    expect(result.payment.status).toBe(PaymentStatus.PAID);
    expect(result.order.paymentStatus).toBe(PaymentStatus.PAID);
    expect(result.order.orderStatus).toBe(OrderStatus.MENUNGGU_DIPROSES);
    expect(prisma.$transaction).toHaveBeenCalledTimes(1);
    expect(prisma.order.updateMany).toHaveBeenCalledWith(
      expect.objectContaining({
        where: {
          id: 'ord-1',
          paymentStatus: PaymentStatus.PENDING,
          orderStatus: { not: OrderStatus.DIBATALKAN },
        },
        data: { paymentStatus: PaymentStatus.PAID },
      }),
    );
    expect(prisma.order.update).toHaveBeenCalledWith(
      expect.objectContaining({
        where: { id: 'ord-1' },
        data: {
          paymentStatus: PaymentStatus.PAID,
          orderStatus: OrderStatus.MENUNGGU_DIPROSES,
        },
      }),
    );
  });

  it('prevents double payment confirmation on already-paid orders', async () => {
    prisma.order.updateMany.mockResolvedValue({ count: 0 });
    prisma.order.findUnique.mockResolvedValue({
      id: 'ord-paid',
      total: 45000,
      paymentStatus: PaymentStatus.PAID,
      orderStatus: OrderStatus.DIPROSES,
      payments: [{ id: 'pay-existing' }],
    });

    await expect(
      service.confirmPayment({ orderId: 'ord-paid' }, 'cashier-1'),
    ).rejects.toThrow(BadRequestException);
    expect(prisma.payment.create).not.toHaveBeenCalled();
  });

  it('rejects confirmation for cancelled or non-existent orders', async () => {
    prisma.order.updateMany.mockResolvedValueOnce({ count: 0 });
    prisma.order.findUnique.mockResolvedValueOnce(null);
    await expect(
      service.confirmPayment({ orderId: 'missing-id' }, 'cashier-1'),
    ).rejects.toThrow(NotFoundException);

    prisma.order.updateMany.mockResolvedValueOnce({ count: 0 });
    prisma.order.findUnique.mockResolvedValueOnce({
      id: 'ord-cancelled',
      paymentStatus: PaymentStatus.CANCELLED,
      orderStatus: OrderStatus.DIBATALKAN,
      payments: [],
    });
    await expect(
      service.confirmPayment({ orderId: 'ord-cancelled' }, 'cashier-1'),
    ).rejects.toThrow(BadRequestException);
    expect(prisma.payment.create).not.toHaveBeenCalled();
  });

  it('prevents duplicate Payment inserts when a concurrent request claims the order first', async () => {
    prisma.order.updateMany
      .mockResolvedValueOnce({ count: 1 })
      .mockResolvedValueOnce({ count: 0 });
    prisma.order.findUnique
      .mockResolvedValueOnce({
        id: 'ord-race',
        total: 30000,
        paymentMethod: PaymentMethod.CASH,
        paymentStatus: PaymentStatus.PENDING,
        orderStatus: OrderStatus.MENUNGGU_PEMBAYARAN,
        payments: [],
      })
      .mockResolvedValueOnce({
        id: 'ord-race',
        total: 30000,
        paymentMethod: PaymentMethod.CASH,
        paymentStatus: PaymentStatus.PAID,
        orderStatus: OrderStatus.MENUNGGU_DIPROSES,
        payments: [{ id: 'pay-first' }],
      });
    prisma.payment.create.mockResolvedValueOnce({
      id: 'pay-first',
      orderId: 'ord-race',
      status: PaymentStatus.PAID,
    });
    prisma.order.update.mockResolvedValueOnce({
      id: 'ord-race',
      paymentStatus: PaymentStatus.PAID,
      orderStatus: OrderStatus.MENUNGGU_DIPROSES,
    });

    await service.confirmPayment({ orderId: 'ord-race' }, 'cashier-1');
    await expect(
      service.confirmPayment({ orderId: 'ord-race' }, 'cashier-2'),
    ).rejects.toThrow(BadRequestException);
    expect(prisma.payment.create).toHaveBeenCalledTimes(1);
  });
});
