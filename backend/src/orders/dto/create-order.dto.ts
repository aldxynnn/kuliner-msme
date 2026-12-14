import {
  ArrayNotEmpty,
  IsArray,
  IsEnum,
  IsInt,
  IsNotEmpty,
  IsOptional,
  IsString,
  Max,
  Min,
  ValidateNested,
} from 'class-validator';
import { Type } from 'class-transformer';
import { OrderType, PaymentMethod } from '@prisma/client';

export class OrderItemDto {
  @IsString()
  @IsNotEmpty({ message: 'ID produk wajib diisi' })
  productId: string;

  @IsInt()
  @Min(1, { message: 'Jumlah minimal 1' })
  @Max(99, { message: 'Jumlah maksimal 99 per item' })
  quantity: number;

  @IsString()
  @IsOptional()
  notes?: string;
}

export class CreateOrderDto {
  @IsString()
  @IsOptional()
  customerName?: string;

  @IsEnum(OrderType, { message: 'Tipe pesanan harus DINE_IN atau TAKE_AWAY' })
  orderType: OrderType;

  @IsString()
  @IsOptional()
  tableId?: string;

  @IsString()
  @IsOptional()
  tableNumber?: string;

  @IsEnum(PaymentMethod, { message: 'Metode pembayaran harus QRIS atau CASH' })
  paymentMethod: PaymentMethod;

  @IsString()
  @IsOptional()
  notes?: string;

  @IsArray()
  @ArrayNotEmpty({ message: 'Pesanan harus memiliki minimal 1 item produk' })
  @ValidateNested({ each: true })
  @Type(() => OrderItemDto)
  items: OrderItemDto[];
}

export class CreateCashierOrderDto extends CreateOrderDto {
  @IsOptional()
  @IsEnum(['PENDING', 'PAID'])
  paymentStatus?: 'PENDING' | 'PAID';
}

export class UpdateOrderStatusDto {
  @IsEnum(
    [
      'MENUNGGU_PEMBAYARAN',
      'MENUNGGU_DIPROSES',
      'DIPROSES',
      'SIAP_DISAJIKAN',
      'SELESAI',
      'DIBATALKAN',
    ],
    { message: 'Status pesanan tidak valid' },
  )
  orderStatus:
    | 'MENUNGGU_PEMBAYARAN'
    | 'MENUNGGU_DIPROSES'
    | 'DIPROSES'
    | 'SIAP_DISAJIKAN'
    | 'SELESAI'
    | 'DIBATALKAN';
}
