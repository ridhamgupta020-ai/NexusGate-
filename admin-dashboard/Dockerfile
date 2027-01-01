FROM node:24-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
ARG VITE_CONTROL_PLANE_URL=http://localhost:8090
ARG VITE_OIDC_AUTHORITY=
ARG VITE_OIDC_CLIENT_ID=nexusgate-dashboard
ARG VITE_OIDC_REDIRECT_URI=http://localhost:5173/auth/callback
ENV VITE_CONTROL_PLANE_URL=$VITE_CONTROL_PLANE_URL
ENV VITE_OIDC_AUTHORITY=$VITE_OIDC_AUTHORITY
ENV VITE_OIDC_CLIENT_ID=$VITE_OIDC_CLIENT_ID
ENV VITE_OIDC_REDIRECT_URI=$VITE_OIDC_REDIRECT_URI
RUN npm run build
FROM nginx:1.27-alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
HEALTHCHECK --interval=15s --timeout=3s --retries=5 CMD wget -q --spider http://127.0.0.1/ || exit 1
