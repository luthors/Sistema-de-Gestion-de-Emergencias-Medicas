# Frontend Dockerfile - Development
# Emergency Management System

FROM node:18-alpine

LABEL maintainer="Emergency System Team"
LABEL description="Frontend del Sistema de Gestión de Emergencias Médicas"

WORKDIR /app

# Copiar package files
COPY package*.json ./

# Instalar dependencias
RUN npm install

# Copiar código fuente
COPY . .

# Exponer puerto de Vite
EXPOSE 3000

# Desarrollo con hot reload
CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0", "--port", "3000"]
