package vn.edu.vhu.ltdd.eventmanagementadmin;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.util.Patterns;
import android.content.Intent;
import java.util.regex.Pattern;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText edtTaiKhoan, edtMatKhau;
    Button btnDangNhap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        hienThiDangNhap();
    }

    // Hiển thị màn hình đăng nhập
    private void hienThiDangNhap() {

        setContentView(R.layout.activity_main);

        edtTaiKhoan = findViewById(R.id.edtTaiKhoan);
        edtMatKhau = findViewById(R.id.edtMatKhau);
        btnDangNhap = findViewById(R.id.btnDangNhap);

        btnDangNhap.setOnClickListener(v -> {

            String taiKhoan = edtTaiKhoan.getText().toString().trim();
            String matKhau = edtMatKhau.getText().toString().trim();

            // Kiểm tra tài khoản và mật khẩu có bị trống không
            if (taiKhoan.isEmpty() || matKhau.isEmpty()) {

                Toast.makeText(this,
                        "Vui lòng nhập đầy đủ thông tin!",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            // Kiểm tra số điện thoại có đúng 10 số không
            boolean laSoDienThoai = taiKhoan.matches("[0-9]{10}");

            // Kiểm tra email có đúng cú pháp và thuộc Gmail không
            boolean laEmail = Patterns.EMAIL_ADDRESS
                    .matcher(taiKhoan).matches()
                    && taiKhoan.toLowerCase().endsWith("@gmail.com");

            if (laSoDienThoai || laEmail) {

                hienThiTrangChu();

            } else {

                Toast.makeText(this,
                        "Số điện thoại phải có 10 số hoặc email phải đúng định dạng @gmail.com!",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    // Hiển thị trang chủ Admin
    private void hienThiTrangChu() {

        setContentView(R.layout.activity_trang_chu_admin);

        Button btnSuKien = findViewById(R.id.btnQuanLySuKien);
        Button btnVe = findViewById(R.id.btnQuanLyVe);
        Button btnKhuVuc = findViewById(R.id.btnQuanLyKhuVucGhe);
        Button btnMaGiamGia = findViewById(R.id.btnQuanLyMaGiamGia);
        Button btnVeMoi = findViewById(R.id.btnQuanLyVeMoi);
        Button btnCong = findViewById(R.id.btnKiemSoatCong);
        Button btnDangXuat = findViewById(R.id.btnDangXuat);
        Button btnBaoCao = findViewById(R.id.btnBaoCao);

        btnSuKien.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    QuanLySuKienActivity.class
            );

            startActivity(intent);
        });

        btnVe.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    QuanLyVeActivity.class
            );
            startActivity(intent);
        });

        btnKhuVuc.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    QuanLyKhuVucActivity.class
            );
            startActivity(intent);
        });

        btnMaGiamGia.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    QuanLyMaGiamGiaActivity.class
            );
            startActivity(intent);
        });

        btnVeMoi.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    QuanLyVeMoiActivity.class
            );

            startActivity(intent);
        });

        btnCong.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    KiemSoatCongActivity.class
            );

            startActivity(intent);
        });

        btnBaoCao.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    BaoCaoThongKeActivity.class
            );

            startActivity(intent);
        });

        btnDangXuat.setOnClickListener(v -> {
            hienThiDangNhap();
        });
    }
}