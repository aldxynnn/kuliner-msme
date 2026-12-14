const DEV_FALLBACK_JWT_SECRET = 'kuliner_msme_jwt_secret_dev_key_2025';

export function resolveJwtSecret(rawSecret?: string): string {
  const secret = rawSecret?.trim();
  const isProd = process.env.NODE_ENV === 'production';

  if (isProd) {
    if (
      !secret ||
      secret.startsWith('CHANGE_ME') ||
      secret === DEV_FALLBACK_JWT_SECRET ||
      secret.length < 16
    ) {
      throw new Error(
        'JWT_SECRET must be configured with a strong non-placeholder value (>= 16 chars) in production.',
      );
    }
    return secret;
  }

  return secret || DEV_FALLBACK_JWT_SECRET;
}
