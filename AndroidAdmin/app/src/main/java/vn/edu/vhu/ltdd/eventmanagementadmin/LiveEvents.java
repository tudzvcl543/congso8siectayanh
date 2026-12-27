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
    private EditText search;
    private List<Row> data=Collections.emptyList();
    private void filter(){
        String key=search.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<Row> visible=new ArrayList<>();
        for(Row row:data)if(row.title.toLowerCase(Locale.ROOT).contains(key))visible.add(row);
        TextView label=findViewById(R.id.listLabel);
        label.setText(visible.isEmpty()?(working?"Đang tải…":"Không có sự kiện phù hợp"):
            visible.size()+" sự kiện  •  "+(report?"Tỷ lệ vào cổng trên vé đã bán":"Chạm để xem chi tiết"));
        list.setAdapter(new Rows(visible));
    }

    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        api=GateApi.current;
        if(api==null||!"admin".equals(api.user)){finish();return;}
        setContentView(R.layout.activity_live_list);
        ((TextView)findViewById(R.id.liveTitle)).setText(report?"Báo cáo theo sự kiện":"Tổng quan");
        summary=findViewById(R.id.liveSummary);
        list=findViewById(R.id.liveItems);
        list.setLayoutManager(new LinearLayoutManager(this));
        search=findViewById(R.id.search);
        search.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int i,int n,int a){}
            public void onTextChanged(CharSequence s,int i,int n,int a){}
            public void afterTextChanged(android.text.Editable e){filter();}
        });
        action=findViewById(R.id.liveAction);
        if(report)action.setText("Làm mới");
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
            List<Row> rows=new ArrayList<>();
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
                    int count=e.getInt("sold");
                    int rate=count==0?-1:(int)Math.round(100.0*e.getInt("checked")/count);
                    rows.add(new Row(title,line,info.toString(),report?rate:-2));
                }
                message="Đã bán "+sold+"   •   Đã vào "+checked+"\nDoanh thu "+money(total);
            }catch(Exception err){rows.clear();message="Chưa tải được • "+err.getMessage();}
            String result=message;
            runOnUiThread(()->{
                if(isDestroyed()||isFinishing())return;
                working=false;action.setEnabled(true);summary.setText(result);
                data=rows;filter();
            });
        });
    }
    static String money(long value){return String.format(new Locale("vi","VN"),"%,d đ",value);}
    static class Row {
        final String title,line,detail;
        final int rate;
        Row(String title,String line,String detail,int rate){
            this.title=title;this.line=line;this.detail=detail;this.rate=rate;
        }
    }
    static class Item extends RecyclerView.ViewHolder {
        final TextView title,line;
        final ProgressBar bar;
        Item(LinearLayout card){
            super(card);
            android.content.Context c=card.getContext();
            int p=Math.round(16*c.getResources().getDisplayMetrics().density);
            RecyclerView.LayoutParams params=new RecyclerView.LayoutParams(-1,-2);
            params.bottomMargin=p*2/3;
            card.setLayoutParams(params);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundResource(R.drawable.ui_paper);
            card.setPadding(p,p,p,p);
            title=new TextView(c);
            title.setTextSize(17);title.setTextColor(0xff102e43);
            title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            card.addView(title);
            line=new TextView(c);
            line.setTextSize(14);line.setTextColor(0xff146959);
            line.setPadding(0,p/2,0,0);
            card.addView(line);
            bar=new ProgressBar(c,null,android.R.attr.progressBarStyleHorizontal);
            bar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xff008371));
            bar.setMax(100);
            card.addView(bar,-1,p);
        }
    }
    static class Rows extends RecyclerView.Adapter<Item>{
        final List<Row> items;
        Rows(List<Row> data){items=data;}
        public int getItemCount(){return items.size();}
        public Item onCreateViewHolder(ViewGroup parent,int type){
            return new Item(new LinearLayout(parent.getContext()));
        }
        public void onBindViewHolder(Item item,int pos){
            Row row=items.get(pos);
            item.title.setText(row.title);
            item.line.setText(row.line+(row.rate>=0?"   •   "+row.rate+"%":row.rate==-1?"   •   Chưa bán vé":""));
            item.bar.setVisibility(row.rate>=0?View.VISIBLE:View.GONE);
            item.bar.setProgress(Math.max(0,row.rate));
            item.itemView.setOnClickListener(v->v.getContext().startActivity(
                new Intent(v.getContext(),LiveDetail.class).putExtra("info",row.detail)));
        }
    }
}
