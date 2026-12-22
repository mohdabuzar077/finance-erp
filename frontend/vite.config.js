import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // In dev, forward /api to the Spring Boot backend. In Docker, nginx does this.
    proxy: { '/api': 'http://localhost:8080' },
  },
});
