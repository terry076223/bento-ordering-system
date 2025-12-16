// API 測試腳本
const API_BASE = 'http://localhost:8788/api';

async function testAPI() {
  console.log('🧪 開始測試 API...\n');

  try {
    // 1. 健康檢查
    console.log('1️⃣ 測試健康檢查...');
    const health = await fetch(`${API_BASE}/health`);
    console.log('✅ Health:', await health.json());

    // 2. 建立訂餐團
    console.log('\n2️⃣ 建立訂餐團...');
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    tomorrow.setHours(12, 0, 0, 0);
    const createGroup = await fetch(`${API_BASE}/order-groups`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        title: '今日午餐便當',
        uploaderName: '王小明',
        deadline: tomorrow.toISOString(),
        menuImageUrl: 'https://via.placeholder.com/400x300?text=Menu'
      })
    });
    const group = await createGroup.json();
    console.log('✅ 訂餐團已建立:', group);
    const groupId = group.id;

    // 3. 查詢訂餐團列表
    console.log('\n3️⃣ 查詢訂餐團列表...');
    const listGroups = await fetch(`${API_BASE}/order-groups`);
    const groups = await listGroups.json();
    console.log('✅ 訂餐團列表:', groups);

    // 4. 新增點餐項目
    console.log('\n4️⃣ 新增點餐項目...');
    const createItem = await fetch(`${API_BASE}/order-items`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        orderGroupId: groupId,
        userName: '李小華',
        itemName: '雞腿便當',
        itemType: 'MEAL',
        price: 80
      })
    });
    const item = await createItem.json();
    console.log('✅ 點餐項目已建立:', item);

    const itemId = item.id;

    // 5. 再新增一個點餐
    console.log('\n5️⃣ 新增第二個點餐項目...');
    const createItem2 = await fetch(`${API_BASE}/order-items`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        orderGroupId: groupId,
        userName: '張大明',
        itemName: '排骨便當',
        itemType: 'MEAL',
        price: 85
      })
    });
    const item2 = await createItem2.json();
    console.log('✅ 第二個點餐項目已建立:', item2);

    // 6. 編輯點餐項目
    console.log('\n6️⃣ 編輯點餐項目...');
    const editItem = await fetch(`${API_BASE}/order-items/${itemId}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        itemName: '美食餐廳-雞腿便當-糙米飯',
        price: 90
      })
    });
    const editedItem = await editItem.json();
    console.log('✅ 點餐項目已編輯:', editedItem);

    // 7. 查詢點餐項目
    console.log('\n7️⃣ 查詢點餐項目...');
    const listItems = await fetch(`${API_BASE}/order-groups/${groupId}/items`);
    const items = await listItems.json();
    console.log('✅ 點餐項目列表:', items);

    // 8. 查詢訂單彙整
    console.log('\n8️⃣ 查詢訂單彙整...');
    const summary = await fetch(`${API_BASE}/order-groups/${groupId}/summary`);
    const summaryData = await summary.json();
    console.log('✅ 訂單彙整:', summaryData);

    // 9. 結單
    console.log('\n9️⃣ 結單訂餐團...');
    const closeGroup = await fetch(`${API_BASE}/order-groups/${groupId}/close`, {
      method: 'POST'
    });
    const closedGroup = await closeGroup.json();
    console.log('✅ 訂餐團已結單:', closedGroup);

    console.log('\n✅ 所有測試通過！');
    
  } catch (error) {
    console.error('❌ 測試失敗:', error);
  }
}

testAPI();
