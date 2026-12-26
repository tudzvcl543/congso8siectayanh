package vn.edu.vhu.ltdd.eventmanagementadmin;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import android.content.Intent;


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
            String matKhau = edtMatKhau.getText().toString();

            // Kiểm tra tài khoản và mật khẩu có bị trống không
            if (taiKhoan.isEmpty() || matKhau.isEmpty()) {

                Toast.makeText(this,
                        "Vui lòng nhập đầy đủ thông tin!",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            String url=((EditText)findViewById(R.id.serverUrl)).getText().toString();
            btnDangNhap.setEnabled(false);
            GateApi.worker.execute(()->{
                try{
                    GateApi session=GateApi.login(url,taiKhoan,matKhau);
                    runOnUiThread(()->{
                        if(isFinishing()||isDestroyed()) return;
                        GateApi.current=session;
                        edtMatKhau.setText("");
                        btnDangNhap.setEnabled(true);
                        if(session.user.equals("gate")) startActivity(new Intent(this,KiemSoatCongActivity.class));
                        else startActivity(new Intent(this,LiveEvents.class));
                    });
                }catch(Exception err){
                    runOnUiThread(()->{
                        btnDangNhap.setEnabled(true);
                        Toast.makeText(this,"Đăng nhập thất bại • "+err.getMessage(),Toast.LENGTH_LONG).show();
                    });
                }
            });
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
            GateApi.current=null;
            hienThiDangNhap();
        });
    }
}