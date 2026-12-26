const express = require("express"),
  jwt = require("jsonwebtoken"),
  swagger = require("swagger-ui-express");
const random = () =>
  require("node:crypto").randomBytes(32).toString("base64url");
const env = process.env,
  demoSocket = !env.DATABASE_URL && env.DEMO_SOCKET,
  remote = !!(env.DATABASE_URL || demoSocket),
  prod = env.NODE_ENV === "production";
if (
  (prod || remote) &&
  (!remote ||
    !env.ADMIN_PASSWORD ||
    !env.GATE_PASSWORD ||
    !env.CUSTOMER_PASSWORD ||
    !(env.JWT_SECRET?.length >= 32))
)
  throw Error("Missing deployment settings");
const passwords = {
    admin: env.ADMIN_PASSWORD || random().slice(0, 12),
    gate: env.GATE_PASSWORD || random().slice(0, 12),
    customer: env.CUSTOMER_PASSWORD || random().slice(0, 12),
  },
  secret = env.JWT_SECRET || random();
const db = remote
  ? new (require("pg").Pool)(demoSocket ? {host: demoSocket, user:"postgres", database:"postgres"} : {
      connectionString: env.DATABASE_URL,
      ssl: { rejectUnauthorized: true },
    })
  : new (require("@electric-sql/pglite").PGlite)(env.DATA_PATH || "./data");
