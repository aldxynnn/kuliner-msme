/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        arang: {
          900: '#1B1411', // Charcoal primary text & dark bands
          800: '#2A201B', // Elevated charcoal surface
          700: '#3B2F28', // Secondary ink / dark divider
          500: '#6F6056', // Muted metadata (5.1:1 on nasi-100)
          400: '#8F7F73', // Subtle helper
        },
        nasi: {
          50: '#FBF7EF',  // Raised paper: sheets, nota, plates
          100: '#F4ECDD', // Primary warm rice-cream canvas
          200: '#E7DCC6', // Hairlines & input wells
          300: '#D3C3A5', // Perforation dots & disabled borders
        },
        sambal: {
          50: '#FDF0EC',
          100: '#F9DED5', // Selected tint
          200: '#F0BCAC',
          600: '#C2361F', // The one primary action color (5.5:1 w/ white)
          700: '#9E2716', // Pressed state
        },
        kremes: {
          100: '#FAECD0',
          200: '#F2D69E',
          400: '#E2A03A', // Signature galangal gold (8.0:1 w/ arang-900)
          600: '#B07418',
          700: '#8A5A12', // Gold-as-text on nasi (5.0:1 AA)
        },
        daun: {
          100: '#DDEAD8',
          200: '#B9D6B1',
          600: '#2F6B3E', // Banana-leaf green (6.4:1 w/ white)
          700: '#23532F',
        },
        blirik: {
          100: '#DFECEE',
          200: '#B6D3D8',
          600: '#1F4A52', // Enamelware rim blue-teal (9.4:1 w/ white)
        },
        cabai: {
          100: '#F8DFDC',
          200: '#EAB8B2',
          800: '#7E1A10', // Destructive & error (8.9:1 on nasi)
        },
      },
      fontFamily: {
        display: ['"Gloock"', 'Georgia', 'serif'],
        sans: ['"Plus Jakarta Sans"', 'system-ui', '-apple-system', 'sans-serif'],
        mono: ['"IBM Plex Mono"', 'ui-monospace', 'SFMono-Regular', 'monospace'],
      },
      boxShadow: {
        paper: '0 1px 0 #D3C3A5, 0 14px 28px -18px rgba(27, 20, 17, 0.42)',
        plate: '0 12px 24px -14px rgba(27, 20, 17, 0.45), 0 2px 6px -2px rgba(27, 20, 17, 0.18)',
        'plate-hero': '0 22px 44px -16px rgba(27, 20, 17, 0.62), 0 6px 14px -6px rgba(27, 20, 17, 0.3)',
        dock: '0 18px 36px -12px rgba(27, 20, 17, 0.58), 0 0 0 1px rgba(251, 247, 239, 0.08)',
        press: '0 1px 0 #9E2716',
      },
      borderRadius: {
        ticket: '4px',
        panel: '10px',
        sheet: '18px',
      },
    },
  },
  plugins: [],
};
