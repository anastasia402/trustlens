FROM node:22-alpine AS build

WORKDIR /app

COPY package.json package-lock.json ./

RUN npm ci

COPY . .

RUN npx ng build monitoring --configuration production \
    && npx ng build investigation --configuration production \
    && npx ng build shell --configuration production


FROM nginx:1.28-alpine

COPY nginx.conf /etc/nginx/conf.d/default.conf

COPY --from=build /app/dist/shell/browser/ \
    /usr/share/nginx/html/

COPY --from=build /app/dist/monitoring/browser/ \
    /usr/share/nginx/html/mfe/monitoring/

COPY --from=build /app/dist/investigation/browser/ \
    /usr/share/nginx/html/mfe/investigation/

COPY federation.manifest.prod.json \
    /usr/share/nginx/html/federation.manifest.json

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
