const assert = require("node:assert/strict");
const child = require("node:child_process").spawn(
  process.execPath,
  ["index.js"],
  {
    env: {
      ...process.env,
      DATABASE_URL: "",
      NODE_ENV: "test",
      PORT: "18765",
      DATA_PATH: "memory://",
      ADMIN_PASSWORD: "manager",
      ADMIN_PHONE: "",
      GATE_PHONE: "",
      CUSTOMER_PHONE: "",
      GATE_PASSWORD: "demo",
      CUSTOMER_PASSWORD: "test",
    },
  },
);
child.stderr.pipe(process.stderr);
child.on("exit", (code) => {
  if (code) process.exitCode = 1;
});
async function run() {
  async function api(
    path,
    token = "",
    body,
    status = 200,
    method = body ? "POST" : "GET",
  ) {
    const r = await fetch("http://127.0.0.1:18765" + path, {
      method,
      headers: {
        "content-type": "application/json",
        authorization: "Bearer " + token,
      },
      body: JSON.stringify(body),
    });
    const j = await r.json();
    if (status) assert.equal(r.status, status, path + JSON.stringify(j));
    return j;
  }
  await api("/health");
  await api("/statistics", "", null || undefined, 401);
  const login = async (username, password) =>
    (await api("/auth/login", "", { username, password })).access_token;
  const a = await login("admin", "manager"),
    g = await login("gate", "demo"),
    c = await login("customer", "test");
  await api("/statistics", c, undefined, 403);
  const event = { name: "Tú", capacity: 2, price_vnd: 15000 };
  await api("/events", g, event, 403);
  const { id: event_id } = await api("/events", a, event, 201);
  await api("/events/" + event_id, a, event, 200, "PUT");
  const ticket_type_id = (await api("/events")).events[0].ticket_types[0].id;
  const orders = await Promise.all(
    [1, 2, 3].map(() => api("/orders", c, { event_id, ticket_type_id }, 0)),
  );
  assert.equal(orders.filter((o) => o.detail === "HET_VE").length, 1);
  const tickets = (await api("/my-tickets", c)).tickets.filter(
    (t) => t.event_id === event_id,
  );
  assert.equal(tickets.length, 2);
  assert.equal(
    (await api("/soat-ve/tai-truoc?event_id=" + event_id, g)).tickets.length,
    2,
  );
  const scan = () => api("/soat-ve/quet", g, tickets[0]);
  assert.deepEqual(
    (await Promise.all([scan(), scan()])).map((x) => x.result).sort(),
    ["DA_DUNG", "HOP_LE"],
  );
  for (let i = 0; i < 2; i++)
    assert.equal(
      (
        await api("/soat-ve/dong-bo", g, {
          scans: [
            {
              ma_ve: tickets[1].qr_token,
              su_kien_id: event_id,
              ma_lan_quet: "a83e6670-1349-47c5-809e-034fd1663c51",
              thoi_gian_quet: 1760000000000,
              cong: "A",
            },
          ],
        })
      ).results[0].result,
      "HOP_LE",
    );
  assert.equal((await api("/statistics", g)).events[0].checked, 2);
  const seeded = (await api("/statistics", a)).events.filter((e) => e.id <= 10);
  assert.equal(seeded.length, 10);
  assert.equal(
    seeded.reduce((n, e) => n + e.sold, 0),
    500,
  );
  assert.equal(
    seeded.reduce((n, e) => n + e.checked, 0),
    350,
  );
  const zone = await api(
    "/khu-vuc",
    a,
    { su_kien_id: event_id, ten_khu: "B" },
    201,
  );
  const seat = await api(
    "/ghe",
    a,
    { khu_vuc_id: zone.id, hang: "A", so_ghe: "2" },
    201,
  );
  await api("/ghe/" + seat.id, a, { trang_thai: "KHOA" }, 200, "PUT");
  await api("/ghe/" + seat.id, a, undefined, 200, "DELETE");
  await api("/khu-vuc/" + zone.id, a, undefined, 200, "DELETE");
  const type = await api(
    "/loai-ve",
    a,
    { su_kien_id: event_id, ten: "VIP", gia: 1, so_luong: 1 },
    201,
  );
  await api("/loai-ve/" + type.id, a, undefined, 200, "DELETE");
  await api("/events/" + event_id, a, undefined, 200, "DELETE");
  await api("/orders", c, { event_id, ticket_type_id }, 409);
  assert.equal((await api("/statistics",a)).events[0].revenue_vnd,30000);assert.equal((await api("/events")).events[0].revenue_vnd,undefined);
  console.log("PASS");
}
const timer = setTimeout(() => {
  child.kill();
  process.exitCode = 1;
}, 120000);
child.stdout.on("data", function ready(data) {
  if (data.toString().includes("Express ready"))
    run().finally(() => {
      clearTimeout(timer);
      child.kill();
    });
});
