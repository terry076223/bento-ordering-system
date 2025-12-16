// Cloudflare Pages Functions API
interface Env {
  DB: D1Database;
}

export const onRequest: PagesFunction<Env> = async (context) => {
  const { request, env } = context;
  const url = new URL(request.url);
  const path = url.pathname.replace('/api/', '');
  const method = request.method;

  const headers = {
    'Access-Control-Allow-Origin': '*',
    'Access-Control-Allow-Methods': 'GET, POST, PUT, DELETE, OPTIONS',
    'Access-Control-Allow-Headers': 'Content-Type',
    'Content-Type': 'application/json'
  };

  if (method === 'OPTIONS') {
    return new Response(null, { headers });
  }

  try {
    if (path === 'health' && method === 'GET') {
      return new Response(JSON.stringify({ status: 'ok', timestamp: new Date().toISOString() }), { headers });
    }

    if (path === 'order-groups' && method === 'POST') {
      const body: any = await request.json();
      const orderDate = new Date(body.deadline).toISOString().split('T')[0];
      const result = await env.DB.prepare(
        'INSERT INTO order_groups (title, uploader_name, order_date, deadline, menu_image_url, status) VALUES (?, ?, ?, ?, ?, ?)'
      ).bind(body.title, body.uploaderName, orderDate, body.deadline, body.menuImageUrl || null, 'OPEN').run();
      const group = await env.DB.prepare('SELECT * FROM order_groups WHERE id = ?').bind(result.meta.last_row_id).first();
      return new Response(JSON.stringify(group), { headers, status: 201 });
    }

    if (path === 'order-groups' && method === 'GET') {
      let query = 'SELECT * FROM order_groups WHERE 1=1';
      const params: string[] = [];
      const status = url.searchParams.get('status');
      const date = url.searchParams.get('date');
      if (status) { query += ' AND status = ?'; params.push(status); }
      if (date) { query += ' AND order_date = ?'; params.push(date); }
      query += ' ORDER BY created_at DESC';
      const stmt = env.DB.prepare(query);
      const result = await (params.length > 0 ? stmt.bind(...params) : stmt).all();
      return new Response(JSON.stringify(result.results || []), { headers });
    }

    if (path.match(/^order-groups\/\d+$/) && method === 'GET') {
      const id = path.split('/')[1];
      const group = await env.DB.prepare('SELECT * FROM order_groups WHERE id = ?').bind(id).first();
      if (!group) return new Response(JSON.stringify({ error: 'Not found' }), { headers, status: 404 });
      return new Response(JSON.stringify(group), { headers });
    }

    if (path.match(/^order-groups\/\d+\/close$/) && method === 'POST') {
      const id = path.split('/')[1];
      await env.DB.prepare("UPDATE order_groups SET status = 'CLOSED', updated_at = datetime('now') WHERE id = ?").bind(id).run();
      const updated = await env.DB.prepare('SELECT * FROM order_groups WHERE id = ?').bind(id).first();
      return new Response(JSON.stringify(updated), { headers });
    }

    if (path === 'order-items' && method === 'POST') {
      const body: any = await request.json();
      const group: any = await env.DB.prepare('SELECT status FROM order_groups WHERE id = ?').bind(body.orderGroupId).first();
      if (!group) return new Response(JSON.stringify({ error: 'Order group not found' }), { headers, status: 404 });
      if (group.status !== 'OPEN') return new Response(JSON.stringify({ error: 'Cannot add items to closed group' }), { headers, status: 400 });
      const result = await env.DB.prepare(
        'INSERT INTO order_items (order_group_id, user_name, item_name, item_type, price) VALUES (?, ?, ?, ?, ?)'
      ).bind(body.orderGroupId, body.userName, body.itemName, body.itemType, body.price).run();
      const item = await env.DB.prepare('SELECT * FROM order_items WHERE id = ?').bind(result.meta.last_row_id).first();
      return new Response(JSON.stringify(item), { headers, status: 201 });
    }

    if (path.match(/^order-groups\/\d+\/items$/) && method === 'GET') {
      const groupId = path.split('/')[1];
      const result = await env.DB.prepare('SELECT * FROM order_items WHERE order_group_id = ? ORDER BY created_at ASC').bind(groupId).all();
      return new Response(JSON.stringify(result.results || []), { headers });
    }

    if (path.match(/^order-groups\/\d+\/summary$/) && method === 'GET') {
      const groupId = path.split('/')[1];
      const group = await env.DB.prepare('SELECT * FROM order_groups WHERE id = ?').bind(groupId).first();
      if (!group) return new Response(JSON.stringify({ error: 'Not found' }), { headers, status: 404 });
      const items = await env.DB.prepare(
        'SELECT item_name, item_type, price, COUNT(*) as quantity, SUM(price) as subtotal FROM order_items WHERE order_group_id = ? GROUP BY item_name, item_type, price'
      ).bind(groupId).all();
      const users = await env.DB.prepare(
        'SELECT user_name, COUNT(*) as item_count, SUM(price) as total_price FROM order_items WHERE order_group_id = ? GROUP BY user_name'
      ).bind(groupId).all();
      const total: any = await env.DB.prepare('SELECT COALESCE(SUM(price), 0) as total FROM order_items WHERE order_group_id = ?').bind(groupId).first();
      return new Response(JSON.stringify({
        group, items: items.results || [], users: users.results || [], totalAmount: total?.total || 0,
        totalItems: (users.results || []).reduce((sum: number, u: any) => sum + (u.item_count || 0), 0)
      }), { headers });
    }

    if (path.match(/^order-items\/\d+$/) && method === 'PUT') {
      const itemId = path.split('/')[1];
      const body: any = await request.json();
      const item: any = await env.DB.prepare('SELECT oi.*, og.status FROM order_items oi JOIN order_groups og ON oi.order_group_id = og.id WHERE oi.id = ?').bind(itemId).first();
      if (!item) return new Response(JSON.stringify({ error: '找不到點餐項目' }), { headers, status: 404 });
      if (item.status !== 'OPEN') return new Response(JSON.stringify({ error: '訂餐團已結單，無法編輯' }), { headers, status: 400 });
      await env.DB.prepare("UPDATE order_items SET item_name = ?, price = ?, updated_at = datetime('now') WHERE id = ?")
        .bind(body.itemName || item.item_name, body.price || item.price, itemId).run();
      const updated = await env.DB.prepare('SELECT * FROM order_items WHERE id = ?').bind(itemId).first();
      return new Response(JSON.stringify(updated), { headers });
    }

    if (path.match(/^order-items\/\d+$/) && method === 'DELETE') {
      const itemId = path.split('/')[1];
      const item: any = await env.DB.prepare('SELECT oi.*, og.status FROM order_items oi JOIN order_groups og ON oi.order_group_id = og.id WHERE oi.id = ?').bind(itemId).first();
      if (!item) return new Response(JSON.stringify({ error: '找不到點餐項目' }), { headers, status: 404 });
      if (item.status !== 'OPEN') return new Response(JSON.stringify({ error: '訂餐團已結單，無法刪除' }), { headers, status: 400 });
      await env.DB.prepare('DELETE FROM order_items WHERE id = ?').bind(itemId).run();
      return new Response(JSON.stringify({ success: true, message: '刪除成功' }), { headers });
    }

    return new Response(JSON.stringify({ error: 'Not found' }), { headers, status: 404 });
  } catch (error: any) {
    console.error('Error:', error);
    return new Response(JSON.stringify({ error: error.message }), { headers, status: 500 });
  }
};
