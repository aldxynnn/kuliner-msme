import { INestApplication, UnauthorizedException, ValidationPipe } from '@nestjs/common';
import { Test } from '@nestjs/testing';
import * as request from 'supertest';
import { HealthController } from './health.controller';
import { OrdersController } from '../orders/orders.controller';
import { OrdersService } from '../orders/orders.service';
import { PrismaService } from '../prisma/prisma.service';
import { JwtAuthGuard } from '../auth/jwt-auth.guard';
import { RolesGuard } from '../auth/roles.guard';

describe('Health & Orders HTTP Integration', () => {
  let app: INestApplication;
  let prismaMock: { $queryRaw: jest.Mock };
  let ordersServiceMock: {
    createOrder: jest.Mock;
    findAll: jest.Mock;
    findOne: jest.Mock;
    getReceipt: jest.Mock;
  };
  let allowAuth = false;

  beforeAll(async () => {
    prismaMock = {
      $queryRaw: jest.fn(),
    };
    ordersServiceMock = {
      createOrder: jest.fn(),
      findAll: jest.fn(),
      findOne: jest.fn(),
      getReceipt: jest.fn(),
    };

    const moduleRef = await Test.createTestingModule({
      controllers: [HealthController, OrdersController],
      providers: [
        { provide: PrismaService, useValue: prismaMock },
        { provide: OrdersService, useValue: ordersServiceMock },
        RolesGuard,
      ],
    })
      .overrideGuard(JwtAuthGuard)
      .useValue({
        canActivate: (ctx: any) => {
          if (!allowAuth) throw new UnauthorizedException();
          const req = ctx.switchToHttp().getRequest();
          req.user = { id: 'cashier-1', role: 'CASHIER' };
          return true;
        },
      })
      .compile();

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
    allowAuth = false;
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

  it('POST /api/orders strips paymentStatus from public customer payloads', async () => {
    ordersServiceMock.createOrder.mockResolvedValueOnce({
      id: 'ord-pub-1',
      paymentStatus: 'PENDING',
      orderStatus: 'MENUNGGU_PEMBAYARAN',
    });

    await request(app.getHttpServer())
      .post('/api/orders')
      .send({
        orderType: 'TAKE_AWAY',
        paymentMethod: 'QRIS',
        paymentStatus: 'PAID',
        items: [{ productId: 'prod-1', quantity: 1 }],
      })
      .expect(201);

    const passedDto = ordersServiceMock.createOrder.mock.calls[0][0];
    expect(passedDto.paymentStatus).toBeUndefined();
    expect(ordersServiceMock.createOrder.mock.calls[0][1]).toBeUndefined();
  });

  it('requires authentication on GET /api/orders, GET /api/orders/:id, and GET /api/orders/:id/receipt', async () => {
    await request(app.getHttpServer()).get('/api/orders').expect(401);
    await request(app.getHttpServer()).get('/api/orders/ord-1').expect(401);
    await request(app.getHttpServer()).get('/api/orders/ord-1/receipt').expect(401);

    allowAuth = true;
    ordersServiceMock.findOne.mockResolvedValueOnce({ id: 'ord-1' });
    await request(app.getHttpServer()).get('/api/orders/ord-1').expect(200);
  });
});
