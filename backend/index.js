const express = require("express"),
  jwt = require("jsonwebtoken"),
  swagger = require("swagger-ui-express");
const random = () =>
  require("node:crypto").randomBytes(32).toString("base64url");
const env = process.env,
  remote = !!env.DATABASE_URL,
  prod = env.NODE_ENV === "production";
if (
  prod &&
  (!remote ||
    !env.GATE_PASSWORD ||
    !env.CUSTOMER_PASSWORD ||
    !(env.JWT_SECRET?.length >= 32))
)
  throw Error("Missing deployment settings");
const passwords = {
    gate: env.GATE_PASSWORD || random().slice(0, 12),
    customer: env.CUSTOMER_PASSWORD || random().slice(0, 12),
  },
  secret = env.JWT_SECRET || random();
const db = remote
  ? new (require("pg").Pool)({
      connectionString: env.DATABASE_URL,
      ssl: { rejectUnauthorized: true },
    })
  : new (require("@electric-sql/pglite").PGlite)(env.DATA_PATH || "./data");
async function tx(fn) {
  const run = async (c) => {
    const q = async (sql, ...args) => (await c.query(sql, args)).rows;
    await q("SET LOCAL search_path TO cong08");
    return fn(q);
  };
  if (!remote) return db.transaction(run);
  const c = await db.connect();
  try {
    await c.query("BEGIN");
    const result = await run(c);
    await c.query("COMMIT");
    return result;
  } catch (e) {
    await c.query("ROLLBACK");
    throw e;
  } finally {
    c.release();
  }
}
function check(ok, status = 422, detail = "DU_LIEU_KHONG_HOP_LE") {
  if (!ok) throw Object.assign(Error(detail), { status, detail });
}
const id = (n) => Number.isInteger(n) && n > 0 && n <= 2147483647;
const app = express(),
  paths = {};
app.use(express.json({ limit: "512kb" }));
app.use("/assets", express.static("static"));
app.get("/", (r, s) => s.sendFile(__dirname + "/static/index.html"));
app.get("/health", async (r, s) => {
  await tx((q) => q("SELECT 1 FROM accounts LIMIT 1"));
  s.json({
    status: "ok",
    backend: "Node.js + Express",
    database: remote ? "PostgreSQL" : "PGlite",
  });
});
app.use(
  "/auth/login",
  require("express-rate-limit").rateLimit({ windowMs: 60000, limit: 30 }),
);
function route(method, path, role, fn, example, status = 200) {
  const params = path.includes(":id")
    ? [{ in: "path", name: "id", required: true, schema: { type: "integer" } }]
    : path.endsWith("tai-truoc")
      ? [
          {
            in: "query",
            name: "event_id",
            required: true,
            schema: { type: "integer" },
          },
        ]
      : [];
  const doc = (paths[path.replace(":id", "{id}")] ??= {});
  doc[method] = {
    summary: role || "Public",
    parameters: params,
    security: role ? [{ Bearer: [] }] : [],
    responses: { [status]: { description: "OK" } },
    requestBody: example
      ? {
          content: {
            "application/json": { schema: { type: "object" }, example },
          },
        }
      : undefined,
  };
  app[method](path, async (r, s) => {
    let uid;
    if (role) {
      let user;
      try {
        user = jwt.verify(
          (r.headers.authorization || "").replace(/^Bearer /i, ""),
          secret,
          { algorithms: ["HS256"] },
        );
      } catch {
        check(false, 401, "TOKEN_INVALID");
      }
      check(user.role === role, 403, "FORBIDDEN");
      uid = user.uid;
    }
    s.status(status).json(await tx((q) => fn(q, r.body || {}, uid, r)));
  });
}
route(
  "post",
  "/auth/login",
  null,
  async (q, b) => {
    check(
      typeof b.username === "string" &&
        Object.hasOwn(passwords, b.username) &&
        passwords[b.username] === b.password,
      401,
      "LOGIN_FAILED",
    );
    const [{ id: uid, role }] = await q(
      "SELECT id,role FROM accounts WHERE username=$1",
      b.username,
    );
    return {
      access_token: jwt.sign({ uid, role }, secret, { expiresIn: "8h" }),
      role,
      token_type: "bearer",
    };
  },
  { username: "gate", password: "" },
);
async function list(q) {
  const events = await q(
    "SELECT e.id,e.name,e.price_vnd,e.capacity,count(t.id)::int sold,coalesce(sum(t.used),0)::int checked,(capacity-count(t.id))::int remaining FROM events e LEFT JOIN inventory t ON e.id=t.event_id GROUP BY e.id ORDER BY e.id DESC",
  );
  for (const e of events)
    e.ticket_types = [{ id: 1, name: "Vé thường", price_vnd: e.price_vnd }];
  return { events };
}
route("get", "/events", null, list);
route("get", "/statistics", "gate", list);
async function lock(q, n) {
  check(id(n));
  const [event] = await q("SELECT * FROM events WHERE id=$1 FOR UPDATE", n);
  check(event, 404, "KHONG_CO_SU_KIEN");
  const [{ sold }] = await q(
    "SELECT count(*)::int sold FROM orders WHERE event_id=$1",
    n,
  );
  return { ...event, sold };
}
function fields(b) {
  check(
    typeof b.name === "string" &&
      b.name.trim() &&
      b.name.length <= 100 &&
      id(b.capacity) &&
      b.capacity <= 100000 &&
      Number.isInteger(b.price_vnd) &&
      b.price_vnd >= 0 &&
      b.price_vnd <= 1e8,
  );
  return [b.name.trim(), b.capacity, b.price_vnd];
}
const sample = { name: "Concert", capacity: 10, price_vnd: 50000 };
route(
  "post",
  "/events",
  "gate",
  async (q, b, u) =>
    (
      await q(
        "INSERT INTO events(name,capacity,price_vnd,manager) VALUES($1,$2,$3,$4) RETURNING id",
        ...fields(b),
        u,
      )
    )[0],
  sample,
  201,
);
route(
  "put",
  "/events/:id",
  "gate",
  async (q, b, u, r) => {
    const n = +r.params.id,
      args = fields(b);
    check((await lock(q, n)).sold <= b.capacity, 409, "QUA_SO_CHO");
    await q(
      "UPDATE events SET name=$1,capacity=$2,price_vnd=$3 WHERE id=$4",
      ...args,
      n,
    );
    return { id: n };
  },
  sample,
);
route(
  "post",
  "/orders",
  "customer",
  async (q, b, u) => {
    check(
      b.ticket_type_id === 1 && (b.quantity === undefined || b.quantity === 1),
    );
    const e = await lock(q, b.event_id);
    check(e.sold < e.capacity, 409, "HET_VE");
    const [{ id: order_id }] = await q(
      "INSERT INTO orders(customer,event_id,total_vnd) VALUES($1,$2,$3) RETURNING id",
      u,
      e.id,
      e.price_vnd,
    );
    const [t] = await q(
      "INSERT INTO tickets(order_id,type_id,qr_token) VALUES($1,1,$2) RETURNING id,qr_token",
      order_id,
      random(),
    );
    return {
      order_id,
      total_vnd: e.price_vnd,
      tickets: [{ ...t, event_id: e.id }],
    };
  },
  { event_id: 1, ticket_type_id: 1, quantity: 1 },
  201,
);
route("get", "/my-tickets", "customer", async (q, b, u) => ({
  tickets: await q(
    "SELECT t.id,t.event_id,t.qr_token,t.used,e.name FROM inventory t JOIN events e ON e.id=t.event_id WHERE customer=$1 ORDER BY t.id DESC",
    u,
  ),
}));
route("get", "/soat-ve/tai-truoc", "gate", async (q, b, u, r) => {
  const event_id = +r.query.event_id;
  await lock(q, event_id);
  return {
    event_id,
    tickets: await q(
      "SELECT id,event_id,qr_token,used FROM inventory WHERE event_id=$1",
      event_id,
    ),
  };
});
async function scan(q, b, u, offline) {
  check(
    id(b?.event_id) &&
      typeof b.qr_token === "string" &&
      b.qr_token.length > 0 &&
      b.qr_token.length <= 256,
  );
  const [t] = await q("SELECT * FROM inventory WHERE qr_token=$1", b.qr_token);
  if (!t) {
    check(offline, 404, "VE_KHONG_TON_TAI");
    return { result: "VE_KHONG_TON_TAI" };
  }
  if (t.event_id !== b.event_id) return { result: "SAI_SU_KIEN" };
  const ticket_id = t.id;
  if (offline) {
    const [old] = await q(
      "SELECT ticket_id FROM receipts WHERE scan_id=$1",
      b.scan_id,
    );
    if (old)
      return {
        ticket_id,
        result: old.ticket_id === ticket_id ? "HOP_LE" : "TRUNG_MA_DONG_BO",
      };
  }
  const [added] = await q(
    "INSERT INTO checkins VALUES($1,$2,now()) ON CONFLICT DO NOTHING RETURNING ticket_id",
    ticket_id,
    u,
  );
  if (added && offline)
    await q("INSERT INTO receipts VALUES($1,$2)", b.scan_id, ticket_id);
  return { ticket_id, result: added ? "HOP_LE" : "DA_DUNG" };
}
const qr = { event_id: 1, qr_token: "QR" };
for (const path of ["/soat-ve/quet", "/check-ins"])
  route("post", path, "gate", (q, b, u) => scan(q, b, u, false), qr);
