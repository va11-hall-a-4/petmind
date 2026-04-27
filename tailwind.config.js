/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{vue,js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        primary: {
          DEFAULT: '#FF6926',
          light: '#FF8A4D',
          dark: '#E55A1F',
          50: '#FFF7ED',
          100: '#FFEDD5',
          200: '#FED7AA',
          300: '#FDBA74',
          400: '#FB923C',
          500: '#FF6926',
          600: '#EA580C',
          700: '#C2410C',
          800: '#9A3412',
          900: '#7C2D12',
        },
        background: {
          DEFAULT: '#FFF9F0',
          warm: '#FFEFD6',
          hero: '#FFA826',
          soft: '#FFF5EB',
        },
        dark: '#1A1A1A',
        'dark-gray': '#4A4A4A',
        'medium-gray': '#9A9A9A',
        'light-gray': '#F5F5F5',
        'off-white': '#FFF9F0',
        success: '#22C55E',
        warning: '#F59E0B',
        error: '#DC2626',
        tag: {
          help: '#FF6926',
          cat: '#F97316',
          dog: '#FB923C',
          experience: '#FDBA74',
          daily: '#FED7AA',
        },
      },
      fontFamily: {
        sans: ['"Noto Sans SC"', 'system-ui', 'sans-serif'],
        display: ['"ZCOOL XiaoWei"', 'serif'],
      },
      fontSize: {
        'hero': ['72px', { lineHeight: '1.1', letterSpacing: '-0.02em' }],
        'h1': ['40px', { lineHeight: '1.2', letterSpacing: '-0.01em' }],
        'h2': ['28px', { lineHeight: '1.3' }],
        'h3': ['20px', { lineHeight: '1.4' }],
        'body': ['16px', { lineHeight: '1.6' }],
        'small': ['14px', { lineHeight: '1.5' }],
        'xs': ['12px', { lineHeight: '1.5' }],
      },
      spacing: {
        '18': '72px',
        '22': '88px',
        '30': '120px',
      },
      borderRadius: {
        'xl': '16px',
        '2xl': '24px',
      },
      boxShadow: {
        'primary': '0 10px 30px rgba(255, 105, 38, 0.22)',
        'card': '0 10px 30px rgba(255, 168, 38, 0.12)',
        'card-hover': '0 18px 42px rgba(255, 168, 38, 0.18)',
        'header': '0 1px 2px rgba(26, 26, 26, 0.05)',
        'mobile-nav': '0 -4px 16px rgba(255, 168, 38, 0.12)',
      },
      animation: {
        'pulse-slow': 'pulse 3s cubic-bezier(0.4, 0, 0.6, 1) infinite',
        'float': 'float 3s ease-in-out infinite',
        'slide-up': 'slideUp 0.3s ease-out',
        'fade-in': 'fadeIn 0.3s ease-out',
      },
      keyframes: {
        float: {
          '0%, 100%': { transform: 'translateY(0)' },
          '50%': { transform: 'translateY(-10px)' },
        },
        slideUp: {
          '0%': { transform: 'translateY(20px)', opacity: '0' },
          '100%': { transform: 'translateY(0)', opacity: '1' },
        },
        fadeIn: {
          '0%': { opacity: '0' },
          '100%': { opacity: '1' },
        },
      },
    },
  },
  plugins: [
    require('@tailwindcss/forms'),
    require('@tailwindcss/typography'),
    require('@tailwindcss/aspect-ratio'),
  ],
}
