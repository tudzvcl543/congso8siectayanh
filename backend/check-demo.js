// Run only against the team's sample database. Creates at most two demo tickets.
const assert = require("node:assert/strict");
const { randomUUID } = require("node:crypto");
const env = process.env;
if (env.CHECK_SAMPLE !== "yes") throw Error("Set CHECK_SAMPLE=yes to test the sample database");
const port = 18942;
const child = require("node:child_process").spawn(process.execPath, ["index.js"], {
  env: {...env, PORT:String(port), NODE_ENV:"production"}
});
const timer = setTimeout(()=>{child.kill(); process.exitCode=1},90000);
let stage="startup";
child.on("exit",()=>{clearTimeout(timer);if(stage!=="complete")process.exitCode=1});
async function api(path, token, body, status=200) {
  stage=path;
  const res=await fetch("http://127.0.0.1:"+port+path,{
    method:body?"POST":"GET",redirect:"error",
    headers:{"Content-Type":"application/json",Authorization:"Bearer "+(token||"")},
    body: JSON.stringify(body)
  });
  const json=await res.json();
  if(res.status!==status)throw Error("HTTP "+res.status);
  return json;
}
async function check(){
  assert.equal((await api("/health")).storage,"external");
  const login=async username=>(await api("/auth/login",null,{username,password:env[username.toUpperCase()+"_PASSWORD"]})).access_token;
  const a=await login("admin"), g=await login("gate"), c=await login("customer");
  await api("/statistics",c,undefined,403);
  const name="Kiểm thử QR Supabase 08";
  let event=(await api("/events")).events.find(e=>e.name===name);
  if(!event){
    await api("/events",a,{name,capacity:2,price_vnd:15000},201);
    event=(await api("/events")).events.find(e=>e.name===name);
  }
  const event_id=event.id;
  const tickets=(await api("/my-tickets",c)).tickets.filter(t=>t.event_id===event_id);
  while(tickets.length<2)tickets.push((await api("/orders",c,{event_id,ticket_type_id:event.ticket_types[0].id},201)).tickets[0]);
  tickets.sort((x,y)=>x.id-y.id);
  const before=(await api("/soat-ve/tai-truoc?event_id="+event_id,g)).tickets;
  assert.equal(before.length,2);
  const scan=()=>api("/soat-ve/quet",g,{event_id,qr_token:tickets[0].qr_token});
  if(!tickets[0].used)assert.equal((await scan()).result,"HOP_LE");
  assert.equal((await scan()).result,"DA_DUNG");
  const data={scans:[{ma_ve:tickets[1].qr_token,su_kien_id:event_id,ma_lan_quet:randomUUID(),thoi_gian_quet:Date.now(),cong:"DEMO"}]};
  if(!tickets[1].used)for(let i=0;i<2;i++)assert.equal((await api("/soat-ve/dong-bo",g,data)).results[0].result,"HOP_LE");
  const report=(await api("/statistics",a)).events.find(e=>e.id===event_id);
  assert.equal(report.checked,2);
  assert.equal(report.revenue_vnd,30000);
  stage="complete";
  console.log("PASS Supabase demo: roles, orders, preload, QR, duplicate, offline sync, report");
}
child.stdout.on("data",buf=>{
  if(buf.toString().includes("Express ready"))check().catch(err=>{
    console.error("FAIL",stage,err.code||err.message.match(/^HTTP [0-9]+$/)?.[0]||"check");
    process.exitCode=1;
  }).finally(()=>child.kill());
});
