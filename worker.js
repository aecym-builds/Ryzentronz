// Ryzentronz anonymous install/open counter (once per device, first open).
// Deploy: create a KV namespace, put its id in wrangler.toml, run `wrangler deploy`.
// Then set EP in index.html to https://<your-worker>/ping
// Read counts: GET /count            -> {total, today}
//              GET /count?date=2026-12-18 -> {date, count}
// Dates are IST (Asia/Kolkata) buckets.

function istDate(now) {
  return new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Asia/Kolkata', year: 'numeric', month: '2-digit', day: '2-digit'
  }).format(now);
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    const cors = {
      'Access-Control-Allow-Origin': '*',
      'Access-Control-Allow-Methods': 'GET,POST,OPTIONS',
      'Access-Control-Allow-Headers': 'Content-Type',
      'Content-Type': 'application/json'
    };
    if (request.method === 'OPTIONS') return new Response(null, { headers: cors });

    if (url.pathname === '/ping' && request.method === 'POST') {
      const today = istDate(new Date());
      const total = parseInt(await env.COUNTS.get('total') || '0', 10) + 1;
      const dayKey = 'day:' + today;
      const day = parseInt(await env.COUNTS.get(dayKey) || '0', 10) + 1;
      await env.COUNTS.put('total', String(total));
      await env.COUNTS.put(dayKey, String(day));
      return new Response(JSON.stringify({ ok: true, total, today, day }), { headers: cors });
    }

    if (url.pathname === '/count') {
      const date = url.searchParams.get('date') || istDate(new Date());
      const total = parseInt(await env.COUNTS.get('total') || '0', 10);
      const day = parseInt(await env.COUNTS.get('day:' + date) || '0', 10);
      return new Response(JSON.stringify({ date, count: day, total }), { headers: cors });
    }

    return new Response(JSON.stringify({ error: 'not found' }), { status: 404, headers: cors });
  }
};
