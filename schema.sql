-- 訂便當系統 Schema
-- 適用：Cloudflare D1 (SQLite)

PRAGMA foreign_keys = ON;

-- =========================
-- 訂餐團主檔
-- =========================
CREATE TABLE IF NOT EXISTS order_groups (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,                 -- 訂餐團名稱（午餐便當 / 下午茶）
    uploader_name TEXT NOT NULL,          -- 開團者姓名
    order_date TEXT NOT NULL,             -- 訂餐日期 YYYY-MM-DD
    deadline TEXT NOT NULL,               -- 結單時間 ISO8601
    menu_image_url TEXT,                  -- 菜單圖片 URL
    status TEXT NOT NULL DEFAULT 'OPEN',  -- OPEN / CLOSED / CANCELLED
    menu_updated_at TEXT,                 -- 菜單最後更新時間
    created_at TEXT NOT NULL DEFAULT (datetime('now')),
    updated_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- =========================
-- 點餐明細
-- =========================
CREATE TABLE IF NOT EXISTS order_items (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    order_group_id INTEGER NOT NULL,      -- 所屬訂餐團
    user_name TEXT NOT NULL,              -- 點餐人姓名
    item_name TEXT NOT NULL,              -- 餐點名稱
    item_type TEXT NOT NULL,              -- MEAL / SNACK
    price INTEGER NOT NULL,               -- 價錢
    created_at TEXT NOT NULL DEFAULT (datetime('now')),
    updated_at TEXT NOT NULL DEFAULT (datetime('now')),

    FOREIGN KEY (order_group_id)
        REFERENCES order_groups(id)
        ON DELETE CASCADE
);

-- =========================
-- Indexes
-- =========================
CREATE INDEX IF NOT EXISTS idx_order_groups_date
ON order_groups(order_date);

CREATE INDEX IF NOT EXISTS idx_order_groups_status
ON order_groups(status);

CREATE INDEX IF NOT EXISTS idx_order_items_group
ON order_items(order_group_id);

CREATE INDEX IF NOT EXISTS idx_order_items_user
ON order_items(user_name);

-- =========================
-- Trigger: 自動更新 updated_at
-- =========================
CREATE TRIGGER IF NOT EXISTS trg_order_groups_updated
AFTER UPDATE ON order_groups
FOR EACH ROW
BEGIN
    UPDATE order_groups
    SET updated_at = datetime('now')
    WHERE id = OLD.id;
END;

CREATE TRIGGER IF NOT EXISTS trg_order_items_updated
AFTER UPDATE ON order_items
FOR EACH ROW
BEGIN
    UPDATE order_items
    SET updated_at = datetime('now')
    WHERE id = OLD.id;
END;

-- =========================
-- Seed Data（可選）
-- =========================
INSERT INTO order_groups
(title, uploader_name, order_date, deadline, status)
VALUES
('今日午餐便當', '系統測試', date('now'), datetime('now', '+2 hours'), 'OPEN');
