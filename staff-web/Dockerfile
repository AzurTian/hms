FROM node:24-alpine AS build
WORKDIR /app
COPY staff-web/package*.json ./
RUN npm install
COPY staff-web/ ./
RUN npm run build

FROM nginx:1.27-alpine
COPY --from=build /app/dist /usr/share/nginx/html/staff