async function tx(fn) {
  const run = async (c) => {
    const q = async (sql, ...args) => (await c.query(sql, args)).rows;
    await q("SET LOCAL search_path TO public");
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
  await tx((q) => q("SELECT 1 FROM nguoi_dung LIMIT 1"));
  s.json({
    status: "ok",
    demo: "CONG08-11-LIVE",
    storage: demoSocket ? "temporary" : remote ? "external" : "local",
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
      check(
        user.role === role || (role === "gate" && user.role === "admin"),
        403,
        "FORBIDDEN",
      );
      uid = user.uid;
      r.account = user.role;
    }
    s.status(status).json(
      await tx(async (q) => {
        if (uid)
          check(
            (await account(q, r.account))?.uid === uid,
            401,
            "LOGIN_REQUIRED",
          );
        return fn(q, r.body || {}, uid, r);
      }),
    );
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
    const role = b.username;
    const row = await account(q, role);
    check(row, 401, "LOGIN_FAILED");
    const { uid, vai_tro } = row;
    return {
      access_token: jwt.sign({ uid, role }, secret, { expiresIn: "8h" }),
      role,
      vai_tro,
      token_type: "bearer",
    };
  },
  { username: "gate", password: "" },
);
const roles = { admin: "QUAN_TRI", gate: "NHAN_VIEN", customer: "KHACH_HANG" };
async function account(q, role) {
  const phone =
    env[role.toUpperCase() + "_PHONE"] ||
    ((!remote || demoSocket) &&
      { admin: "0900000001", gate: "0900000002", customer: "0900000007" }[
        role
      ]);
  return (
    await q(
      "SELECT id::text uid,vai_tro FROM nguoi_dung WHERE so_dien_thoai=$1 AND vai_tro=$2",
      phone || "",
      roles[role],
    )
  )[0];
}
async function list(q, b, u, r) {
  const events = await q(
    `SELECT s.*,s.id::float8 id,s.ten name,CASE WHEN $1 THEN (SELECT coalesce(sum(tong_tien),0)::float8 FROM don_ve WHERE su_kien_id=s.id AND trang_thai='DA_THANH_TOAN') END revenue_vnd,(SELECT count(*)::int FROM ve v JOIN loai_ve l ON l.id=v.loai_ve_id WHERE l.su_kien_id=s.id AND v.trang_thai='DA_SU_DUNG') checked FROM su_kien s WHERE $1 OR trang_thai<>'NHAP' ORDER BY s.id DESC`,
    !!u,
  );
  const types = await q(
    "SELECT su_kien_id::float8 event_id,id::float8 id,ten name,gia::float8 price_vnd,so_luong capacity,da_ban sold FROM loai_ve ORDER BY id",
  );
  for (const e of events) {
    if(!u) delete e.revenue_vnd;
    e.ticket_types = types.filter((t) => t.event_id === e.id);
    e.price_vnd = e.ticket_types[0]?.price_vnd || 0;
    for (const field of ["capacity", "sold"])
      e[field] = e.ticket_types.reduce((n, t) => n + t[field], 0);
    e.remaining = e.capacity - e.sold;
  }
  return { events };
}
route("get", "/events", null, list);
route("get", "/statistics", "gate", list);
const sample = {
  name: "Concert",
  capacity: 100,
  price_vnd: 50000,
  dia_diem: "Hội trường",
};
async function event(q, b, u, r) {
  const n = +r.params.id,
    edit = r.method === "PUT";
  const old = edit
    ? (await q("SELECT * FROM su_kien WHERE id=$1 FOR UPDATE", n))[0]
    : {};
  check(old, 404, "KHONG_CO_SU_KIEN");
  const e = { ...old, ...b },
    name = b.name ?? e.ten;
  check(typeof name === "string" && name.trim());
  const args = [
    name.trim(),
    e.mo_ta,
    e.dia_diem ?? "Chưa cập nhật",
    e.bat_dau ?? new Date(),
    e.ket_thuc ?? new Date(Date.now() + 86400000),
    e.anh_bia,
    e.trang_thai ?? "SAP_DIEN_RA",
  ];
  const [row] = await q(
    edit
      ? "UPDATE su_kien SET ten=$1,mo_ta=$2,dia_diem=$3,bat_dau=$4,ket_thuc=$5,anh_bia=$6,trang_thai=$7 WHERE id=$8 RETURNING id::float8 id"
      : "INSERT INTO su_kien(ten,mo_ta,dia_diem,bat_dau,ket_thuc,anh_bia,trang_thai) VALUES($1,$2,$3,$4,$5,$6,$7) RETURNING id::float8 id",
    ...args,
    ...(edit ? [n] : []),
  );
  if (b.capacity !== undefined || b.price_vnd !== undefined) {
    check(id(b.capacity) && Number.isInteger(b.price_vnd) && b.price_vnd >= 0);
    const types = await q(
      "SELECT id FROM loai_ve WHERE su_kien_id=$1 FOR UPDATE",
      row.id,
    );
    check(types.length <= 1, 409, "SUA_TUNG_LOAI_VE");
    if (types.length)
      await q(
        "UPDATE loai_ve SET so_luong=$1,gia=$2 WHERE id=$3",
        b.capacity,
        b.price_vnd,
        types[0].id,
      );
    else
      await q(
        "INSERT INTO loai_ve(su_kien_id,ten,gia,so_luong) VALUES($1,'Thuong',$2,$3)",
        row.id,
        b.price_vnd,
        b.capacity,
      );
  }
  return row;
}
route("post", "/events", "admin", event, sample, 201);
route("put", "/events/:id", "admin", event, sample);
route("delete", "/events/:id", "admin", async (q, b, u, r) => {
  const [e] = await q(
    "UPDATE su_kien SET trang_thai='DA_HUY' WHERE id=$1 RETURNING id,trang_thai",
    r.params.id,
  );
  check(e, 404, "KHONG_CO_SU_KIEN");
  return e;
});
// SQL identifiers below come exclusively from this fixed map.
for (const [table, example] of Object.entries({
  loai_ve: {
    su_kien_id: 1,
    ten: "VIP 2",
    gia: 250000,
    so_luong: 20,
    mo_ban_luc: null,
    dong_ban_luc: null,
  },
  khu_vuc: { su_kien_id: 1, ten_khu: "B" },
  ghe: { khu_vuc_id: 1, hang: "K", so_ghe: "1", trang_thai: "TRONG" },
})) {
  const path = "/" + table.replace("_", "-"),
    parent = Object.keys(example)[0];
  route("get", path, "admin", async (q, b, u, r) => ({
    items: await q(
      "SELECT * FROM " +
        table +
        " WHERE ($1::bigint IS NULL OR " +
        parent +
        "=$1) ORDER BY id",
      r.query[parent] ?? null,
    ),
  }));
  for (const method of ["post", "put", "delete"]) {
    const add = method === "post";
    route(
      method,
      path + (add ? "" : "/:id"),
      "admin",
      async (q, b, u, r) => {
        const n = +r.params.id;
        if (!add) {
          check(id(n));
          const [old] = await q(
            "SELECT * FROM " + table + " WHERE id=$1 FOR UPDATE",
            n,
          );
          check(old, 404, "NOT_FOUND");
          if (table === "ghe")
            check(
              ["TRONG", "KHOA"].includes(old.trang_thai) &&
                !(
                  await q(
                    "SELECT FROM ve WHERE ghe_id=$1 UNION ALL SELECT FROM giu_cho WHERE ghe_id=$1",
                    n,
                  )
                ).length,
              409,
              "GHE_DA_DUNG",
            );
          if (method === "delete") {
            if (table === "khu_vuc")
              check(
                !(await q("SELECT FROM ghe WHERE khu_vuc_id=$1", n)).length,
                409,
                "CON_GHE",
              );
            if (table === "loai_ve")
              check(
                !old.da_ban &&
                  !(await q("SELECT FROM giu_cho WHERE loai_ve_id=$1", n))
                    .length,
                409,
                "DANG_GIU",
              );
            await q("DELETE FROM " + table + " WHERE id=$1", n);
            return { id: n };
          }
        }
        if (table === "ghe" && b.trang_thai)
          check(["TRONG", "KHOA"].includes(b.trang_thai));
        const keys = Object.keys(example).filter(
          (k) => Object.hasOwn(b, k) && (add || k !== parent),
        );
        check(keys.length);
        const slots = keys.map((k, i) => "$" + (i + 1));
        const sql = add
          ? "INSERT INTO " + table + "(" + keys + ") VALUES(" + slots + ")"
          : "UPDATE " +
            table +
            " SET " +
            keys.map((k, i) => k + "=" + slots[i]) +
            " WHERE id=$" +
            (keys.length + 1);
        return (
          await q(
            sql + " RETURNING *",
            ...keys.map((k) => b[k]),
            ...(add ? [] : [n]),
          )
        )[0];
      },
      method === "delete" ? undefined : example,
      add ? 201 : 200,
    );
  }
}
route(
  "post",
  "/orders",
  "customer",
  async (q, b, u) => {
    check(
      id(b.event_id) &&
        id(b.ticket_type_id) &&
        (b.quantity === undefined || b.quantity === 1),
    );
    const [e] = await q(
      "SELECT id FROM su_kien WHERE id=$1 AND trang_thai IN ('SAP_DIEN_RA','DANG_DIEN_RA') AND ket_thuc>now() FOR UPDATE",
      b.event_id,
    );
    check(e, 409, "NGUNG_BAN");
    const [t] = await q(
      `UPDATE loai_ve l SET da_ban=da_ban+1 WHERE su_kien_id=$1 AND id=$2 AND da_ban+(SELECT count(*) FROM giu_cho WHERE loai_ve_id=l.id AND giu_den_luc>now())<so_luong AND (mo_ban_luc IS NULL OR mo_ban_luc<=now()) AND (dong_ban_luc IS NULL OR dong_ban_luc>now()) RETURNING gia`,
      b.event_id,
      b.ticket_type_id,
    );
    check(t, 409, "HET_VE");
    if (b.ghe_id != null)
      check(
        (
          await q(
            "UPDATE ghe SET trang_thai='DA_BAN' WHERE id=$1 AND trang_thai='TRONG' AND khu_vuc_id IN (SELECT id FROM khu_vuc WHERE su_kien_id=$2) AND NOT EXISTS(SELECT FROM giu_cho WHERE ghe_id=$1 AND giu_den_luc>now()) AND NOT EXISTS(SELECT FROM ve WHERE ghe_id=$1) RETURNING id",
            b.ghe_id,
            b.event_id,
          )
        ).length,
        409,
        "GHE_DA_DUNG",
      );
    const [o] = await q(
      "INSERT INTO don_ve(nguoi_dung_id,su_kien_id,tong_tien,trang_thai) VALUES($1,$2,$3,'DA_THANH_TOAN') RETURNING id::float8 order_id,tong_tien::float8 total_vnd",
      u,
      b.event_id,
      t.gia,
    );
    const [ticket] = await q(
      "INSERT INTO ve(don_ve_id,loai_ve_id,ghe_id,ma_qr,chu_so_huu_id) VALUES($1,$2,$3,$4,$5) RETURNING id::float8 id,ma_qr qr_token",
      o.order_id,
      b.ticket_type_id,
      b.ghe_id,
      random(),
      u,
    );
    return { ...o, tickets: [{ ...ticket, event_id: b.event_id }] };
  },
  { event_id: 1, ticket_type_id: 1 },
  201,
);
const inventory = `SELECT v.id::float8 id,s.id::float8 event_id,v.ma_qr qr_token,s.ten name,(v.trang_thai='DA_SU_DUNG')::int used FROM ve v JOIN don_ve d ON d.id=v.don_ve_id JOIN su_kien s ON s.id=d.su_kien_id WHERE d.trang_thai='DA_THANH_TOAN' AND v.trang_thai IN ('HOP_LE','DA_SU_DUNG') AND s.trang_thai NOT IN ('DA_HUY','NHAP') AND `;
route("get", "/my-tickets", "customer", async (q, b, u) => ({
  tickets: await q(inventory + "v.chu_so_huu_id=$1 ORDER BY v.id DESC", u),
}));
route("get", "/soat-ve/tai-truoc", "gate", async (q, b, u, r) => {
  const event_id = +(r.query.event_id ?? r.query.su_kien_id);
  check(id(event_id));
  check(
    (await q("SELECT FROM su_kien WHERE id=$1", event_id)).length,
    404,
    "KHONG_CO_SU_KIEN",
  );
  return { event_id, tickets: await q(inventory + "s.id=$1", event_id) };
});
async function scan(q, b, u, offline) {
  const token = b?.ma_ve ?? b?.qr_token,
    event = Number(b?.su_kien_id ?? b?.event_id),
    raw = b?.ma_lan_quet ?? b?.scan_id;
  const when = new Date(b?.thoi_gian_quet ?? Date.now()),
    gate = b?.cong ?? "CONG-1";
  check(
    id(event) &&
      typeof token === "string" &&
      token.length &&
      token.length <= 255 &&
      Number.isFinite(+when) &&
      typeof gate === "string" &&
      gate.trim() &&
      gate.length <= 50,
  );
  check(
    !offline ||
      (typeof raw === "string" && raw.length >= 8 && raw.length <= 80),
  );
  const crypto = require("node:crypto");
  const uuid = !offline
    ? crypto.randomUUID()
    : /^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}$/i.test(raw)
      ? raw
      : crypto.createHash("sha256").update(raw).digest("hex").slice(0, 32);
  const [t] = await q(
    `SELECT v.id::float8 ticket_id,d.su_kien_id::float8 eid,v.trang_thai,d.trang_thai payment,s.trang_thai state FROM ve v JOIN don_ve d ON d.id=v.don_ve_id JOIN su_kien s ON s.id=d.su_kien_id WHERE v.ma_qr=$1 FOR UPDATE OF v FOR SHARE OF s,d`,
    token,
  );
  if (!t) {
    check(offline, 404, "VE_KHONG_TON_TAI");
    return { result: "VE_KHONG_TON_TAI" };
  }
  const { ticket_id } = t;
  if (offline) {
    const [old] = await q(
      "SELECT ve_id,nguoi_quet_id,ket_qua FROM quet_ve WHERE ma_lan_quet=$1",
      uuid,
    );
    if (old)
      return {
        ticket_id,
        result:
          +old.ve_id === ticket_id &&
          String(old.nguoi_quet_id) === u &&
          (old.ket_qua === "SAI_SU_KIEN") === (event !== t.eid)
            ? old.ket_qua
            : "TRUNG_MA_DONG_BO",
      };
  }
  if (
    t.payment !== "DA_THANH_TOAN" ||
    ["DA_HUY", "NHAP"].includes(t.state) ||
    !["HOP_LE", "DA_SU_DUNG"].includes(t.trang_thai)
  )
    return { ticket_id, result: "VE_KHONG_HOP_LE" };
  const result =
    t.eid !== event
      ? "SAI_SU_KIEN"
      : t.trang_thai === "DA_SU_DUNG"
        ? "DA_DUNG"
        : "HOP_LE";
  if (result === "HOP_LE")
    await q("UPDATE ve SET trang_thai='DA_SU_DUNG' WHERE id=$1", ticket_id);
  await q(
    "INSERT INTO quet_ve(ve_id,cong,thoi_diem,nguoi_quet_id,ket_qua,dong_bo_luc,ma_lan_quet) VALUES($1,$2,$3,$4,$5,now(),$6)",
    ticket_id,
    gate,
    when.toISOString(),
    u,
    result,
    uuid,
  );
  return { ticket_id, result };
}
const qr = { event_id: 1, qr_token: "QR-DEMO-0001-1" };
for (const path of ["/check-ins", "/soat-ve/quet"])
  route("post", path, "gate", (q, b, u) => scan(q, b, u, false), qr);
