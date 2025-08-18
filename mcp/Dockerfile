FROM node:20

LABEL authors="januf"

WORKDIR /app

RUN npm install -g @playwright/mcp@latest

EXPOSE 8931

CMD ["npx", "@playwright/mcp@latest", "--port", "8931"]
