import React, { useEffect, useState } from 'react';
import { getImageUrl } from '../../api';

export type BrandVariant = 'dark' | 'light' | 'seal' | 'mono';

interface AromaMarkProps {
  variant?: BrandVariant;
  className?: string;
  label?: string;
}

/**
 * Bespoke TAMPAH Brand Emblem:
 * Open circular tampah rim + sliced lengkuas rhizome arc + sculpted botanical-flame 'A' + sambal diamond ember.
 * Scales cleanly from 16px favicon to hero masthead and monochrome thermal receipt.
 */
export const AromaMark: React.FC<AromaMarkProps> = ({
  variant = 'dark',
  className = 'w-9 h-9',
  label = 'Logo Aroma Ayam Goreng Lengkuas',
}) => {
  const isSeal = variant === 'seal';
  const isDark = variant === 'dark' || isSeal;
  const isMono = variant === 'mono';

  const rimStroke = isMono ? 'currentColor' : isDark ? '#E2A03A' : '#1B1411';
  const arcStroke = isMono ? 'currentColor' : '#E2A03A';
  const letterFill = isMono ? 'currentColor' : isDark ? '#FBF7EF' : '#1B1411';
  const emberFill = isMono ? 'currentColor' : '#C2361F';

  return (
    <svg
      viewBox="0 0 64 64"
      fill="none"
      role="img"
      aria-label={label}
      className={className}
    >
      {isSeal && <circle cx="32" cy="32" r="32" fill="#1B1411" />}
      {/* Outer Open Tampah Rim */}
      <path
        d="M44.5 11.4A24 24 0 1 1 19.5 11.4"
        stroke={rimStroke}
        strokeWidth="3.4"
        strokeLinecap="round"
      />
      {/* Lower Sliced Lengkuas Rhizome Arc */}
      <path
        d="M21 48.2A18 18 0 0 0 43 48.2"
        stroke={arcStroke}
        strokeWidth="2.2"
        strokeLinecap="round"
        opacity={isMono ? 0.8 : 0.9}
      />
      {/* Sculpted Botanical-Flame 'A' */}
      <path
        d="M32 9.2C26.4 18.8 21.8 30.2 19.4 43.2H24.6C26.4 33.4 29.1 25.2 32 19.2C34.9 25.4 37.6 33.8 39.2 43.2H45C42.4 29.8 37.6 18.4 32 9.2Z"
        fill={letterFill}
      />
      {/* Central Sambal & Lengkuas Diamond Ember */}
      <path d="M32 29.2L36.5 34.8L32 40.4L27.5 34.8Z" fill={emberFill} />
    </svg>
  );
};

interface AromaLockupProps {
  variant?: 'dark' | 'light' | 'mono';
  size?: 'sm' | 'md' | 'lg';
  showSubtitle?: boolean;
  className?: string;
}

export const AromaLockup: React.FC<AromaLockupProps> = ({
  variant = 'dark',
  size = 'md',
  showSubtitle = true,
  className = '',
}) => {
  const markSize =
    size === 'sm' ? 'w-7 h-7' : size === 'lg' ? 'w-11 h-11' : 'w-9 h-9';
  const wordSize =
    size === 'sm'
      ? 'text-xl'
      : size === 'lg'
      ? 'text-3xl'
      : 'text-2xl';
  const wordColor =
    variant === 'dark'
      ? 'text-nasi-50'
      : variant === 'mono'
      ? 'text-current'
      : 'text-arang-900';
  const subColor =
    variant === 'dark'
      ? 'text-kremes-400'
      : variant === 'mono'
      ? 'text-current opacity-70'
      : 'text-arang-500';

  return (
    <div className={`inline-flex items-center gap-2.5 select-none ${className}`}>
      <AromaMark variant={variant} className={`${markSize} shrink-0`} />
      <div className="leading-none">
        <span
          className={`font-display tracking-[-0.02em] block leading-none ${wordSize} ${wordColor}`}
        >
          Aroma
        </span>
        {showSubtitle && (
          <span
            className={`font-mono text-[9px] font-semibold uppercase tracking-[0.16em] block mt-1 ${subColor}`}
          >
            Ayam Goreng Lengkuas
          </span>
        )}
      </div>
    </div>
  );
};

/**
 * Woven bamboo "Anyaman" tile (< 1KB inline SVG) used exclusively inside dark Arang bands at <= 6% opacity.
 */
