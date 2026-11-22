/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        primary: {
          DEFAULT: '#004f45',
          container: '#00695c',
          hover: '#00574D',
          pressed: '#004C43',
          tint: '#E6F1EF',
          surface: '#F0F7F5',
        },
        secondary: {
          DEFAULT: '#2b6480',
          container: '#a8deff',
        },
        tertiary: {
          DEFAULT: '#254d39',
          container: '#3d6550',
        },
        surface: {
          DEFAULT: '#f1fcf7',
          canvas: '#FFFFFF',
          card: '#FFFFFF',
          muted: '#F5F7F6',
          hover: '#F1F5F3',
          container: '#e5f0eb',
        },
        border: {
          subtle: '#E3EAE7',
          strong: '#CDD8D3',
        },
        text: {
          primary: '#252B29',
          secondary: '#66716D',
          muted: '#87918D',
        },
        status: {
          low: '#668F78',
          moderate: '#D5A34D',
          high: '#C66D6D',
          info: '#477E9B',
          neutral: '#87918D',
        },
        'focus-ring': '#168477',
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', 'sans-serif'],
        mono: ['"Space Mono"', 'monospace'],
        editorial: ['Inter', 'sans-serif'],
        tabular: ['"Space Mono"', 'monospace'],
      },
      borderRadius: {
        sm: '0.25rem',
        DEFAULT: '0.5rem',
        md: '0.75rem',
        lg: '1rem',
        xl: '1.25rem',
      },
      spacing: {
        gutter: '1rem',
        'gutter-tablet': '0.75rem',
        margin: '2rem',
        'margin-mobile': '1rem',
      }
    },
  },
  plugins: [],
}