route(
  "post",
  "/soat-ve/dong-bo",
  "gate",
  async (q, b, u) => {
    check(Array.isArray(b.scans) && b.scans.length && b.scans.length <= 500);
    await q("LOCK TABLE receipts IN SHARE ROW EXCLUSIVE MODE");
    const results = [];
    for (const x of b.scans) {
      check(
        typeof x?.scan_id === "string" &&
          x.scan_id.length >= 8 &&
          x.scan_id.length <= 80,
      );
      results.push({ scan_id: x.scan_id, ...(await scan(q, x, u, true)) });
    }
    return { results };
  },
  { scans: [{ ...qr, scan_id: "demo-001" }] },
);
app.use(
  "/docs",
  swagger.serve,
  swagger.setup({
    openapi: "3.0.3",
    info: { title: "Cổng 08", version: "2.0" },
    paths,
    components: {
      securitySchemes: {
        Bearer: { type: "http", scheme: "bearer", bearerFormat: "JWT" },
      },
    },
  }),
);
app.use((e, r, s, next) => {
  if (!e.detail) console.error(e.code || e.name);
  s.status(e.status || 500).json({ detail: e.detail || "REQUEST_ERROR" });
});
async function start() {
  if (!remote) await db.exec(require("fs").readFileSync("schema.sql", "utf8"));
  await tx((q) => q("SELECT 1 FROM accounts LIMIT 1"));
  const port = Number(env.PORT || 8000);
  app.listen(port, prod ? "0.0.0.0" : "127.0.0.1", () => {
    if (!prod)
      console.log(
        "gate:",
        passwords.gate,
        "\ncustomer:",
        passwords.customer,
        "\nhttp://127.0.0.1:" + port,
      );
    console.log("Node.js + Express ready", port);
  });
}
start().catch((e) => {
  console.error(e.message);
  process.exit(1);
});
