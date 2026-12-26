package vn.edu.vhu.ltdd.eventmanagementadmin;

import android.app.*;
import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.*;
import java.util.*;
import org.json.*;

public class LiveEvents extends Activity {
    private final boolean report=this instanceof LiveReport;
    private TextView summary;
    private RecyclerView list;
    private Button action;
    private GateApi api;
    private boolean working;

    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        api=GateApi.current;
        if(api==null||!"admin".equals(api.user)){finish();return;}
        setContentView(R.layout.activity_live_list);
        ((TextView)findViewById(R.id.liveTitle)).setText(report?"Báo cáo theo sự kiện":"Cổng 08 • Sự kiện");
        summary=findViewById(R.id.liveSummary);
        list=findViewById(R.id.liveItems);
        list.setLayoutManager(new LinearLayoutManager(this));
        action=findViewById(R.id.liveAction);
        if(report)action.setText("Cập nhật từ máy chủ");
        action.setOnClickListener(v->{if(report)load(null);else create();});
        Button next=findViewById(R.id.liveReport);
        if(report)next.setVisibility(View.GONE);
        next.setOnClickListener(v->startActivity(new Intent(this,LiveReport.class)));
        findViewById(R.id.liveGate).setOnClickListener(v->startActivity(new Intent(this,KiemSoatCongActivity.class)));
    }

    @Override protected void onResume(){super.onResume();if(api!=null&&!isFinishing())load(null);}
    private void create(){
        LinearLayout form=new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        String[] hints={"Tên sự kiện","Địa điểm","Số vé","Giá vé (đ)"};
        EditText[] input=new EditText[4];
        for(int i=0;i<4;i++){
            input[i]=new EditText(this);input[i].setHint(hints[i]);form.addView(input[i]);
            if(i>1)input[i].setInputType(2);
        }
        input[2].setText("100");input[3].setText("50000");
        new AlertDialog.Builder(this).setTitle("Sự kiện demo • 24 giờ").setView(form)
          .setNegativeButton("Hủy",null).setPositiveButton("Tạo",(d,w)->{
            try{
                String name=input[0].getText().toString().trim(),place=input[1].getText().toString().trim();
                if(name.isEmpty()||place.isEmpty())throw new IllegalArgumentException();
                load(new JSONObject().put("name",name).put("dia_diem",place)
                    .put("capacity",Integer.parseInt(input[2].getText().toString()))
                    .put("price_vnd",Integer.parseInt(input[3].getText().toString())));
            }catch(Exception e){summary.setText("Hãy nhập đủ tên, địa điểm, số lượng và giá");}
          }).show();
    }
    private void load(JSONObject create){
        if(working)return;
        working=true;action.setEnabled(false);
        summary.setText("Đang tải…");
        GateApi.worker.execute(()->{
            List<String> rows=new ArrayList<>(), details=new ArrayList<>();
            String message;
            try{
                if(create!=null)api.call("/events",create);
                JSONArray events=api.call("/statistics",null).getJSONArray("events");
                long sold=0,checked=0,total=0;
                for(int i=0;i<events.length();i++){
                    JSONObject e=events.getJSONObject(i);
                    sold+=e.getLong("sold");checked+=e.getLong("checked");total+=e.getLong("revenue_vnd");
                    String title="#"+e.getInt("id")+"  "+e.getString("name");
                    String line=report?"Bán "+e.getInt("sold")+"   •   Vào "+e.getInt("checked")+"   •   "+money(e.getLong("revenue_vnd")):
                      e.getString("dia_diem")+"   •   Còn "+e.getInt("remaining")+" vé";
                    StringBuilder info=new StringBuilder(title).append("\n").append(e.getString("dia_diem")).append("\n").append(e.optString("mo_ta","")).append("\n\nLoại vé • đã bán / tổng số\n");
                    JSONArray types=e.getJSONArray("ticket_types");
                    for(int j=0;j<types.length();j++){
                        JSONObject t=types.getJSONObject(j);
                        info.append(t.getString("name")).append(" • ").append(t.getInt("sold")).append("/").append(t.getInt("capacity")).append(" • ").append(money(t.getLong("price_vnd"))).append("\n");
                    }
                    details.add(info.toString());
                    rows.add(title+"\n"+line);
                }
                message=report?"Đã bán "+sold+"   •   Đã vào "+checked+"\nDoanh thu "+money(total):rows.size()+" sự kiện • Dữ liệu máy chủ";
            }catch(Exception err){rows.clear();message="Chưa tải được • "+err.getMessage();}
            String result=message;
            runOnUiThread(()->{
                if(isDestroyed()||isFinishing())return;
                working=false;action.setEnabled(true);summary.setText(result);
                list.setAdapter(new Rows(rows,details));
            });
        });
    }
    static String money(long value){return String.format(new Locale("vi","VN"),"%,d đ",value);}
    static class Item extends RecyclerView.ViewHolder {Item(TextView text){super(text);}}
    static class Rows extends RecyclerView.Adapter<Item>{
        final List<String> items;
        final List<String> details; Rows(List<String> data,List<String> info){items=data;details=info;}
        public int getItemCount(){return items.size();}
        public Item onCreateViewHolder(ViewGroup parent,int type){
            TextView text=new TextView(parent.getContext());
            int p=(int)(14*text.getResources().getDisplayMetrics().density);
            text.setPadding(p,p,p,p);text.setTextSize(16);text.setTextColor(0xff153755);
            text.setLineSpacing(p/3,1f);
            RecyclerView.LayoutParams params=new RecyclerView.LayoutParams(-1,-2);params.bottomMargin=p/2;
            text.setLayoutParams(params);text.setBackgroundColor(0xffffffff);
            return new Item(text);
        }
        public void onBindViewHolder(Item item,int pos){((TextView)item.itemView).setText(items.get(pos));item.itemView.setOnClickListener(v->v.getContext().startActivity(new Intent(v.getContext(),LiveDetail.class).putExtra("info",details.get(pos))));}
    }
}
