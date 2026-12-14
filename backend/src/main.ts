import { NestFactory } from '@nestjs/core';
import { ValidationPipe } from '@nestjs/common';
import { AppModule } from './app.module';
import * as fs from 'fs';
import * as path from 'path';
import * as express from 'express';

const DEFAULT_ALLOWED_ORIGINS = [
  'https://aroma-ayam-goreng-lengkuas.vercel.app',
  'http://localhost:5173',
  'http://127.0.0.1:5173',
];

function buildAllowedOrigins(): Set<string> {
  const origins = new Set<string>(DEFAULT_ALLOWED_ORIGINS);
  const frontendUrl = process.env.FRONTEND_URL?.trim();
  if (frontendUrl) {
    origins.add(frontendUrl.replace(/\/+$/, ''));
  }
  const extra = process.env.CORS_ORIGINS?.split(',') ?? [];
  for (const item of extra) {
    const clean = item.trim().replace(/\/+$/, '');
    if (clean) origins.add(clean);
  }
  return origins;
}

function createRateLimiter(maxRequests: number, windowMs: number) {
  const buckets = new Map<string, { count: number; resetAt: number }>();
  const MAX_BUCKETS = 5000;

  return (req: express.Request, res: express.Response, next: express.NextFunction) => {
    const now = Date.now();
    if (buckets.size > MAX_BUCKETS) {
      for (const [key, entry] of buckets.entries()) {
        if (entry.resetAt <= now) buckets.delete(key);
      }
    }

    const clientIp = (req.headers['x-forwarded-for'] as string)?.split(',')[0]?.trim() || req.ip || 'unknown';
    const key = `${clientIp}:${req.path}`;
    const existing = buckets.get(key);

    if (!existing || existing.resetAt <= now) {
      buckets.set(key, { count: 1, resetAt: now + windowMs });
      return next();
    }

    if (existing.count >= maxRequests) {
      return res.status(429).json({
        statusCode: 429,
        message: 'Terlalu banyak permintaan. Coba lagi sebentar.',
      });
    }

    existing.count += 1;
    return next();
  };
}

async function bootstrap() {
  // Ensure uploads directory exists
  const uploadsDir = path.join(process.cwd(), 'uploads');
  if (!fs.existsSync(uploadsDir)) {
    fs.mkdirSync(uploadsDir, { recursive: true });
  }

  const app = await NestFactory.create(AppModule);

  // Security headers + bounded JSON payload limit
  app.use((_req: express.Request, res: express.Response, next: express.NextFunction) => {
    res.setHeader('X-Content-Type-Options', 'nosniff');
    res.setHeader('X-Frame-Options', 'DENY');
    res.setHeader('Referrer-Policy', 'strict-origin-when-cross-origin');
    next();
  });
  app.use(express.json({ limit: '1mb' }));

  // Targeted rate limits for auth brute-force and public order spam
  const loginLimiter = createRateLimiter(20, 60_000);
  const publicOrderLimiter = createRateLimiter(30, 60_000);
  app.use('/api/auth/login', loginLimiter);
  app.use('/api/orders', (req: express.Request, res: express.Response, next: express.NextFunction) => {
    if (req.method === 'POST' && req.path === '/') {
      return publicOrderLimiter(req, res, next);
    }
    return next();
  });

  // Serve uploaded images statically (cross-origin allowed for Vercel web client)
  app.use('/uploads', (_req: express.Request, res: express.Response, next: express.NextFunction) => {
    res.setHeader('Cross-Origin-Resource-Policy', 'cross-origin');
    next();
  }, express.static(uploadsDir));

  // Explicit CORS allowlist (allows native Android/curl requests with no Origin header)
  const allowedOrigins = buildAllowedOrigins();
  const isProd = process.env.NODE_ENV === 'production';
  app.enableCors({
    origin: (origin, callback) => {
      if (!origin) return callback(null, true);
      const normalized = origin.replace(/\/+$/, '');
      if (allowedOrigins.has(normalized)) {
        return callback(null, true);
      }
      if (!isProd && /^http:\/\/(localhost|127\.0\.0\.1)(:\d+)?$/.test(normalized)) {
        return callback(null, true);
      }
      return callback(new Error(`Origin ${origin} not allowed by CORS`), false);
    },
    methods: 'GET,HEAD,PUT,PATCH,POST,DELETE,OPTIONS',
    credentials: true,
  });

  // Global Validation Pipe
  app.useGlobalPipes(
    new ValidationPipe({
      whitelist: true,
      transform: true,
      forbidNonWhitelisted: false,
    }),
  );

  app.setGlobalPrefix('api');

  const port = process.env.PORT || 3000;
  await app.listen(port, '0.0.0.0');
  console.log(`Server backend running on http://localhost:${port}/api`);
}

bootstrap();