export const AnyamanPattern: React.FC<{ className?: string }> = ({ className = '' }) => (
  <svg
    aria-hidden="true"
    className={`pointer-events-none select-none ${className}`}
    width="100%"
    height="100%"
  >
    <defs>
      <pattern
        id="tampah-anyaman"
        width="32"
        height="32"
        patternUnits="userSpaceOnUse"
      >
        <path
          d="M0 16L16 0L32 16L16 32Z"
          fill="none"
          stroke="#E2A03A"
          strokeWidth="0.7"
          strokeOpacity="0.11"
        />
        <path
          d="M8 8L24 24M24 8L8 24"
          stroke="#FBF7EF"
          strokeWidth="0.5"
          strokeOpacity="0.06"
        />
      </pattern>
    </defs>
    <rect width="100%" height="100%" fill="url(#tampah-anyaman)" />
  </svg>
);

/**
 * Three subtle SVG steam wisps drifting above the signature hero dish.
 */
export const SteamWisps: React.FC<{ className?: string }> = ({ className = '' }) => (
  <svg
    viewBox="0 0 96 44"
    fill="none"
    aria-hidden="true"
    className={`pointer-events-none select-none ${className}`}
  >
    <path
      d="M24 38C20 30 28 24 23 15C21 11 23 7 26 5"
      stroke="#FBF7EF"
      strokeWidth="1.6"
      strokeLinecap="round"
      className="animate-steam-1"
      opacity="0.55"
    />
    <path
      d="M48 40C44 31 53 23 47 13C45 9 48 5 51 3"
      stroke="#E2A03A"
      strokeWidth="1.8"
      strokeLinecap="round"
      className="animate-steam-2"
      opacity="0.65"
    />
    <path
      d="M72 38C68 30 76 24 71 16C69 12 71 8 74 6"
      stroke="#FBF7EF"
      strokeWidth="1.5"
      strokeLinecap="round"
      className="animate-steam-3"
      opacity="0.5"
    />
  </svg>
);

/**
 * Tiny golden kremes crumb cluster used as signature punctuation (never wallpaper).
 */
export const KremesCrumbIcon: React.FC<{ className?: string }> = ({ className = 'w-4 h-4' }) => (
  <svg viewBox="0 0 20 20" fill="none" aria-hidden="true" className={className}>
    <path d="M10 2.5L12.6 7.4L17.5 10L12.6 12.6L10 17.5L7.4 12.6L2.5 10L7.4 7.4Z" fill="#E2A03A" />
    <circle cx="15.8" cy="4.2" r="1.4" fill="#C2361F" />
    <circle cx="4.4" cy="15.8" r="1.1" fill="#E2A03A" opacity="0.7" />
  </svg>
);

const BURST_PARTICLES = [
  { tx: '-18px', ty: '-22px', rot: '-35deg', size: 6, color: '#E2A03A' },
  { tx: '16px', ty: '-24px', rot: '42deg', size: 5, color: '#E2A03A' },
  { tx: '-24px', ty: '4px', rot: '-65deg', size: 4, color: '#C2361F' },
  { tx: '22px', ty: '-4px', rot: '50deg', size: 5, color: '#E2A03A' },
  { tx: '-8px', ty: '-28px', rot: '20deg', size: 4, color: '#FBF7EF' },
  { tx: '12px', ty: '16px', rot: '-28deg', size: 4, color: '#E2A03A' },
];

/**
 * Desis motion: 6 golden kremes crumbs burst briefly when an item enters the nota.
 */
export const KremesBurst: React.FC<{ burstKey: number }> = ({ burstKey }) => {
  if (burstKey === 0) return null;
  return (
    <span
      key={burstKey}
      aria-hidden="true"
      className="pointer-events-none absolute inset-0 flex items-center justify-center overflow-visible z-20"
    >
      {BURST_PARTICLES.map((p, idx) => (
        <span
          key={idx}
          className="animate-kremes-particle absolute block rotate-45"
          style={
            {
              width: p.size,
              height: p.size,
              backgroundColor: p.color,
              borderRadius: '1px',
              '--tx': p.tx,
              '--ty': p.ty,
              '--rot': p.rot,
            } as React.CSSProperties
          }
        />
      ))}
    </span>
  );
};

/**
 * Ticket perforation divider with notched circular cut-outs on left & right edges.
 */
