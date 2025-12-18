# 仓库管理系统部署指南

## 📋 部署概览

本文档详细说明了如何在不同环境中部署仓库管理系统。系统分为前端（Vue.js）和后端（Node.js/Express）两部分。

## 🏗️ 架构说明

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│                 │    │                 │    │                 │
│   前端 (Vue.js) │◄──►│  后端 (Express) │◄──►│   数据库 (SQL)  │
│   Port: 5173    │    │  Port: 8080    │    │   Port: 3306    │
│                 │    │                 │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

## 🚀 快速部署

### 方式一：开发环境部署

#### 前置要求
- Node.js >= 16.0.0
- npm >= 8.0.0 或 yarn >= 1.22.0

#### 部署步骤

1. **克隆项目**
```bash
git clone <repository-url>
cd warehouse-management
```

2. **安装依赖**
```bash
# 前端
cd frontend
npm install

# 如果有后端
cd ../backend
npm install
```

3. **启动开发服务器**
```bash
# 启动前端 (端口 5173)
cd frontend
npm run dev

# 启动后端 (端口 8080)
cd ../backend
npm run dev
```

4. **访问应用**
- 前端: http://localhost:5173
- 后端API: http://localhost:8080/api

### 方式二：生产环境部署

#### 前端构建

1. **构建生产版本**
```bash
cd frontend
npm run build
```

2. **部署到静态服务器**
```bash
# 将 dist/ 目录内容部署到Web服务器
# 例如: nginx, Apache, 或云存储服务

# Nginx配置示例
sudo cp -r dist/* /var/www/html/
```

3. **Nginx配置示例**
```nginx
server {
    listen 80;
    server_name your-domain.com;
    root /var/www/html;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    # API代理到后端
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

## 🐳 Docker部署

### 创建Dockerfile

#### 前端Dockerfile
```dockerfile
# frontend/Dockerfile
FROM node:18-alpine as build-stage

WORKDIR /app
COPY package*.json ./
RUN npm install

COPY . .
RUN npm run build

FROM nginx:alpine as production-stage
COPY --from=build-stage /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/nginx.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

#### Docker Compose
```yaml
# docker-compose.yml
version: '3.8'

services:
  frontend:
    build: ./frontend
    ports:
      - "80:80"
    depends_on:
      - backend
    environment:
      - VUE_APP_API_URL=http://backend:8080/api

  backend:
    build: ./backend
    ports:
      - "8080:8080"
    environment:
      - NODE_ENV=production
      - DB_HOST=mysql
      - DB_USER=warehouse_user
      - DB_PASSWORD=your_password
      - DB_NAME=warehouse_db
    depends_on:
      - mysql

  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root_password
      MYSQL_DATABASE: warehouse_db
      MYSQL_USER: warehouse_user
      MYSQL_PASSWORD: your_password
    volumes:
      - mysql_data:/var/lib/mysql
    ports:
      - "3306:3306"

volumes:
  mysql_data:
```

### 使用Docker部署

1. **构建并启动服务**
```bash
docker-compose up -d --build
```

2. **查看服务状态**
```bash
docker-compose ps
```

3. **查看日志**
```bash
docker-compose logs -f frontend
```

## ☁️ 云平台部署

### Vercel部署（前端）

1. **安装Vercel CLI**
```bash
npm i -g vercel
```

2. **部署到Vercel**
```bash
cd frontend
vercel --prod
```

3. **环境变量配置**
```bash
# 设置API URL
vercel env add VUE_APP_API_URL production
```

### Netlify部署（前端）

1. **构建项目**
```bash
cd frontend
npm run build
```

2. **部署dist目录到Netlify**

3. **重定向规则**
```
/* /index.html 200
/api/* http://your-backend-url/api/:splat 200
```

### AWS S3 + CloudFront

1. **上传到S3**
```bash
aws s3 sync dist/ s3://your-bucket-name --delete
```

2. **配置CloudFront分发**
- 源: S3存储桶
- 默认根对象: index.html
- 错误页面: 403/404重定向到/index.html

## 🔧 环境配置

### 环境变量

#### 前端环境变量 (.env)
```bash
# .env.production
VUE_APP_API_URL=https://api.yourdomain.com
VUE_APP_APP_NAME=仓库管理系统
VUE_APP_VERSION=1.0.0
```

#### 后端环境变量
```bash
# .env
NODE_ENV=production
PORT=8080
DB_HOST=localhost
DB_PORT=3306
DB_NAME=warehouse_db
DB_USER=warehouse_user
DB_PASSWORD=your_password
JWT_SECRET=your_jwt_secret_key
```

### 数据库配置

#### MySQL安装
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install mysql-server

# CentOS/RHEL
sudo yum install mysql-server

# macOS
brew install mysql

# Windows
# 下载并安装MySQL Installer
```

#### 数据库初始化
```sql
CREATE DATABASE warehouse_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER 'warehouse_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON warehouse_db.* TO 'warehouse_user'@'localhost';
FLUSH PRIVILEGES;
```

## 🔒 安全配置

### HTTPS配置

1. **SSL证书获取**
```bash
# 使用Let's Encrypt
sudo certbot --nginx -d your-domain.com
```

2. **Nginx HTTPS配置**
```nginx
server {
    listen 443 ssl http2;
    server_name your-domain.com;
    
    ssl_certificate /etc/letsencrypt/live/your-domain.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/your-domain.com/privkey.pem;
    
    # SSL配置
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers ECDHE-RSA-AES256-GCM-SHA512:DHE-RSA-AES256-GCM-SHA512;
    ssl_prefer_server_ciphers off;
    
    # 其他配置...
}

