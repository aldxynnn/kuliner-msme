import { Injectable, BadRequestException, NotFoundException } from '@nestjs/common';
import { PrismaService } from '../prisma/prisma.service';
import { ConfirmPaymentDto } from './dto/confirm-payment.dto';
import { PaymentStatus, OrderStatus } from '@prisma/client';

@Injectable()
export class PaymentsService {
  constructor(private readonly prisma: PrismaService) {}

  async confirmPayment(dto: ConfirmPaymentDto, cashierUserId: string) {
    // Atomic transaction with conditional claim prevents duplicate payment rows under concurrency
    return this.prisma.$transaction(async (tx) => {
      const claimed = await tx.order.updateMany({
        where: {
          id: dto.orderId,
          paymentStatus: PaymentStatus.PENDING,
          orderStatus: { not: OrderStatus.DIBATALKAN },
        },
        data: {
          paymentStatus: PaymentStatus.PAID,
        },
      });

      const order = await tx.order.findUnique({
        where: { id: dto.orderId },
        include: { payments: true },
      });

      if (!order) {
        throw new NotFoundException('Pesanan tidak ditemukan');
      }

      if (claimed.count === 0) {
        if (order.paymentStatus === PaymentStatus.PAID) {
          throw new BadRequestException(
            'Pembayaran pesanan ini sudah terkonfirmasi sebelumnya (Cegah Konfirmasi Ganda).',
          );
        }
        throw new BadRequestException('Pesanan ini sudah dibatalkan');
      }

      const payment = await tx.payment.create({
        data: {
          orderId: order.id,
          amount: order.total,
          paymentMethod: order.paymentMethod,
          status: PaymentStatus.PAID,
          confirmedAt: new Date(),
          confirmedByUserId: cashierUserId,
        },
      });

      const updatedOrder = await tx.order.update({
        where: { id: order.id },
        data: {
          paymentStatus: PaymentStatus.PAID,
          orderStatus:
            order.orderStatus === OrderStatus.MENUNGGU_PEMBAYARAN
              ? OrderStatus.MENUNGGU_DIPROSES
              : order.orderStatus,
        },
        include: {
          table: true,
          orderDetails: true,
          payments: true,
        },
      });

      return {
        message: 'Konfirmasi pembayaran berhasil',
        payment,
        order: updatedOrder,
      };
    });
  }

  async getUnpaidOrders() {
    return this.prisma.order.findMany({
      where: {
        paymentStatus: PaymentStatus.PENDING,
        orderStatus: { not: OrderStatus.DIBATALKAN },
      },
      include: {
        table: true,
        orderDetails: true,
      },
      orderBy: { createdAt: 'desc' },
    });
  }

  async getPaymentHistory() {
    return this.prisma.payment.findMany({
      where: { status: PaymentStatus.PAID },
      include: {
        order: {
          include: {
            table: true,
            orderDetails: true,
          },
        },
        confirmedByUser: {
          select: { id: true, name: true, email: true },
        },
      },
      orderBy: { confirmedAt: 'desc' },
    });
  }
}
