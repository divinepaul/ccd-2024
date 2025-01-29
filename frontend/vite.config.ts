import path from "path"
import react from "@vitejs/plugin-react"
import { defineConfig } from "vite"

export default defineConfig({
    plugins: [react()],
    server: {
        proxy: {
            '/3chess/api/': 'http://127.0.0.1:8080',
            '/3chess/socket/game/': {
                target: 'http://127.0.0.1:8080',
                ws: true,
            },
            '/3chess/socket/lobby/': {
                target: 'http://127.0.0.1:8080',
                ws: true,
            },
        }
    },
    resolve: {
        alias: {
            "@": path.resolve(__dirname, "./src"),
        },
    },
})
