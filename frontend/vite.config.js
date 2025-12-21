import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    react({
      babel: {
        plugins: [['babel-plugin-react-compiler']],
      },
    }),
  ],
    server: {
        host: true,
        port: 5174,
        strictPort: true,
        proxy: {
            "/api": {
                target: "http://backend:8080",
                changeOrigin: true
            }
        }
    }
})