export const PerforationDivider: React.FC<{
  notchBgClass?: string;
  className?: string;
}> = ({ notchBgClass = 'bg-nasi-100', className = '' }) => (
  <div className={`relative flex items-center w-full my-1 ${className}`} aria-hidden="true">
    <span
      className={`w-3.5 h-3.5 rounded-full ${notchBgClass} border-r border-nasi-200 -ml-2 shrink-0`}
    />
    <div className="perforation-line flex-1 mx-1.5" />
    <span
      className={`w-3.5 h-3.5 rounded-full ${notchBgClass} border-l border-nasi-200 -mr-2 shrink-0`}
    />
  </div>
);

/**
 * Rotated rubber stamp for sold-out dishes.
 */
export const HabisStamp: React.FC<{ compact?: boolean }> = ({ compact = false }) => (
  <div
    className={`pointer-events-none select-none inline-flex items-center justify-center border-2 border-cabai-800 bg-nasi-50/92 text-cabai-800 font-mono font-bold uppercase tracking-[0.18em] -rotate-12 ${
      compact ? 'px-2 py-0.5 text-[9px] rounded-[2px]' : 'px-3 py-1 text-[11px] rounded-[3px]'
    }`}
  >
    HABIS
  </div>
);

/**
 * Editorial empty tampah plate line-art for empty search & error states.
 */
export const EmptyPlateIllustration: React.FC<{ className?: string }> = ({
  className = 'w-24 h-24',
}) => (
  <svg viewBox="0 0 112 112" fill="none" aria-hidden="true" className={className}>
    <circle cx="56" cy="56" r="46" fill="#FBF7EF" stroke="#D3C3A5" strokeWidth="1.5" />
    <circle
      cx="56"
      cy="56"
      r="36"
      fill="none"
      stroke="#E7DCC6"
      strokeWidth="1.2"
      strokeDasharray="4 4"
    />
    <circle cx="56" cy="56" r="26" fill="#F4ECDD" stroke="#E7DCC6" strokeWidth="1" />
    {/* Minimalist Aroma emblem etched lightly in the plate center */}
    <path
      d="M56 43C52.6 48.8 49.8 55.6 48.4 63.4H51.6C52.6 57.5 54.3 52.6 56 49C57.7 52.7 59.4 57.8 60.3 63.4H63.8C62.2 55.4 59.4 48.5 56 43Z"
      fill="#D3C3A5"
    />
    <path d="M56 55L58.7 58.3L56 61.6L53.3 58.3Z" fill="#E2A03A" opacity="0.65" />
  </svg>
);

interface PlateProps {
  image?: string | null;
  alt: string;
  sizeClass: string;
  ringClass?: string;
  available?: boolean;
  priority?: boolean;
  className?: string;
  compactStamp?: boolean;
}

/**
 * TAMPAH Plate Component:
 * Every dish lives inside a circle framed by a 3px nasi-50 rim + 1px nasi-300 hairline,
 * resting on pure white (#FFFFFF) so studio cutouts and tampah photography unify cleanly.
 */
export const Plate: React.FC<PlateProps> = ({
  image,
  alt,
  sizeClass,
  ringClass = 'ring-[3px] ring-nasi-50 border border-nasi-300',
  available = true,
  priority = false,
  className = '',
  compactStamp = false,
}) => {
  const imageUrl = getImageUrl(image);
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    setFailed(false);
  }, [imageUrl]);

  const showImg = Boolean(imageUrl) && !failed;

  return (
    <div
      className={`relative rounded-full overflow-hidden bg-white shrink-0 flex items-center justify-center ${ringClass} ${sizeClass} ${className}`}
    >
      {showImg ? (
        <img
          src={imageUrl}
          alt={alt}
          loading={priority ? 'eager' : 'lazy'}
          decoding="async"
          onError={() => setFailed(true)}
          className={`w-full h-full object-cover transition-transform duration-500 ${
            available ? 'group-hover:scale-[1.06]' : 'grayscale opacity-55'
          }`}
        />
      ) : (
        <div className="w-full h-full bg-nasi-50 flex items-center justify-center p-4">
          <AromaMark variant="light" className="w-1/2 h-1/2 opacity-40" label={alt} />
        </div>
      )}

      {!available && (
        <div className="absolute inset-0 bg-nasi-100/55 flex items-center justify-center">
          <HabisStamp compact={compactStamp} />
        </div>
      )}
    </div>
  );
};
