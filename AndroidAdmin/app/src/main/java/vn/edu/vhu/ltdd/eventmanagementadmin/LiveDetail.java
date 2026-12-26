package vn.edu.vhu.ltdd.eventmanagementadmin;

import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.content.Intent;

public class LiveDetail extends Activity {
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        if(GateApi.current==null || !"admin".equals(GateApi.current.user)){finish();return;}
        ScrollView scroll=new ScrollView(this);
        LinearLayout body=new LinearLayout(this);
        scroll.addView(body);
        body.setOrientation(LinearLayout.VERTICAL);
        int p=(int)(getResources().getDisplayMetrics().density*22);
        body.setPadding(p,p*2,p,p);
        TextView header=new TextView(this);
        header.setText("Chi tiết sự kiện");
        header.setTextColor(0xff006857);header.setTextSize(23);
        body.addView(header);
        TextView info=new TextView(this);
        info.setText(getIntent().getStringExtra("info"));
        info.setTextSize(18);info.setLineSpacing(p/3,1f);info.setPadding(0,p,0,p);body.addView(info);
        Button back=new Button(this);back.setText("Trở về danh sách");body.addView(back);
        back.setOnClickListener(v->finish());
        setContentView(scroll);
    }
}
