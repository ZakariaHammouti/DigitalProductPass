import react from '@vitejs/plugin-react';
import {defineConfig} from 'vite';

export default defineConfig({
    plugins: [react()],
    build: {
        outDir: '../backend/src/main/resources/static',
        emptyOutDir: true,
        cssTarget: ['chrome123', 'edge123', 'firefox120', 'safari17.5'],
    },
    server: {
        host: true,
        port: 5173,
        strictPort: true,
        proxy: {
            '/api': 'http://localhost:8080',
        },
    },
});
