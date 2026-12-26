const $=id=>document.getElementById(id), keys={}, money=n=>n.toLocaleString('vi-VN')+' đ'
let list=[],cache={},queue=JSON.parse(localStorage.pendingScans||'[]')
function msg(side,text,bad=false){let o=$(side+'o');o.textContent=text;o.style.color=bad?'#b22935':'#06735b'}
function run(side,fn){return async e=>{e.preventDefault();let b=e.currentTarget;if(b.busy)return;b.busy=true;try{await fn()}catch(err){msg(side,err.message,true)}finally{b.busy=false}}}
async function api(s,path,data){
 let r=await fetch(path,{method:data?'POST':'GET',headers:{Authorization:'Bearer '+keys[s],'Content-Type':'application/json'},body:JSON.stringify(data),signal:AbortSignal.timeout(10000)})
 let j=await r.json();if(!r.ok)throw Error(typeof j.detail==='string'?j.detail:'Kiểm tra lại dữ liệu');return j
}
function node(el,tag,text){let n=document.createElement(tag);n.textContent=text;el.append(n);return n}
for(let [s,role,id] of [['g','admin','admin'],['c','customer','client']]){
 $(s).onsubmit=run(s,async()=>{
 keys[s]=(await api(s,'/auth/login',{username:role,password:$(s).elements[0].value})).access_token
 $(s).reset();$(s).hidden=true;$(id).hidden=false;msg(s,'');await (s==='g'?manage():shop())
 })
}
const eid=()=>+$('eventList').value
function stats(){let a=list.find(x=>x.id===eid());if(a)$('stats').textContent='Đã bán '+a.sold+' / '+a.capacity+'　•　Còn '+a.remaining+'　•　Đã vào '+a.checked}
async function manage(id=eid()){
 list=(await api('g','/events')).events;$('eventList').replaceChildren()
 for(let a of list)$('eventList').add(new Option('#'+a.id+' '+a.name,a.id,false,a.id===id))
 stats()
}
$('eventList').onchange=()=>{stats();msg('g','')}
$('refresh').onclick=run('g',()=>manage())
$('create').onsubmit=run('g',async()=>{let r=await api('g','/events',{name:$('ename').value,capacity:+$('cap').value,price_vnd:+$('price').value});await manage(r.id);msg('g','Đã tạo sự kiện #'+r.id)})
async function shop(){
 let rows=(await api('c','/events')).events;$('events').replaceChildren()
 for(let a of rows){
 let box=node($('events'),'aside','#'+a.id+' '+a.name+' · Còn '+a.remaining+' vé '),b=node(box,'button','Đặt vé · '+money(a.price_vnd));b.disabled=!a.remaining
 b.onclick=run('c',async()=>{await api('c','/orders',{event_id:a.id,ticket_type_id:a.ticket_types[0].id});msg('c','Đặt vé thành công');await shop();if(keys.g)await manage()})
 }
 let ts=(await api('c','/my-tickets')).tickets;$('tickets').replaceChildren()
 for(let t of ts){
 let box=node($('tickets'),'details','');box.open=t===ts[0]
 node(box,'summary',t.name+' · Vé #'+t.id+(t.used?' · Đã dùng':' · Chưa dùng'))
 let q=qrcode(0,'M');q.addData(t.qr_token);q.make();node(box,'img','').src=q.createDataURL(6,24)
 node(box,'code',t.qr_token);node(box,'br','');node(box,'button','Đưa mã sang cổng').onclick=()=>{$('token').value=t.qr_token;msg('g','Đã nhận mã, hãy chọn đúng sự kiện và quét')}
 }
}
$('reload').onclick=run('c',shop)
const body=()=>({event_id:eid(),qr_token:$('token').value.trim()})
$('file').onchange=run('g',async()=>{$('token').value='';let img=await createImageBitmap($('file').files[0]);$('file').value='';let ctx=document.createElement('canvas').getContext('2d');let w=ctx.canvas.width=Math.min(img.width,1400),h=ctx.canvas.height=w*img.height/img.width;ctx.drawImage(img,0,0,w,h);let code=jsQR(ctx.getImageData(0,0,w,h).data,w,h);if(!code)throw Error('Không đọc được QR');$('token').value=code.data;msg('g','Đã đọc QR, bấm quét')})
$('scan').onclick=run('g',async()=>{let r=await api('g','/soat-ve/quet',body());msg('g',r.result,r.result!=='HOP_LE');await manage();if(keys.c)await shop()})
function save(){localStorage.pendingScans=JSON.stringify(queue);$('pending').textContent=queue.length+' lượt chờ đồng bộ'}
save()
$('load').onclick=run('g',async()=>{cache=await api('g','/soat-ve/tai-truoc?event_id='+eid());msg('g','Đã tải '+cache.tickets.length+' vé. Giữ trang này mở.')})
$('off').onclick=run('g',()=>{let b=body();if(cache.event_id!==eid())throw Error('Hãy tải trước đúng sự kiện');let t=cache.tickets.find(t=>t.qr_token===b.qr_token);if(!t)throw Error('Không có trong danh sách');if(t.used||queue.some(x=>x.qr_token===b.qr_token))throw Error('DA_DUNG');queue.push({...b,scan_id:Array.from(crypto.getRandomValues(new Uint32Array(4))).join('-')});save();msg('g','Tạm chấp nhận offline')})
$('sync').onclick=run('g',async()=>{if(!queue.length)throw Error('Không có lượt chờ');let {results}=await api('g','/soat-ve/dong-bo',{scans:queue.slice(0,500)});queue.splice(0,results.length);save();cache={};msg('g',results.map(r=>'#'+(r.ticket_id||'?')+' '+r.result).join(', '),results.some(r=>r.result!=='HOP_LE'));await manage();if(keys.c)await shop()})
const roleView=new URLSearchParams(location.search).get('view')
if(['gate','customer'].includes(roleView)){
 const gateView=roleView==='gate'
 $(gateView?'c':'g').closest('section').hidden=true
 document.querySelector('h1').textContent=gateView?'Kiểm soát cổng':'Phòng vé'
 document.querySelector('main').style.maxWidth='620px'
 if(!gateView)document.head.insertAdjacentHTML('beforeend','<style>#tickets button{display:none}</style>')
}
