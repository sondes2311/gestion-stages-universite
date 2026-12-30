
# ==========================================
# ETAPE 1 : Construction de l'application Angular
# ==========================================
FROM node:22-alpine AS build

WORKDIR /app

# Copier les fichiers de dependances
COPY package.json package-lock.json ./

# Installer les dependances
RUN npm ci

# Copier le code source Angular
COPY . .

# Compiler Angular pour la production
RUN npm run build


# ==========================================
# ETAPE 2 : Serveur Nginx
# ==========================================
FROM nginx:alpine

# Supprimer la configuration Nginx par defaut
RUN rm /etc/nginx/conf.d/default.conf

# Ajouter notre configuration Nginx
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copier les fichiers Angular compiles
COPY --from=build /app/dist/frontend/browser/ /usr/share/nginx/html/

# Exposer le port HTTP
EXPOSE 80

# Lancer Nginx au premier plan
CMD ["nginx", "-g", "daemon off;"]
