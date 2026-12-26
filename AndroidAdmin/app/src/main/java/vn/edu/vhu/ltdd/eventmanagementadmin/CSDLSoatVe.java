package vn.edu.vhu.ltdd.eventmanagementadmin;

import android.content.ContentValues;
import org.json.*;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.ArrayList;

import java.util.UUID;

public class CSDLSoatVe extends SQLiteOpenHelper {

    private static final String TEN_DATABASE = "soat_ve.db";
    private static final int PHIEN_BAN = 1;

    private static final String BANG_VE = "ve_ngoai_tuyen";
    private static final String BANG_LICH_SU = "lich_su_quet";

    public CSDLSoatVe(Context context) {
        super(context, databaseName(), null, PHIEN_BAN);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // Bảng lưu danh sách vé đã tải về máy
        db.execSQL(
                "CREATE TABLE " + BANG_VE + " (" +
                        "ma_ve TEXT PRIMARY KEY, " +
                        "su_kien_id INTEGER NOT NULL, " +
                        "da_su_dung INTEGER NOT NULL DEFAULT 0" +
                        ")"
        );

        // Bảng lưu lịch sử quét vé
        db.execSQL(
                "CREATE TABLE " + BANG_LICH_SU + " (" +
                        "ma_lan_quet TEXT PRIMARY KEY, " +
                        "ma_ve TEXT, " +
                        "su_kien_id INTEGER NOT NULL, " +
                        "ket_qua TEXT NOT NULL, " +
                        "thoi_gian_quet INTEGER NOT NULL, " +
                        "trang_thai_dong_bo TEXT NOT NULL DEFAULT 'CHO_DONG_BO'" +
                        ")"
        );

    }

    private static String databaseName(){
        GateApi api=GateApi.current;
        if(api==null) return "signed-out.db";
        return "nga11-"+api.user+"-"+UUID.nameUUIDFromBytes(api.base.getBytes(java.nio.charset.StandardCharsets.UTF_8))+".db";
    }

    void replaceTickets(int event, JSONArray rows) throws JSONException {
        SQLiteDatabase db=getWritableDatabase();
        db.beginTransaction();
        try{
            db.delete(BANG_VE,"su_kien_id=?",new String[]{String.valueOf(event)});
            for(int i=0;i<rows.length();i++){
                JSONObject t=rows.getJSONObject(i);
                if(t.getInt("event_id")!=event) throw new JSONException("Sai sự kiện");
                db.execSQL("INSERT OR REPLACE INTO ve_ngoai_tuyen VALUES(?,?,?)",
                    new Object[]{t.getString("qr_token"),event,t.getInt("used")});
            }
            db.setTransactionSuccessful();
        } finally {db.endTransaction();}
    }

    void online(int event,String qr,String result){
        SQLiteDatabase db=getWritableDatabase();
        db.beginTransaction();
        try{
            if(result.equals("HOP_LE")||result.equals("DA_DUNG"))
                db.execSQL("UPDATE ve_ngoai_tuyen SET da_su_dung=1 WHERE ma_ve=?",new Object[]{qr});
            db.execSQL("INSERT INTO lich_su_quet VALUES(?,?,?,?,?,?)",
                new Object[]{UUID.randomUUID().toString(),qr,event,result,System.currentTimeMillis(),"ONLINE"});
            db.setTransactionSuccessful();
        } finally {db.endTransaction();}
    }

    void sync(GateApi api) throws Exception {
        SQLiteDatabase db=getWritableDatabase();
        JSONArray batch=new JSONArray();
        try(Cursor c=db.rawQuery("SELECT ma_lan_quet,ma_ve,su_kien_id,thoi_gian_quet FROM lich_su_quet WHERE trang_thai_dong_bo='CHO_DONG_BO' ORDER BY rowid LIMIT 500",null)){
            while(c.moveToNext()) batch.put(new JSONObject().put("ma_lan_quet",c.getString(0))
                .put("ma_ve",c.getString(1)).put("su_kien_id",c.getInt(2)).put("thoi_gian_quet",c.getLong(3)).put("cong","CONG-1"));
        }
        if(batch.length()==0)return;
        JSONArray results=api.call("/soat-ve/dong-bo",new JSONObject().put("scans",batch)).getJSONArray("results");
        db.beginTransaction();
        try{
            if(results.length()!=batch.length())throw new JSONException("Thiếu kết quả");
            for(int i=0;i<results.length();i++){
                JSONObject row=results.getJSONObject(i);
                String uuid=row.getString("scan_id"),result=row.getString("result");
                if(!batch.getJSONObject(i).getString("ma_lan_quet").equals(uuid))throw new JSONException("Sai mã lượt quét");
                db.execSQL("UPDATE lich_su_quet SET trang_thai_dong_bo=? WHERE ma_lan_quet=?",
                    new Object[]{result.equals("HOP_LE")?"DA_DONG_BO":"CAN_KIEM_TRA: "+result,uuid});
            }
            db.setTransactionSuccessful();
        } finally {db.endTransaction();}
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion
    ) {
        // Giữ dữ liệu cũ khi nâng cấp database.
    }

