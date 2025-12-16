# 🍱 便當訂購系統 (Bento Ordering System)

一個輕鬆簡便的**線上訂餐團管理平台**，讓辦公室同事可以輕鬆建立訂餐團、點餐、統計費用。

## 🌐 線上應用

**主站**：[https://bento-ordering-system.pages.dev](https://bento-ordering-system.pages.dev)  
**別名**：[https://main.bento-ordering-system.pages.dev](https://main.bento-ordering-system.pages.dev)

---

## ✨ 核心功能

### 📝 建立訂餐團
- 填寫訂餐團名稱（例：今日午餐便當、下午茶）
- 指定開團者姓名
- 設定結單時間
- （選填）上傳菜單圖片供同事參考

### 📋 訂餐團列表
- 瀏覽所有訂餐團（支援按狀態、日期篩選）
- 實時顯示訂餐團狀態（進行中 / 已結單）
- **進行中**：點擊卡片查看詳情和現有點餐
- **已結單**：有紅色刪除按鈕可清理舊訂餐團

### 🍛 我要點餐
- 選擇要加入的訂餐團
- 輸入點餐人姓名、餐點名稱、類型（便當/小吃）、價格
- 實時檢查訂餐團狀態和結單時間
- 編輯或刪除自己的點餐記錄

### 📊 費用統計
- 自動計算每位點餐者的費用小計
- 統計訂餐團總金額
- 按餐點分類統計數量和小計

### 🔐 訂餐團管理
- **結單**：關閉訂餐團，防止新增或修改點餐
- **刪除**：清理已結單的訂餐團（自動級聯刪除相關點餐記錄）

---

## 🏗️ 技術架構

### 前端
- **框架**：Vite + Vanilla JavaScript
- **宿主**：Cloudflare Pages
- **介面**：響應式設計，支援深色/淺色主題

### 後端
- **架構**：Cloudflare Workers (TypeScript)
- **資料庫**：Cloudflare D1 (SQLite)
- **API**：RESTful 架構，JSON 格式

### 部署
- **CI/CD**：Git 自動化部署（推送即上線）
- **快取**：邊緣計算，全球 CDN 加速

---

## 📡 API 端點

### 訂餐團 (Order Groups)

| 方法 | 端點 | 說明 |
|------|------|------|
| POST | `/api/order-groups` | 建立訂餐團 |
| GET | `/api/order-groups` | 查詢訂餐團列表（支援篩選） |
| GET | `/api/order-groups/{id}` | 查詢單一訂餐團 |
| PUT | `/api/order-groups/{id}` | 更新訂餐團（deadline/菜單） |
| POST | `/api/order-groups/{id}/close` | 結單訂餐團 |
| DELETE | `/api/order-groups/{id}` | 刪除訂餐團 |

### 點餐項目 (Order Items)

| 方法 | 端點 | 說明 |
|------|------|------|
| POST | `/api/order-items` | 新增點餐 |
| GET | `/api/order-groups/{id}/items` | 查詢訂餐團的點餐清單 |
| PUT | `/api/order-items/{id}` | 修改點餐（需驗證身份） |
| DELETE | `/api/order-items/{id}` | 刪除點餐（需驗證身份） |
| GET | `/api/order-groups/{id}/summary` | 查詢訂餐統計結果 |

---

## 📋 請求/回應範例

### 建立訂餐團

**請求**：
```json
POST /api/order-groups
Content-Type: application/json

{
  "title": "正忠排骨飯",
  "uploaderName": "劉昱宏",
  "deadline": "2025-12-17T12:00:00",
  "menuImageUrl": "https://example.com/menu.jpg"
}
```

**回應**：
```json
{
  "id": 1,
  "title": "正忠排骨飯",
  "uploaderName": "劉昱宏",
  "orderDate": "2025-12-17",
  "deadline": "2025-12-17T12:00:00Z",
  "menuImageUrl": "https://example.com/menu.jpg",
  "status": "OPEN",
  "createdAt": "2025-12-16T15:30:00Z",
  "updatedAt": "2025-12-16T15:30:00Z"
}
```

### 新增點餐

**請求**：
```json
POST /api/order-items
Content-Type: application/json

{
  "orderGroupId": 1,
  "userName": "劉昱宏",
  "itemName": "正忠排骨飯 - 排骨便當",
  "itemType": "MEAL",
  "price": 65
}
```

### 查詢統計

**請求**：
```
GET /api/order-groups/1/summary
```

**回應**：
```json
{
  "groupId": 1,
  "totalAmount": 380,
  "userSummaries": [
    {
      "userName": "劉昱宏",
      "items": [
        {
          "itemName": "排骨便當",
          "itemType": "MEAL",
          "price": 65
        }
      ],
      "subtotal": 65
    },
    {
      "userName": "張三",
      "items": [
        {
          "itemName": "雞腿便當",
          "itemType": "MEAL",
          "price": 70
        }
      ],
      "subtotal": 70
    }
  ]
}
```

---

## 🚀 快速開始

### 本地開發

```bash
# 安裝依賴
cd frontend
npm install

# 開發模式（含熱重載）
npm run dev

# 編譯生產版本
npm run build
```

### 部署到 Cloudflare Pages

```bash
# 部署到主分支
npx wrangler pages deploy dist --commit-dirty=true --branch=main
```

---

## 📊 資料庫模式

### order_groups（訂餐團）
```sql
CREATE TABLE order_groups (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,              -- 訂餐團名稱
    uploader_name TEXT NOT NULL,      -- 開團者姓名
    order_date TEXT NOT NULL,         -- 訂餐日期 (YYYY-MM-DD)
    deadline TEXT NOT NULL,           -- 結單時間 (ISO8601)
    menu_image_url TEXT,              -- 菜單圖片 URL
    status TEXT NOT NULL DEFAULT 'OPEN',  -- OPEN/CLOSED/CANCELLED
    menu_updated_at TEXT,             -- 菜單最後更新時間
    created_at TEXT NOT NULL,         -- 建立時間
    updated_at TEXT NOT NULL          -- 最後更新時間
);
```

### order_items（點餐項目）
```sql
CREATE TABLE order_items (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    order_group_id INTEGER NOT NULL,  -- 所屬訂餐團
    user_name TEXT NOT NULL,          -- 點餐人姓名
    item_name TEXT NOT NULL,          -- 餐點名稱
    item_type TEXT NOT NULL,          -- MEAL/SNACK
    price INTEGER NOT NULL,           -- 價格
    created_at TEXT NOT NULL,         -- 建立時間
    updated_at TEXT NOT NULL,         -- 最後更新時間
    
    FOREIGN KEY (order_group_id) REFERENCES order_groups(id) ON DELETE CASCADE
);
```

---

## ✅ 業務規則

### 訂餐團規則
- ✅ 必須指定未來時間的 `deadline`
- ✅ `deadline` 後無法新增/修改/刪除點餐
- ✅ 結單後的訂餐團無法再編輯
- ✅ 刪除訂餐團會自動級聯刪除所有相關點餐

### 點餐規則
- ✅ 同一人的「便當」類型僅限一筆
- ✅ 「小吃」類型無限制
- ✅ 只能編輯/刪除自己的點餐（驗證 `X-User-Name` header）
- ✅ 訂餐團結單後無法新增/修改點餐

---

## 🐛 錯誤處理

API 返回的錯誤格式：

```json
{
  "error": "訂餐團名稱不能為空"
}
```

常見錯誤碼：
- `400 Bad Request`：驗證失敗（缺少必填欄位、格式不正確等）
- `404 Not Found`：資源不存在
- `409 Conflict`：業務規則衝突（例：結單時間已過、訂餐團已結單）
- `500 Internal Server Error`：伺服器錯誤

---

## 📱 使用者介面

### 標籤頁
1. **📝 建立訂餐團** - 表單輸入訂餐團資訊
2. **📋 訂餐團列表** - 瀏覽全部訂餐團，支援篩選和刪除
3. **🍛 我要點餐** - 選擇訂餐團並點餐

### 顏色主題
- **進行中**：綠色徽章 + 淡綠背景
- **已結單**：灰色徽章 + 淡灰背景
- **按鈕**：漸層紫色（主色）、綠色（成功）、紅色（危險）

---

## 🔒 安全性

- 使用者身份驗證（基於 `X-User-Name` header）
- 外鍵約束防止孤立記錄
- SQL 參數化查詢防止 injection
- 跨域資源共享 (CORS) 允許前端安全請求

---

## 📝 環境變數

### wrangler.toml

```toml
name = "bento-ordering-system"
compatibility_date = "2024-12-01"
pages_build_output_dir = "dist"

[[d1_databases]]
binding = "DB"
database_name = "bento-db"
database_id = "86d75a84-f6ef-4ad3-b121-38b7e79022d4"
```

---

## 🤝 貢獻指南

1. 建立新分支：`git checkout -b feature/your-feature`
2. 提交變更：`git commit -am 'Add new feature'`
3. 推送分支：`git push origin feature/your-feature`
4. 提交 Pull Request

---

## 📄 授權

MIT License

---

## 📞 聯絡方式

如有任何問題或建議，歡迎提交 Issue 或 PR！

---

## 🎯 未來規劃

- [ ] 新增支付/收款功能
- [ ] 集成 Line/Slack 通知
- [ ] 訂餐歷史記錄與統計
- [ ] 使用者帳號系統
- [ ] 多語言支援
- [ ] 行動應用 (PWA)
