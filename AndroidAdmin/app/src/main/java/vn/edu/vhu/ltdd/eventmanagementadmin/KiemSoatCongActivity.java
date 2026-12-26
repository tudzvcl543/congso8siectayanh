package vn.edu.vhu.ltdd.eventmanagementadmin;

import android.content.Intent;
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

public class KiemSoatCongActivity extends AppCompatActivity {

    LinearLayout layoutLuaChonQR;
    Button btnMoCamera;

    Button btnLichSuQuet;

    Spinner spnSuKienCong;
    EditText edtMaVe;

    Button btnKiemTraVe;
    Button btnQuetQR;
    Button btnChonAnhQR;

    TextView tvKetQua, tvChiTiet;

    ArrayList<String> danhSachSuKien;

    ActivityResultLauncher<String> chonAnhLauncher;

    CSDLSoatVe csdlSoatVe;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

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
        btnLichSuQuet = findViewById(R.id.btnLichSuQuet);

        tvKetQua = findViewById(R.id.tvKetQua);
        tvChiTiet = findViewById(R.id.tvChiTiet);

        layoutLuaChonQR = findViewById(R.id.layoutLuaChonQR);
        btnMoCamera = findViewById(R.id.btnMoCamera);

        csdlSoatVe = new CSDLSoatVe(this);

        khoiTaoDanhSachSuKien();

        btnKiemTraVe.setOnClickListener(v -> kiemTraVe());

        btnQuetQR.setOnClickListener(v -> {
            if (layoutLuaChonQR.getVisibility() == View.GONE) {
                layoutLuaChonQR.setVisibility(View.VISIBLE);
            } else {
                layoutLuaChonQR.setVisibility(View.GONE);
            }
        });

        btnMoCamera.setOnClickListener(v -> quetMaQR());

        btnChonAnhQR.setOnClickListener(v ->
                chonAnhLauncher.launch("image/*")
        );

        btnLichSuQuet.setOnClickListener(v -> {
            Intent intent = new Intent(
                    KiemSoatCongActivity.this,
                    LichSuQuetActivity.class
            );
            startActivity(intent);
        });
    }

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

                        edtMaVe.setText(maVe.trim());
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

    // Kiểm tra vé bằng dữ liệu SQLite trên thiết bị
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

        int suKienDangChon =
                spnSuKienCong.getSelectedItemPosition() + 1;

        CSDLSoatVe.KetQuaSoatVe ketQua =
                csdlSoatVe.kiemTraVaGhiNhan(
                        maVe,
                        suKienDangChon
                );

        int mauSac;

        switch (ketQua.ketQua) {

            case "HỢP LỆ":
                mauSac = Color.rgb(0, 150, 80);
                break;

            case "ĐÃ SỬ DỤNG":
                mauSac = Color.rgb(230, 140, 0);
                break;

            default:
                mauSac = Color.RED;
                break;
        }

        hienThiKetQua(
                ketQua.ketQua,
                ketQua.chiTiet,
                mauSac
        );

        Toast.makeText(
                this,
                "Lượt quét chờ đồng bộ: " +
                        csdlSoatVe.demLuotChoDongBo(),
                Toast.LENGTH_SHORT
        ).show();
    }

    private void hienThiKetQua(
            String ketQua,
            String chiTiet,
            int mauSac
    ) {

        tvKetQua.setText(ketQua);
        tvKetQua.setTextColor(mauSac);
        tvChiTiet.setText(chiTiet);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (csdlSoatVe != null) {
            csdlSoatVe.close();
        }
    }
}