package vn.edu.vhu.ltdd.eventmanagementadmin;

import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;

final class GateApi {
    static final ExecutorService worker = Executors.newSingleThreadExecutor();
    static volatile GateApi current;
    final String base, user;
    private final String token;

    private GateApi(String url, String name, String jwt) {
        base=url; user=name; token=jwt;
    }
    static GateApi login(String url,String username,String password) throws Exception {
        String base=url.trim().replaceAll("/+$","");
        if(!base.equals("http://10.0.2.2:8000") && !base.startsWith("https://"))
            throw new IOException("Dùng HTTPS hoặc địa chỉ máy ảo mặc định");
        if(!username.equals("admin")&&!username.equals("gate"))
            throw new IOException("Nhập admin hoặc gate");
        JSONObject data = new JSONObject().put("username",username).put("password",password);
        JSONObject result = new GateApi(base,username,null).call("/auth/login",data);
        if(!username.equals(result.getString("role"))) throw new IOException("Sai vai trò");
        return new GateApi(base,username,result.getString("access_token"));
    }
    JSONObject call(String path,JSONObject body) throws Exception {
        HttpURLConnection conn=(HttpURLConnection)new URL(base+path).openConnection();
        conn.setConnectTimeout(20000);
        conn.setReadTimeout(90000);
        conn.setInstanceFollowRedirects(false);
        conn.setUseCaches(false);
        try {
            if(token!=null) conn.setRequestProperty("Authorization","Bearer "+token);
            if(body!=null){
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type","application/json");
                conn.setDoOutput(true);
                byte[] bytes=body.toString().getBytes("UTF-8");
                conn.setFixedLengthStreamingMode(bytes.length);
                try(OutputStream out=conn.getOutputStream()){out.write(bytes);}
            }
            int status=conn.getResponseCode();
            if(status==401) throw new IOException(token==null?"Sai tài khoản hoặc mật khẩu":"Hết phiên. Hãy đăng nhập lại");
            if(status<200||status>=300) throw new IOException(status==404 && path.equals("/soat-ve/quet")?"Không tìm thấy vé":"HTTP "+status);
            try(BufferedReader in=new BufferedReader(new InputStreamReader(conn.getInputStream(),"UTF-8"))){
                StringBuilder s=new StringBuilder();
                for(String line;(line=in.readLine())!=null;)s.append(line);
                return new JSONObject(s.toString());
            }
        }finally{conn.disconnect();}
    }
}
