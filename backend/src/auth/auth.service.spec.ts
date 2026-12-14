import { ExecutionContext, ForbiddenException, UnauthorizedException } from '@nestjs/common';
import { Reflector } from '@nestjs/core';
import { JwtService } from '@nestjs/jwt';
import { Role } from '@prisma/client';
import * as bcrypt from 'bcrypt';
import { AuthService } from './auth.service';
import { RolesGuard } from './roles.guard';
import { resolveJwtSecret } from './jwt-secret';
import { PrismaService } from '../prisma/prisma.service';

describe('AuthService, RolesGuard & JWT Secret Resolution', () => {
  let authService: AuthService;
  let prisma: { user: { findUnique: jest.Mock } };
  let jwtService: JwtService;

  beforeEach(() => {
    prisma = { user: { findUnique: jest.fn() } };
    jwtService = new JwtService({ secret: 'test-secret-key-123456' });
    authService = new AuthService(prisma as unknown as PrismaService, jwtService);
  });

  it('issues signed JWT on valid email and password login', async () => {
    const hash = await bcrypt.hash('kasir123', 10);
    prisma.user.findUnique.mockResolvedValue({
      id: 'usr-1',
      name: 'Kasir AROMA',
      email: 'kasir@kuliner.com',
      password: hash,
      role: Role.CASHIER,
    });

    const result = await authService.login({ email: 'kasir@kuliner.com', password: 'kasir123' });

    expect(result.token).toBeTruthy();
    expect(result.user).toEqual({
      id: 'usr-1',
      name: 'Kasir AROMA',
      email: 'kasir@kuliner.com',
      role: Role.CASHIER,
    });
  });

  it('rejects unknown email or wrong password with UnauthorizedException', async () => {
    prisma.user.findUnique.mockResolvedValueOnce(null);
    await expect(
      authService.login({ email: 'nobody@kuliner.com', password: 'password123' }),
    ).rejects.toThrow(UnauthorizedException);

    const hash = await bcrypt.hash('kasir123', 10);
    prisma.user.findUnique.mockResolvedValueOnce({
      id: 'usr-1',
      email: 'kasir@kuliner.com',
      password: hash,
      role: Role.CASHIER,
    });
    await expect(
      authService.login({ email: 'kasir@kuliner.com', password: 'wrong-password' }),
    ).rejects.toThrow(UnauthorizedException);
  });

  it('enforces @Roles metadata in RolesGuard', () => {
    const reflector = { getAllAndOverride: jest.fn() } as unknown as Reflector;
    const guard = new RolesGuard(reflector);
    const makeCtx = (user: any) =>
      ({
        getHandler: () => ({}),
        getClass: () => ({}),
        switchToHttp: () => ({ getRequest: () => ({ user }) }),
      }) as unknown as ExecutionContext;

    (reflector.getAllAndOverride as jest.Mock).mockReturnValue([Role.ADMIN]);
    expect(() => guard.canActivate(makeCtx({ role: Role.CASHIER }))).toThrow(ForbiddenException);
    expect(() => guard.canActivate(makeCtx(undefined))).toThrow(ForbiddenException);
    expect(guard.canActivate(makeCtx({ role: Role.ADMIN }))).toBe(true);
  });

  it('fails fast in production when JWT_SECRET is missing, placeholder, or dev fallback', () => {
    const prevNodeEnv = process.env.NODE_ENV;
    try {
      process.env.NODE_ENV = 'production';
      expect(() => resolveJwtSecret(undefined)).toThrow();
      expect(() => resolveJwtSecret('CHANGE_ME_WITH_STRONG_RANDOM_SECRET')).toThrow();
      expect(() => resolveJwtSecret('kuliner_msme_jwt_secret_dev_key_2025')).toThrow();
      expect(() => resolveJwtSecret('short')).toThrow();
      expect(resolveJwtSecret('super-strong-prod-jwt-secret-key')).toBe(
        'super-strong-prod-jwt-secret-key',
      );
    } finally {
      process.env.NODE_ENV = prevNodeEnv;
    }
  });
});
