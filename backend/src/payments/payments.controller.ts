import { Controller, Post, Get, Body, UseGuards } from '@nestjs/common';
import { PaymentsService } from './payments.service';
import { ConfirmPaymentDto } from './dto/confirm-payment.dto';
import { JwtAuthGuard } from '../auth/jwt-auth.guard';
import { RolesGuard } from '../auth/roles.guard';
import { Roles } from '../auth/roles.decorator';
import { GetUser } from '../auth/get-user.decorator';
import { Role } from '@prisma/client';

@Controller('payments')
@UseGuards(JwtAuthGuard, RolesGuard)
@Roles(Role.ADMIN, Role.CASHIER)
export class PaymentsController {
  constructor(private readonly paymentsService: PaymentsService) {}

  @Post('confirm')
  async confirmPayment(@Body() dto: ConfirmPaymentDto, @GetUser('id') cashierUserId: string) {
    return this.paymentsService.confirmPayment(dto, cashierUserId);
  }

  @Get('unpaid')
  async getUnpaidOrders() {
    return this.paymentsService.getUnpaidOrders();
  }

  @Get('history')
  async getPaymentHistory() {
    return this.paymentsService.getPaymentHistory();
  }
}
