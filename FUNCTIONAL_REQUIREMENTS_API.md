# 訂便當系統－功能需求細項與 API 對照（FR → API）

## 1. 文件目的

本文件定義「公司訂便當系統」之功能需求細項（Functional Requirements, FR），並對應後端 API 設計，作為系統開發與前端串接之依據。

---

## 2. 訂餐團管理（Order Group Management）

### FR-01 建立訂餐團

**角色：** 開團者  

**需求說明：**
- 開團者可建立一筆新的訂餐團
- 建立後訂餐團狀態為 OPEN

**API：**
```
POST /api/order-groups
```

**Request Body：**
```json
{
  "title": "今日午餐便當",
  "uploaderName": "王小明",
  "deadline": "2025-12-14T11:30:00",
  "menuImageUrl": "https://example.com/menu.jpg"
}
```

---

### FR-02 查詢訂餐團清單

**角色：** 全體使用者  

**需求說明：**
- 可查詢訂餐團清單
- 可依日期或狀態篩選

**API：**
```
GET /api/order-groups
```

**Query Params（選填）：**
- date=2025-12-14
- status=OPEN

---

### FR-03 查詢單一訂餐團

**角色：** 全體使用者  

**API：**
```
GET /api/order-groups/{groupId}
```

---

### FR-04 更新訂餐團資訊

**角色：** 開團者  

**需求說明：**
- 僅限訂餐團狀態為 OPEN
- 可更新菜單圖片與結單時間
- 系統需記錄最後更新時間

**API：**
```
PUT /api/order-groups/{groupId}
```

**Request Body：**
```json
{
  "deadline": "2025-12-14T12:00:00",
  "menuImageUrl": "https://example.com/new-menu.jpg"
}
```

---

### FR-05 結單訂餐團

**角色：** 開團者 / 系統  

**需求說明：**
- 開團者可手動結單
- 系統於超過結單時間時自動結單
- 結單後不可再異動點餐內容

**API：**
```
POST /api/order-groups/{groupId}/close
```

---

## 3. 點餐管理（Order Items Management）

### FR-06 新增點餐內容

**角色：** 點餐同仁  

**需求說明：**
- 僅限結單前新增
- 便當類型同一人僅限一筆
- 小吃類型可新增多筆

**API：**
```
POST /api/order-items
```

**Request Body：**
```json
{
  "groupId": 1,
  "userName": "李小華",
  "itemName": "排骨便當",
  "itemType": "MEAL",
  "price": 100
}
```

---

### FR-07 查詢訂餐團點餐清單

**角色：** 全體使用者  

**API：**
```
GET /api/order-items?groupId=1
```

---

### FR-08 修改點餐內容

**角色：** 點餐同仁  

**需求說明：**
- 僅可修改自己新增的點餐內容
- 僅限結單前

**API：**
```
PUT /api/order-items/{itemId}
```

**Request Body：**
```json
{
  "itemName": "雞腿便當",
  "price": 110
}
```

---

### FR-09 刪除點餐內容

**角色：** 點餐同仁  

**需求說明：**
- 僅限結單前刪除

**API：**
```
DELETE /api/order-items/{itemId}
```

---

## 4. 統計與報表（Summary）

### FR-10 查詢訂餐統計結果

**角色：** 開團者 / 點餐同仁  

**需求說明：**
- 系統即時計算各點餐人金額與總金額
- 統計結果僅供檢視

**API：**
```
GET /api/order-summary?groupId=1
```

**Response 範例：**
```json
{
  "totalAmount": 850,
  "byUser": [
    {
      "userName": "李小華",
      "amount": 160,
      "items": [
        { "itemName": "乾麵", "price": 60 },
        { "itemName": "湯", "price": 100 }
      ]
    }
  ]
}
```

---

## 5. 系統防呆與狀態控管

### FR-11 結單時間控管
- API 層需檢查目前時間是否超過結單時間
- 超過結單時間，禁止新增、修改、刪除點餐內容

### FR-12 訂餐團狀態控管

| 狀態 | 允許行為 |
|------|----------|
| OPEN | 新增 / 修改 / 刪除點餐 |
| CLOSED | 僅可查詢 |
| CANCELLED | 僅顯示，不可操作 |

---

## 6. FR 與 API 對照總表

| FR 編號 | 功能 | API |
|--------|------|-----|
| FR-01 | 建立訂餐團 | POST /api/order-groups |
| FR-02 | 查詢訂餐團清單 | GET /api/order-groups |
| FR-03 | 查詢訂餐團 | GET /api/order-groups/{id} |
| FR-04 | 更新訂餐團 | PUT /api/order-groups/{id} |
| FR-05 | 結單訂餐團 | POST /api/order-groups/{id}/close |
| FR-06 | 新增點餐 | POST /api/order-items |
| FR-07 | 查詢點餐 | GET /api/order-items |
| FR-08 | 修改點餐 | PUT /api/order-items/{id} |
| FR-09 | 刪除點餐 | DELETE /api/order-items/{id} |
| FR-10 | 金額統計 | GET /api/order-summary |

---

## 7. 備註

本文件所列 API 為設計規格，實際實作時可依 Cloudflare Workers 架構調整路徑與參數形式。
