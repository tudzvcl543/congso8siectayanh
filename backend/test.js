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
      GATE_PASSWORD: "demo",
      CUSTOMER_PASSWORD: "test",
    },
  },
);
child.stderr.pipe(process.stderr);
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
  const g = await login("gate", "demo"),
    c = await login("customer", "test");
  await api("/statistics", c, undefined, 403);
  const event = { name: "Tú", capacity: 2, price_vnd: 15000 };
  const { id: event_id } = await api("/events", g, event, 201);
  await api("/events/" + event_id, g, event, 200, "PUT");
  const orders = await Promise.all(
    [1, 2, 3].map(() => api("/orders", c, { event_id, ticket_type_id: 1 }, 0)),
  );
  assert.equal(orders.filter((o) => o.detail === "HET_VE").length, 1);
  const { tickets } = await api("/my-tickets", c);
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
          scans: [{ ...tickets[1], scan_id: "test-001" }],
        })
      ).results[0].result,
      "HOP_LE",
    );
  assert.equal((await api("/statistics", g)).events[0].checked, 2);
  console.log("PASS");
}
const timer = setTimeout(() => {
  child.kill();
  process.exitCode = 1;
}, 45000);
child.stdout.on("data", function ready(data) {
  if (data.toString().includes("Express ready"))
    run().finally(() => {
      clearTimeout(timer);
      child.kill();
    });
});
