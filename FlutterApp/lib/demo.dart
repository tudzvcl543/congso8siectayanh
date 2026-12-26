import 'package:flutter/services.dart';
import 'dart:convert';
import 'dart:io';
import 'package:flutter/material.dart';
import 'package:qr_flutter/qr_flutter.dart';

void main() => runApp(MaterialApp(
  debugShowCheckedModeBanner: false,
  theme: ThemeData(colorSchemeSeed: Colors.teal, useMaterial3: true),
  home: const Booth(),
));

class Booth extends StatefulWidget {
  const Booth({super.key});
  @override
  State<Booth> createState() => _BoothState();
}

class _BoothState extends State<Booth> {
  final url = TextEditingController(text: 'https://congso8siectayanh-node.onrender.com');
  final password = TextEditingController();
  final http = HttpClient()..connectionTimeout = const Duration(seconds: 10);
  String token = '', message = '';
  bool busy = false;
  List events = [], tickets = [];
  int page = 0;

  @override
  void dispose() {
    http.close(force: true);
    url.dispose();
    password.dispose();
    super.dispose();
  }

  Future<Map> api(String path, [Map? data]) async {
    final base = url.text.trim().replaceFirst(RegExp(r'/+$'), '');
    if(base!="http://10.0.2.2:8000" && !base.startsWith("https://"))throw Exception("Cần HTTPS hoặc địa chỉ máy ảo");
    final req = await http.openUrl(data == null ? 'GET' : 'POST', Uri.parse(base + path));
    if (token.isNotEmpty) req.headers.set('Authorization', 'Bearer $token');
    if (data != null) {
      req.headers.contentType = ContentType.json;
      req.add(utf8.encode(jsonEncode(data)));
    }
    final response = await req.close().timeout(const Duration(seconds: 90));
    final body = jsonDecode(await response.transform(utf8.decoder).join()) as Map;
    if (response.statusCode >= 400) throw Exception(body['detail']);
    return body;
  }

  Future<void> refresh() async {
    events = (await api('/events'))['events'];
    tickets = (await api('/my-tickets'))['tickets'];
  }

  Future<void> run(Future<void> Function() action) async {
    if (busy) return;
    setState(() { busy = true; message = ''; });
    try {
      await action();
    } catch (error) {
      message = error.toString();
    } finally {
      if (mounted) setState(() => busy = false);
    }
  }

  Future<void> login() async {
    token = (await api('/auth/login', {'username':'customer','password':password.text}))['access_token'];
    password.clear();
    await refresh();
  }

