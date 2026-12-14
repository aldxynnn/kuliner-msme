import { BadRequestException } from '@nestjs/common';
import { ReportsService } from './reports.service';
import { PrismaService } from '../prisma/prisma.service';

describe('ReportsService', () => {
  let service: ReportsService;
  let prisma: {
    order: { findMany: jest.Mock; count: jest.Mock };
    expense: { findMany: jest.Mock };
  };

  beforeEach(() => {
    prisma = {
      order: { findMany: jest.fn(), count: jest.fn() },
      expense: { findMany: jest.fn() },
    };
    service = new ReportsService(prisma as unknown as PrismaService);
  });

  it('aggregates daily dashboard KPIs across paid revenue, queue counts, and completions', async () => {
    prisma.order.findMany.mockResolvedValue([
      { id: '1', total: 48000 },
      { id: '2', total: 32000 },
      { id: '3', total: 20000 },
    ]);
    prisma.order.count
      .mockResolvedValueOnce(2) // pendingPaymentsCount
      .mockResolvedValueOnce(4) // activeOrdersCount
      .mockResolvedValueOnce(9); // completedOrdersTodayCount

    const summary = await service.getDashboardSummary();

    expect(summary).toEqual({
      todayRevenue: 100000,
      todayTransactionCount: 3,
      pendingPaymentsCount: 2,
      activeOrdersCount: 4,
      completedOrdersTodayCount: 9,
    });
  });

  it('computes daily operational surplus as paid revenue minus operational expenses', async () => {
    prisma.order.findMany.mockResolvedValue([
      { id: 'o1', orderNumber: 'ORD-1', total: 150000 },
      { id: 'o2', orderNumber: 'ORD-2', total: 95000 },
    ]);
    prisma.expense.findMany.mockResolvedValue([
      { id: 'e1', description: 'Ayam segar 5kg', amount: 110000 },
      { id: 'e2', description: 'Minyak goreng & bumbu', amount: 45000 },
    ]);

    const report = await service.getFinancialReport('daily', '2026-12-06');

    expect(report.period).toBe('daily');
    expect(report.transactionCount).toBe(2);
    expect(report.totalRevenue).toBe(245000);
    expect(report.totalExpenses).toBe(155000);
    expect(report.operatingSurplus).toBe(90000);
  });

  it('computes monthly boundaries and handles operating deficit accurately', async () => {
    prisma.order.findMany.mockResolvedValue([
      { id: 'o1', orderNumber: 'ORD-1', total: 80000 },
    ]);
    prisma.expense.findMany.mockResolvedValue([
      { id: 'e1', description: 'Gas & listrik', amount: 120000 },
    ]);

    const report = await service.getFinancialReport('monthly', '2026-12-15');

    expect(report.period).toBe('monthly');
    expect(report.startDate.getDate()).toBe(1);
    expect(report.endDate.getDate()).toBe(31);
    expect(report.operatingSurplus).toBe(-40000);
  });

  it('rejects invalid date parameters cleanly with BadRequestException', async () => {
    await expect(service.getFinancialReport('daily', 'invalid-date')).rejects.toThrow(
      BadRequestException,
    );
  });
});
