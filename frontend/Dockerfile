# ============================================================
# Stage 1 — Build (Node.js)
# ============================================================
FROM node:20-bookworm-slim AS build

WORKDIR /app

# Copy package management files first to cache dependencies layer
COPY package.json package-lock.json ./

# Clean install to ensure deterministic builds
RUN npm ci

# Copy the rest of the application source code
COPY . .

# Build the Vite application for production
# VITE_API_URL should be provided at build time if the API isn't hosted on the same domain
ARG VITE_API_URL=""
ENV VITE_API_URL=$VITE_API_URL
RUN npm run build

# ============================================================
# Stage 2 — Runtime (Nginx)
# ============================================================
FROM nginx:alpine AS runtime

# OCI standard labels
LABEL org.opencontainers.image.title="shrnk-frontend" \
      org.opencontainers.image.description="Shrnk URL shortener — React SPA Frontend" \
      org.opencontainers.image.source="https://github.com/shrnk/frontend"

# Remove default nginx static assets
RUN rm -rf /usr/share/nginx/html/*

# Copy built assets from the build stage
COPY --from=build /app/dist /usr/share/nginx/html

# Copy custom Nginx configuration to support client-side routing (React Router)
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Expose HTTP port
EXPOSE 80

# Health check to ensure Nginx is serving content
HEALTHCHECK --interval=30s --timeout=5s --start-period=5s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:80/ || exit 1

# Start Nginx in the foreground
CMD ["nginx", "-g", "daemon off;"]
