# 🍱 便當訂購系統 - Cloudflare 版本

適合 Cloudflare Pages + Functions 部署的便當訂購系統。

## 🏗️ 架構

- **前端**: HTML/CSS/JavaScript (Vite 建置)
- **後端**: Cloudflare Pages Functions (Hono 框架)
- **資料庫**: Cloudflare D1 (SQLite)

## 📁 專案結構

```
frontend/
├── functions/
│   └── api/
│       └── [[route]].ts      # API 路由 (後端邏輯)
├── index.html                # 前端頁面
├── package.json
├── wrangler.toml             # Cloudflare 設定
└── vite.config.js
```

## 🚀 本地開發

### 1. 安裝依賴

```bash
npm install
```

### 2. 建立 D1 資料庫

```bash
# 建立資料庫
npx wrangler d1 create bento-db

# 複製輸出的 database_id 到 wrangler.toml
```

### 3. 初始化資料庫結構

```bash
# 執行 schema.sql
npx wrangler d1 execute bento-db --file=../schema.sql --local
```

### 4. 本地運行

```bash
npm run dev
```

開啟 http://localhost:5173

## 📦 部署到 Cloudflare

### 1. 登入 Cloudflare

```bash
npx wrangler login
```

### 2. 建立生產環境資料庫

```bash
# 建立資料庫
npx wrangler d1 create bento-db

# 初始化資料表
npx wrangler d1 execute bento-db --file=../schema.sql
```

### 3. 部署

```bash
npm run deploy
```

## 🔌 API 端點

### 訂餐團管理
- `POST /api/order-groups` - 建立訂餐團
- `GET /api/order-groups` - 查詢訂餐團列表
- `GET /api/order-groups/:id` - 查詢單一訂餐團
- `PUT /api/order-groups/:id` - 更新訂餐團
- `POST /api/order-groups/:id/close` - 結單
- `POST /api/order-groups/:id/cancel` - 取消

### 點餐管理
- `POST /api/order-items` - 新增點餐
- `GET /api/order-groups/:groupId/items` - 查詢點餐列表
- `PUT /api/order-items/:id` - 更新點餐
- `DELETE /api/order-items/:id` - 刪除點餐

### 統計報表
- `GET /api/order-groups/:groupId/summary` - 訂單彙整

### 系統
- `GET /api/health` - 健康檢查

## 💡 特色功能

✅ **無伺服器架構** - 不需管理伺服器  
✅ **全球 CDN** - Cloudflare 全球加速  
✅ **零冷啟動** - Pages Functions 快速回應  
✅ **內建資料庫** - D1 免費方案充足  
✅ **TypeScript 支援** - 型別安全的 API  

## 🌐 環境變數

在 Cloudflare Dashboard 設定:

- `ENVIRONMENT`: production / development

## 📝 授權

MIT License
