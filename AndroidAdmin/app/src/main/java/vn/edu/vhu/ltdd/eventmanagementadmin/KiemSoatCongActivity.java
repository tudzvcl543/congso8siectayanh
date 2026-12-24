package vn.edu.vhu.ltdd.eventmanagementadmin;

import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import android.view.View;
import android.widget.LinearLayout;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;

import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

public class KiemSoatCongActivity extends AppCompatActivity {

    LinearLayout layoutLuaChonQR;
    Button btnMoCamera;

    Spinner spnSuKienCong;
    EditText edtMaVe;

    Button btnKiemTraVe;
    Button btnQuetQR;
    Button btnChonAnhQR;

    TextView tvKetQua, tvChiTiet;

    ArrayList<String> danhSachSuKien;
    HashMap<String, VeMau> danhSachVe;

    ActivityResultLauncher<String> chonAnhLauncher;

    // Dữ liệu vé mẫu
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

        // Đăng ký chức năng chọn ảnh
        chonAnhLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        docQRTrongAnh(uri);
                    }
                }
        );

        setContentView(R.layout.activity_kiem_soat_cong);

        spnSuKienCong = findViewById(R.id.spnSuKienCong);
        edtMaVe = findViewById(R.id.edtMaVe);

        btnKiemTraVe = findViewById(R.id.btnKiemTraVe);
        btnQuetQR = findViewById(R.id.btnQuetQR);
        btnChonAnhQR = findViewById(R.id.btnChonAnhQR);

        tvKetQua = findViewById(R.id.tvKetQua);
        tvChiTiet = findViewById(R.id.tvChiTiet);

        layoutLuaChonQR = findViewById(R.id.layoutLuaChonQR);
        btnMoCamera = findViewById(R.id.btnMoCamera);
        btnChonAnhQR = findViewById(R.id.btnChonAnhQR);

        khoiTaoDanhSachSuKien();
        khoiTaoDuLieuVeMau();

        // Kiểm tra mã vé thủ công
        btnKiemTraVe.setOnClickListener(v -> kiemTraVe());

        // Quét QR bằng camera
        // Nhấn Quét mã QR để hiện hoặc ẩn lựa chọn
        btnQuetQR.setOnClickListener(v -> {

            if (layoutLuaChonQR.getVisibility() == View.GONE) {
                layoutLuaChonQR.setVisibility(View.VISIBLE);
            } else {
                layoutLuaChonQR.setVisibility(View.GONE);
            }

        });

        // Mở camera
        btnMoCamera.setOnClickListener(v -> quetMaQR());

        // Chọn ảnh QR từ thư viện
        btnChonAnhQR.setOnClickListener(v ->
                chonAnhLauncher.launch("image/*")
        );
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

        danhSachVe.put("HC2026-001", new VeMau(1, false));
        danhSachVe.put("HC2026-002", new VeMau(1, true));

        danhSachVe.put("DNM2026-001", new VeMau(2, false));

        danhSachVe.put("NVL2026-001", new VeMau(3, false));
    }

    // Quét QR bằng camera
    private void quetMaQR() {

        GmsBarcodeScannerOptions options =
                new GmsBarcodeScannerOptions.Builder()
                        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                        .enableAutoZoom()
                        .build();

        GmsBarcodeScanner scanner =
                GmsBarcodeScanning.getClient(this, options);

        scanner.startScan()
                .addOnSuccessListener(barcode -> {

                    String maVe = barcode.getRawValue();

                    if (maVe == null || maVe.trim().isEmpty()) {

                        Toast.makeText(this,
                                "Không đọc được mã vé!",
                                Toast.LENGTH_SHORT).show();

                        return;
                    }

                    edtMaVe.setText(maVe.trim());
                    kiemTraVe();
                })
                .addOnCanceledListener(() -> {

                    Toast.makeText(this,
                            "Đã hủy quét mã QR!",
                            Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Không thể quét QR: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    // Chọn ảnh và đọc mã QR
    private void docQRTrongAnh(Uri uri) {

        BarcodeScannerOptions options =
                new BarcodeScannerOptions.Builder()
                        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                        .build();

        BarcodeScanner scanner =
                BarcodeScanning.getClient(options);

        try {

            InputImage image = InputImage.fromFilePath(this, uri);

            scanner.process(image)

                    .addOnSuccessListener(barcodes -> {

                        if (barcodes == null || barcodes.isEmpty()) {

                            hienThiKetQua(
                                    "KHÔNG TÌM THẤY QR",
                                    "Ảnh được chọn không chứa mã QR hợp lệ.",
                                    Color.RED
                            );

                            return;
                        }

                        String maVe = barcodes.get(0).getRawValue();

                        if (maVe == null || maVe.trim().isEmpty()) {

                            hienThiKetQua(
                                    "KHÔNG ĐỌC ĐƯỢC MÃ",
                                    "Không thể lấy nội dung từ mã QR.",
                                    Color.RED
                            );

                            return;
                        }

                        // Tự động điền mã vé
                        edtMaVe.setText(maVe.trim());

                        // Tự động kiểm tra vé
                        kiemTraVe();
                    })

                    .addOnFailureListener(e -> {

                        hienThiKetQua(
                                "LỖI ĐỌC ẢNH",
                                "Không thể đọc mã QR từ ảnh đã chọn.",
                                Color.RED
                        );
                    })

                    .addOnCompleteListener(task -> scanner.close());

        } catch (IOException e) {

            scanner.close();

            hienThiKetQua(
                    "LỖI ẢNH",
                    "Không thể mở ảnh được chọn.",
                    Color.RED
            );
        }
    }

    // Kiểm tra vé
    private void kiemTraVe() {

        String maVe = edtMaVe.getText()
                .toString()
                .trim()
                .toUpperCase();

        if (maVe.isEmpty()) {

            Toast.makeText(this,
                    "Vui lòng nhập hoặc chọn mã vé QR!",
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

        // Kiểm tra sự kiện
        if (ve.suKienId != suKienDangChon) {

            hienThiKetQua(
                    "SAI SỰ KIỆN",
                    "Vé không thuộc sự kiện đang được kiểm soát.",
                    Color.RED
            );

            return;
        }

        // Kiểm tra trạng thái sử dụng
        if (ve.daSuDung) {

            hienThiKetQua(
                    "ĐÃ SỬ DỤNG",
                    "Vé này đã được sử dụng trước đó.",
                    Color.rgb(230, 140, 0)
            );

            return;
        }

        // Ghi nhận vé đã sử dụng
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