    // Kết quả kiểm tra vé
    public static class KetQuaSoatVe {
        public String ketQua;
        public String chiTiet;
        public boolean hopLe;

        public KetQuaSoatVe(
                String ketQua,
                String chiTiet,
                boolean hopLe
        ) {
            this.ketQua = ketQua;
            this.chiTiet = chiTiet;
            this.hopLe = hopLe;
        }
    }

    // Kiểm tra vé và lưu lịch sử ngay trên thiết bị
    public KetQuaSoatVe kiemTraVaGhiNhan(
            String maVe,
            int suKienDangChon
    ) {

        SQLiteDatabase db = getWritableDatabase();
        KetQuaSoatVe ketQua;

        db.beginTransaction();

        try {

            Cursor cursor = db.query(
                    BANG_VE,
                    new String[]{"su_kien_id", "da_su_dung"},
                    "ma_ve = ?",
                    new String[]{maVe},
                    null,
                    null,
                    null
            );

            String trangThai;

            if (!cursor.moveToFirst()) {

                trangThai = "KHONG_TIM_THAY";

                ketQua = new KetQuaSoatVe(
                        "KHÔNG TÌM THẤY VÉ",
                        "Mã vé không tồn tại trong dữ liệu đã tải về máy.",
                        false
                );

            } else {

                int suKienId = cursor.getInt(0);
                boolean daSuDung = cursor.getInt(1) == 1;

                if (suKienId != suKienDangChon) {

                    trangThai = "SAI_SU_KIEN";

                    ketQua = new KetQuaSoatVe(
                            "SAI SỰ KIỆN",
                            "Vé không thuộc sự kiện đang được kiểm soát.",
                            false
                    );

                } else if (daSuDung) {

                    trangThai = "DA_SU_DUNG";

                    ketQua = new KetQuaSoatVe(
                            "ĐÃ SỬ DỤNG",
                            "Vé này đã được sử dụng trước đó trên dữ liệu của thiết bị.",
                            false
                    );

                } else {

                    trangThai = "HOP_LE";

                    ContentValues values = new ContentValues();
                    values.put("da_su_dung", 1);

                    db.update(
                            BANG_VE,
                            values,
                            "ma_ve = ?",
                            new String[]{maVe}
                    );

                    ketQua = new KetQuaSoatVe(
                            "HỢP LỆ",
                            "Vé hợp lệ. Đã ghi nhận lượt vào cổng ngoại tuyến.",
                            true
                    );
                }
            }

            cursor.close();

            // Lưu lịch sử quét với mã UUID riêng
            ContentValues lichSu = new ContentValues();

            lichSu.put("ma_lan_quet", UUID.randomUUID().toString());
            lichSu.put("ma_ve", maVe);
            lichSu.put("su_kien_id", suKienDangChon);
            lichSu.put("ket_qua", trangThai);
            lichSu.put("thoi_gian_quet", System.currentTimeMillis());
            lichSu.put("trang_thai_dong_bo", ketQua.hopLe ? "CHO_DONG_BO" : "TU_CHOI_TAI_MAY");

            db.insertOrThrow(BANG_LICH_SU, null, lichSu);

            db.setTransactionSuccessful();

        } finally {
            db.endTransaction();
        }

        return ketQua;
    }

    // Đếm số lượt quét đang chờ đồng bộ
    public int demLuotChoDongBo() {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + BANG_LICH_SU +
                        " WHERE trang_thai_dong_bo = ?",
                new String[]{"CHO_DONG_BO"}
        );

        int soLuong = 0;

        if (cursor.moveToFirst()) {
            soLuong = cursor.getInt(0);
        }

        cursor.close();

        return soLuong;
    }
    // Ghi lịch sử quét
    public static class LichSuQuet {
        public String maVe;
        public String ketQua;
        public String thoiGian;
        public String trangThaiDongBo;

        public LichSuQuet(
                String maVe,
                String ketQua,
                String thoiGian,
                String trangThaiDongBo
        ) {
            this.maVe = maVe;
            this.ketQua = ketQua;
            this.thoiGian = thoiGian;
            this.trangThaiDongBo = trangThaiDongBo;
        }
    }

    // Lấy toàn bộ lịch sử quét
    public ArrayList<LichSuQuet> layDanhSachLichSu() {

        ArrayList<LichSuQuet> danhSach = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT ma_ve, ket_qua, thoi_gian_quet, trang_thai_dong_bo " +
                        "FROM " + BANG_LICH_SU +
                        " ORDER BY thoi_gian_quet DESC",
                null
        );

        SimpleDateFormat dinhDang =
                new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());

        while (cursor.moveToNext()) {

            String maVe = cursor.getString(0);
            String ketQua = cursor.getString(1);

            long thoiGian = cursor.getLong(2);

            String trangThaiDongBo = cursor.getString(3);

            String thoiGianHienThi =
                    dinhDang.format(new Date(thoiGian));

            danhSach.add(new LichSuQuet(
                    maVe,
                    ketQua,
                    thoiGianHienThi,
                    trangThaiDongBo
            ));
        }

        cursor.close();

        return danhSach;
    }
}