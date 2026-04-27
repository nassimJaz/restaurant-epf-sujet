FROM node:22
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
# On expose le port 4200 et on force l'écoute sur toutes les interfaces
EXPOSE 4200
CMD ["node_modules/.bin/ng", "serve", "--host", "0.0.0.0", "--port", "4200"]
