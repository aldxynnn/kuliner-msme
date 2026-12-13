import { Controller, Get, ServiceUnavailableException } from '@nestjs/common';
import { PrismaService } from '../prisma/prisma.service';

@Controller('health')
export class HealthController {
  constructor(private readonly prisma: PrismaService) {}

  @Get()
  async check() {
    try {
      await this.prisma.$queryRaw`SELECT 1`;
      return {
        status: 'ok',
        service: 'aroma-pos-backend',
        database: 'up',
        timestamp: new Date().toISOString(),
        uptimeSeconds: Math.floor(process.uptime()),
      };
    } catch {
      throw new ServiceUnavailableException({
        status: 'error',
        service: 'aroma-pos-backend',
        database: 'down',
        timestamp: new Date().toISOString(),
      });
    }
  }
}
