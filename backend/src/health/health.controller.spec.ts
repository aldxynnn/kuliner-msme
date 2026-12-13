import { INestApplication, ValidationPipe } from '@nestjs/common';
import { Test } from '@nestjs/testing';
import * as request from 'supertest';
import { HealthController } from './health.controller';
import { OrdersController } from '../orders/orders.controller';
import { OrdersService } from '../orders/orders.service';
import { PrismaService } from '../prisma/prisma.service';

describe('Health & Orders HTTP Integration', () => {
  let app: INestApplication;
  let prismaMock: { $queryRaw: jest.Mock };
  let ordersServiceMock: { createOrder: jest.Mock };

  beforeAll(async () => {
    prismaMock = {
      $queryRaw: jest.fn(),
    };
    ordersServiceMock = {
      createOrder: jest.fn(),
    };

    const moduleRef = await Test.createTestingModule({
      controllers: [HealthController, OrdersController],
      providers: [
        { provide: PrismaService, useValue: prismaMock },
        { provide: OrdersService, useValue: ordersServiceMock },
      ],
    }).compile();

    app = moduleRef.createNestApplication();
    app.setGlobalPrefix('api');
    app.useGlobalPipes(
      new ValidationPipe({
        whitelist: true,
        transform: true,
        forbidNonWhitelisted: false,
      }),
    );
    await app.init();
  });

  afterAll(async () => {
    await app.close();
  });

  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('GET /api/health returns 200 OK when PostgreSQL responds', async () => {
    prismaMock.$queryRaw.mockResolvedValueOnce([{ '?column?': 1 }]);

    const res = await request(app.getHttpServer()).get('/api/health').expect(200);

    expect(res.body.status).toBe('ok');
    expect(res.body.service).toBe('aroma-pos-backend');
    expect(res.body.database).toBe('up');
    expect(typeof res.body.uptimeSeconds).toBe('number');
  });

  it('GET /api/health returns 503 Service Unavailable when database query fails', async () => {
    prismaMock.$queryRaw.mockRejectedValueOnce(new Error('Connection refused'));

    const res = await request(app.getHttpServer()).get('/api/health').expect(503);

    expect(res.body.status).toBe('error');
    expect(res.body.database).toBe('down');
  });

  it('POST /api/orders rejects invalid DTO payload with 400 Bad Request', async () => {
    await request(app.getHttpServer())
      .post('/api/orders')
      .send({ orderType: 'INVALID_TYPE', items: [] })
      .expect(400);

    expect(ordersServiceMock.createOrder).not.toHaveBeenCalled();
  });
});
