import { defineConfig } from 'vite'
import path from "path"

export default defineConfig({
    test: {
        globals: true,
        environment: "jsdom",
        coverage: {
            exclude: ["./src/components/ui/**"]
        },
    },
    resolve: {
        alias: {
            "@": path.resolve(__dirname, "./src"),
        },
    },
});
