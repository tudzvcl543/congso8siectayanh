package vn.edu.vhu.ltdd.eventmanagementadmin;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class LichSuQuetActivity extends AppCompatActivity {

    private CSDLSoatVe csdlSoatVe;
    private TextView tvTongChoDongBo;
    private ListView lvLichSuQuet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lich_su_quet);

        tvTongChoDongBo = findViewById(R.id.tvTongChoDongBo);
        lvLichSuQuet = findViewById(R.id.lvLichSuQuet);

        csdlSoatVe = new CSDLSoatVe(this);

        hienThiLichSu();
    }

    private void hienThiLichSu() {
        ArrayList<CSDLSoatVe.LichSuQuet> danhSach =
                csdlSoatVe.layDanhSachLichSu();

        int soLuongChoDongBo = csdlSoatVe.demLuotChoDongBo();

        tvTongChoDongBo.setText(
                "Đang chờ đồng bộ: " + soLuongChoDongBo + " lượt"
        );

        ArrayList<String> danhSachHienThi = new ArrayList<>();

        for (CSDLSoatVe.LichSuQuet lichSu : danhSach) {
            String noiDung =
                    "Mã vé: " + lichSu.maVe +
                            "\nKết quả: " + lichSu.ketQua +
                            "\nThời gian: " + lichSu.thoiGian +
                            "\nĐồng bộ: " + lichSu.trangThaiDongBo;

            danhSachHienThi.add(noiDung);
        }

        if (danhSachHienThi.isEmpty()) {
            danhSachHienThi.add("Chưa có lịch sử quét vé.");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                danhSachHienThi
        );

        lvLichSuQuet.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (csdlSoatVe != null) {
            hienThiLichSu();
        }
    }
}