# HTTP重定向到HTTPS
server {
    listen 80;
    server_name your-domain.com;
    return 301 https://$server_name$request_uri;
}
```

### 安全头部配置
```nginx
add_header X-Frame-Options "SAMEORIGIN" always;
add_header X-XSS-Protection "1; mode=block" always;
add_header X-Content-Type-Options "nosniff" always;
add_header Referrer-Policy "no-referrer-when-downgrade" always;
add_header Content-Security-Policy "default-src 'self' http: https: data: blob: 'unsafe-inline'" always;
```

## 📊 监控和日志

### 日志配置

#### PM2进程管理
```bash
# 安装PM2
npm install -g pm2

# 启动应用
pm2 start ecosystem.config.js

# 查看状态
pm2 status

# 查看日志
pm2 logs
```

#### PM2配置文件 (ecosystem.config.js)
```javascript
module.exports = {
  apps: [
    {
      name: 'warehouse-frontend',
      script: 'npm',
      args: 'run serve',
      cwd: './frontend',
      env: {
        NODE_ENV: 'production'
      }
    },
    {
      name: 'warehouse-backend',
      script: 'npm',
      args: 'start',
      cwd: './backend',
      env: {
        NODE_ENV: 'production'
      }
    }
  ]
}
```

### 性能监控

1. **前端性能监控**
```javascript
// 在main.js中添加
if (process.env.NODE_ENV === 'production') {
  // 添加性能监控
  const observer = new PerformanceObserver((list) => {
    for (const entry of list.getEntries()) {
      console.log('Performance:', entry.name, entry.duration)
    }
  })
  observer.observe({ entryTypes: ['measure'] })
}
```

2. **后端监控**
```javascript
// 使用winston日志
const winston = require('winston')

const logger = winston.createLogger({
  level: 'info',
  format: winston.format.json(),
  transports: [
    new winston.transports.File({ filename: 'error.log', level: 'error' }),
    new winston.transports.File({ filename: 'combined.log' })
  ]
})
```

## 🔄 CI/CD自动化部署

### GitHub Actions配置

```yaml
# .github/workflows/deploy.yml
name: Deploy to Production

on:
  push:
    branches: [ main ]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
    - uses: actions/checkout@v2
    - uses: actions/setup-node@v2
      with:
        node-version: '18'
    
    - name: Install dependencies
      run: |
        cd frontend && npm install
        cd ../backend && npm install
    
    - name: Run tests
      run: |
        cd frontend && npm run test
        cd ../backend && npm run test

  deploy:
    needs: test
    runs-on: ubuntu-latest
    steps:
    - uses: actions/checkout@v2
    
    - name: Build and deploy
      run: |
        # 构建前端
        cd frontend
        npm run build
        
        # 部署到服务器
        scp -r dist/* user@your-server:/var/www/html/
```

## 🔍 故障排除

### 常见问题

1. **端口冲突**
```bash
# 查看端口占用
netstat -tulpn | grep :5173
# 或
lsof -i :5173
```

2. **权限问题**
```bash
# 修复文件权限
sudo chown -R www-data:www-data /var/www/html
sudo chmod -R 755 /var/www/html
```

3. **数据库连接失败**
```bash
# 检查MySQL状态
sudo systemctl status mysql

# 检查连接
mysql -u warehouse_user -p -h localhost warehouse_db
```

4. **前端构建失败**
```bash
# 清理缓存
npm cache clean --force
rm -rf node_modules package-lock.json
npm install
```

### 性能优化

1. **前端优化**
```javascript
// vue.config.js
module.exports = {
  productionSourceMap: false,
  configureWebpack: {
    optimization: {
      splitChunks: {
        chunks: 'all'
      }
    }
  }
}
```

2. **Nginx优化**
```nginx
# 启用gzip压缩
gzip on;
gzip_vary on;
gzip_min_length 1024;
gzip_types text/plain text/css application/json application/javascript text/xml application/xml application/xml+rss text/javascript;

# 启用缓存
location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg)$ {
    expires 1y;
    add_header Cache-Control "public, immutable";
}
```

## 📞 支持和维护

### 备份策略

1. **数据库备份**
```bash
# 每日备份
mysqldump -u warehouse_user -p warehouse_db > backup_$(date +%Y%m%d).sql

# 自动备份脚本
#!/bin/bash
BACKUP_DIR="/var/backups/warehouse"
DATE=$(date +%Y%m%d_%H%M%S)
mysqldump -u warehouse_user -p$DB_PASSWORD warehouse_db > $BACKUP_DIR/backup_$DATE.sql
find $BACKUP_DIR -name "backup_*.sql" -mtime +7 -delete
```

2. **文件备份**
```bash
# 备份前端代码
tar -czf frontend_backup_$(date +%Y%m%d).tar.gz frontend/
```

### 监控告警

1. **系统监控**
```bash
# 使用htop监控系统资源
sudo apt install htop
htop

# 磁盘空间监控
df -h
```

2. **日志监控**
```bash
# 监控错误日志
tail -f /var/log/nginx/error.log
tail -f /var/log/mysql/error.log
```

---

**注意**: 在生产环境中部署前，请确保：
1. 所有敏感信息（密码、密钥）已安全存储
2. HTTPS已正确配置
3. 备份策略已实施
4. 监控系统已配置
5. 安全策略已实施