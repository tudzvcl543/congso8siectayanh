package vn.edu.vhu.ltdd.eventmanagementadmin;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;

public class KiemSoatCongActivity extends AppCompatActivity {

    Spinner spnSuKienCong;
    EditText edtMaVe;
    Button btnKiemTraVe;
    TextView tvKetQua, tvChiTiet;

    ArrayList<String> danhSachSuKien;
    HashMap<String, VeMau> danhSachVe;

    // Dữ liệu vé mẫu để kiểm tra
    static class VeMau {
        int suKienId;
        boolean daSuDung;

        VeMau(int suKienId, boolean daSuDung) {
            this.suKienId = suKienId;
            this.daSuDung = daSuDung;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kiem_soat_cong);

        spnSuKienCong = findViewById(R.id.spnSuKienCong);
        edtMaVe = findViewById(R.id.edtMaVe);
        btnKiemTraVe = findViewById(R.id.btnKiemTraVe);
        tvKetQua = findViewById(R.id.tvKetQua);
        tvChiTiet = findViewById(R.id.tvChiTiet);

        khoiTaoDanhSachSuKien();
        khoiTaoDuLieuVeMau();

        btnKiemTraVe.setOnClickListener(v -> kiemTraVe());
    }

    // Danh sách sự kiện mẫu
    private void khoiTaoDanhSachSuKien() {

        danhSachSuKien = new ArrayList<>();

        danhSachSuKien.add("Hội chợ sinh viên 2026");
        danhSachSuKien.add("Đêm nhạc mùa đông");
        danhSachSuKien.add("Ngày hội việc làm");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                danhSachSuKien
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spnSuKienCong.setAdapter(adapter);
    }

    // Khởi tạo vé mẫu
    private void khoiTaoDuLieuVeMau() {

        danhSachVe = new HashMap<>();

        // Vé thuộc sự kiện 1
        danhSachVe.put("HC2026-001", new VeMau(1, false));
        danhSachVe.put("HC2026-002", new VeMau(1, true));

        // Vé thuộc sự kiện 2
        danhSachVe.put("DNM2026-001", new VeMau(2, false));

        // Vé thuộc sự kiện 3
        danhSachVe.put("NVL2026-001", new VeMau(3, false));
    }

    // Kiểm tra vé
    private void kiemTraVe() {

        String maVe = edtMaVe.getText()
                .toString()
                .trim()
                .toUpperCase();

        if (maVe.isEmpty()) {

            Toast.makeText(this,
                    "Vui lòng nhập mã vé!",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        VeMau ve = danhSachVe.get(maVe);

        if (ve == null) {

            hienThiKetQua(
                    "KHÔNG TÌM THẤY VÉ",
                    "Mã vé không tồn tại trong dữ liệu kiểm tra.",
                    Color.RED
            );

            return;
        }

        int suKienDangChon =
                spnSuKienCong.getSelectedItemPosition() + 1;

        // Kiểm tra vé có thuộc sự kiện đang chọn không
        if (ve.suKienId != suKienDangChon) {

            hienThiKetQua(
                    "SAI SỰ KIỆN",
                    "Vé không thuộc sự kiện đang được kiểm soát.",
                    Color.RED
            );

            return;
        }

        // Kiểm tra vé đã sử dụng chưa
        if (ve.daSuDung) {

            hienThiKetQua(
                    "ĐÃ SỬ DỤNG",
                    "Vé này đã được sử dụng trước đó.",
                    Color.rgb(230, 140, 0)
            );

            return;
        }

        // Vé hợp lệ: ghi nhận đã sử dụng
        ve.daSuDung = true;

        hienThiKetQua(
                "HỢP LỆ",
                "Vé hợp lệ. Đã ghi nhận lượt vào cổng.",
                Color.rgb(0, 150, 80)
        );
    }

    // Hiển thị kết quả
    private void hienThiKetQua(
            String ketQua,
            String chiTiet,
            int mauSac
    ) {

        tvKetQua.setText(ketQua);
        tvKetQua.setTextColor(mauSac);
        tvChiTiet.setText(chiTiet);
    }
}