route(
  "post",
  "/soat-ve/dong-bo",
  "gate",
  async (q, b, u) => {
    check(Array.isArray(b.scans) && b.scans.length && b.scans.length <= 500);
    const results = [];
    for (const x of b.scans) {
      const answer = await scan(q, x, u, true),
        scan_id = x.ma_lan_quet ?? x.scan_id;
      results.push({
        scan_id,
        ma_lan_quet: scan_id,
        ...answer,
        ket_qua: answer.result,
      });
    }
    return { results };
  },
  {
    scans: [
      {
        ma_lan_quet: require("node:crypto").randomUUID(),
        ma_ve: qr.qr_token,
        su_kien_id: 1,
        thoi_gian_quet: Date.now(),
        cong: "A",
      },
    ],
  },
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
  if (e.code?.startsWith?.("23") || e.code?.startsWith?.("22"))
    return s
      .status(409)
      .json({ detail: "DU_LIEU_KHONG_HOP_LE_HOAC_DANG_DUOC_SU_DUNG" });
  if (!e.status) return s.status(500).json({ detail: "SERVER_ERROR" });
  s.status(e.status || 500).json({ detail: e.detail || "REQUEST_ERROR" });
});
async function start() {
  const read = (file) =>
    require("fs").readFileSync(require("path").join(__dirname, file), "utf8");
  if (demoSocket) {
    await db.query(read("../database/01_create_tables.sql"));
    await db.query(read("../database/02_insert_sample_data.sql"));
  } else if (!remote) {
    await db.exec(read("../database/01_create_tables.sql"));
    if (!(await db.query("SELECT 1 FROM nguoi_dung LIMIT 1")).rows.length)
      await db.exec(read("../database/02_insert_sample_data.sql"));
  }
  await tx(async (q) => {
    await q(read("schema.sql"));
    for (const role of Object.keys(roles))
      if (!(await account(q, role)))
        throw Error("Missing nguoi_dung mapping for " + role);
  });
  const port = Number(env.PORT || 8000);
  app.listen(port, prod ? "0.0.0.0" : "127.0.0.1", () => {
    if (!prod && !remote)
      console.log(
        "admin:",
        passwords.admin,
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
