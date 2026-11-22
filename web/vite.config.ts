import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/dashboard/overview': {
        target: 'http://127.0.0.1:8000',
        bypass: (req) => {
          if (req.headers.accept && req.headers.accept.includes('text/html')) {
            return '/index.html';
          }
        },
      },
      '/analytics': 'http://127.0.0.1:8000',
      '/mental-health': 'http://127.0.0.1:8000',
      '/summary': 'http://127.0.0.1:8000',
      '/guidance': 'http://127.0.0.1:8000',
      '/physical-health': 'http://127.0.0.1:8000',
      '/explainability': 'http://127.0.0.1:8000',
      '/nutrition': 'http://127.0.0.1:8000',
      '/immunization': 'http://127.0.0.1:8000',
    }
  }
})