  Widget screen(String title,List<Widget> items)=> Scaffold(appBar:AppBar(title:Text(title)),body:ListView(padding:const EdgeInsets.all(20),children:items));
  Future<void> open(Widget child)=>Navigator.of(context).push<void>(MaterialPageRoute(builder:(_)=>child));
  String price(num n)=>n.toStringAsFixed(0).replaceAllMapped(RegExp(r'(\d)(?=(\d{3})+$)'),(m)=>'${m[1]}.')+' đ';
  void detail(Map e){
    open(screen('Chi tiết sự kiện',[
      Text(e['name'],style:Theme.of(context).textTheme.headlineSmall),
      ListTile(leading:const Icon(Icons.place_outlined), title:Text(e['dia_diem'])),
      ListTile(leading:const Icon(Icons.schedule), title:Text(DateTime.parse(e['bat_dau']).toLocal().toString().substring(0,16))),
      Text(e['mo_ta']??''),const SizedBox(height:24),
      FilledButton(onPressed:()=>choose(e),child:const Text('Chọn loại vé'))
    ]));
  }
  void choose(Map e){
    open(screen('Chọn loại vé',[
      Text(e['name'],style:Theme.of(context).textTheme.titleLarge),
      for(final t in e['ticket_types']) Card(child:ListTile(
        title:Text(t['name']),subtitle:Text('Còn ${t["capacity"]-t["sold"]} vé'),trailing:Text(price(t['price_vnd'])),
        enabled:t['capacity']>t['sold'],onTap:()=>confirm(e,t)))
    ]));
  }
  void confirm(Map e,Map t){
    bool sending=false;String error='';
    open(StatefulBuilder(builder:(ctx,update)=>PopScope(canPop:!sending,child:screen('Xác nhận đặt vé',[
      Text(e['name'],style:Theme.of(context).textTheme.headlineSmall),
      ListTile(title:Text('1 × ${t["name"]}'),trailing:Text(price(t['price_vnd']))),
      const Text('Thanh toán mô phỏng. Không trừ tiền thật.'),const SizedBox(height:20),
      if(error.isNotEmpty)Text(error,style:const TextStyle(color:Colors.red)),
      FilledButton(onPressed:sending?null:()async{
        update((){sending=true;});
        try{
          final result=await api('/orders',{'event_id':e['id'],'ticket_type_id':t['id'],'quantity':1});
          final ticket={...result['tickets'][0] as Map,'name':e['name'],'used':0};
          if(!mounted)return;
          setState((){page=1;tickets.insert(0,ticket);});
          Navigator.of(context).popUntil((r)=>r.isFirst);
          qr(ticket);run(refresh);
        }catch(ex){if(ctx.mounted)update((){error='Hãy kiểm tra Vé của tôi trước khi đặt lại. $ex';sending=false;});}
      },child:Text(sending?'Đang đặt…':'Xác nhận mua vé'))
    ]))));
  }
  void qr(Map t){
    open(screen('Vé điện tử',[
      Text(t['name'],style:Theme.of(context).textTheme.titleLarge),
      Text('Sự kiện #${t["event_id"]} • Vé #${t["id"]}'),
      if(t['used']==1)const Text('Đã sử dụng') else Center(child:QrImageView(data:t['qr_token'],size:265,backgroundColor:Colors.white)),
      SelectableText(t['qr_token']),const SizedBox(height:18),
      FilledButton.tonal(onPressed:()async{await Clipboard.setData(ClipboardData(text:t['qr_token']));if(mounted)ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content:Text('Đã sao chép mã vé')));},child:const Text('Sao chép mã vé'))
    ]));
  }
  @override Widget build(BuildContext context){
    if(token.isEmpty)return screen('Cổng 08 • Khách hàng',[
      const SizedBox(height:60),const Icon(Icons.confirmation_number_outlined,size:64,color:Colors.teal),
      TextField(controller:url,decoration:const InputDecoration(labelText:'Địa chỉ API')),
      TextField(controller:password,obscureText:true,decoration:const InputDecoration(labelText:'Mật khẩu customer')),
      const SizedBox(height:20),Text(message),FilledButton(onPressed:busy?null:()=>run(login),child:const Text('Đăng nhập'))]);
    return Scaffold(appBar:AppBar(title:Text(page==0?'Khám phá sự kiện':'Vé của tôi'),actions:[
      IconButton(onPressed:busy?null:()=>run(refresh),icon:const Icon(Icons.refresh)),
      IconButton(onPressed:busy?null:()=>setState((){token='';events=[];tickets=[];page=0;message='';}),icon:const Icon(Icons.logout))]),
      bottomNavigationBar:NavigationBar(selectedIndex:page,onDestinationSelected:(i){setState(()=>page=i);run(refresh);},destinations:const [
        NavigationDestination(icon:Icon(Icons.event),label:'Sự kiện'),NavigationDestination(icon:Icon(Icons.qr_code),label:'Vé của tôi')]),
      body:ListView(key:ValueKey(page),padding:const EdgeInsets.all(14),children:[
        if(busy)const LinearProgressIndicator(),if(message.isNotEmpty)Text(message),
        if(page==0)for(final e in events)if(['SAP_DIEN_RA','DANG_DIEN_RA'].contains(e['trang_thai']))Card(child:ListTile(
          leading:CircleAvatar(child:Text('#${e["id"]}')),title:Text(e['name']),subtitle:Text('${e["dia_diem"]}\nCòn ${e["remaining"]} vé'),isThreeLine:true,trailing:const Icon(Icons.chevron_right),onTap:()=>detail(e))),
        if(page==1&&tickets.isEmpty)const Text('Chưa có vé'),
        if(page==1)for(final t in tickets)Card(child:ListTile(title:Text(t['name']),subtitle:Text('Vé #${t["id"]} • ${t["used"]==1?"Đã sử dụng":"Chưa sử dụng"}'),trailing:const Icon(Icons.qr_code),onTap:()=>qr(t)))
      ]));
  }
}
