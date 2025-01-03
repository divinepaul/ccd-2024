FROM node:18 AS builder

WORKDIR /app

COPY package*.json ./

COPY . .

RUN npm install

RUN npm run build

# Stage 2: Serve the app with Nginx
FROM nginx:alpine

COPY --from=builder /app/dist /usr/share/nginx/html

COPY nginx.conf /etc/nginx/nginx.conf

CMD ["nginx", "-g", "daemon off;"]
