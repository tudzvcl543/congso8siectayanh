package vn.edu.vhu.ltdd.eventmanagementadmin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Toast;
import android.widget.AdapterView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.TextView;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class QuanLyMaGiamGiaActivity extends AppCompatActivity {

    Spinner spnSuKienGiamGia;
    Button btnThemMaGiamGia;
    ListView lvDanhSachMaGiamGia;

    ArrayList<String> danhSachSuKien;
    ArrayList<MaGiamGia> danhSachMaGiamGia;
    ArrayList<String> danhSachHienThi;
    ArrayList<MaGiamGia> danhSachDangHienThi;

    ArrayAdapter<String> adapterSuKien;
    ArrayAdapter<String> adapterMaGiamGia;

    int idTiepTheo = 1;

    // Model mã giảm giá
    static class MaGiamGia {

        int id;
        int suKienId;
        String ma;
        int phanTramGiam;
        int soLuotToiDa;
        int daSuDung;
        String ngayHetHan;

        MaGiamGia(
                int id,
                int suKienId,
                String ma,
                int phanTramGiam,
                int soLuotToiDa,
                int daSuDung,
                String ngayHetHan
        ) {
            this.id = id;
            this.suKienId = suKienId;
            this.ma = ma;
            this.phanTramGiam = phanTramGiam;
            this.soLuotToiDa = soLuotToiDa;
            this.daSuDung = daSuDung;
            this.ngayHetHan = ngayHetHan;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quan_ly_ma_giam_gia);

        spnSuKienGiamGia = findViewById(R.id.spnSuKienGiamGia);
        btnThemMaGiamGia = findViewById(R.id.btnThemMaGiamGia);
        lvDanhSachMaGiamGia = findViewById(R.id.lvDanhSachMaGiamGia);

        danhSachSuKien = new ArrayList<>();
        danhSachMaGiamGia = new ArrayList<>();
        danhSachHienThi = new ArrayList<>();
        danhSachDangHienThi = new ArrayList<>();

        khoiTaoDuLieuMau();

        adapterSuKien = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                danhSachSuKien
        );

        adapterSuKien.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spnSuKienGiamGia.setAdapter(adapterSuKien);

        adapterMaGiamGia = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_list_item_1,
                danhSachHienThi
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {

                TextView item = (TextView) super.getView(
                        position,
                        convertView,
                        parent
                );

                // Các màu nền pastel luân phiên
                String[] mauNen = {
                        "#EAF2FF",
                        "#EAF7F0",
                        "#FFF4E5",
                        "#F4EDFA"
                };

                GradientDrawable background = new GradientDrawable();

                background.setShape(GradientDrawable.RECTANGLE);
                background.setColor(
                        Color.parseColor(mauNen[position % mauNen.length])
                );

                background.setCornerRadius(dp(12));

                background.setStroke(
                        dp(1),
                        Color.parseColor("#D8E1ED")
                );

                item.setBackground(background);

                item.setTextColor(Color.parseColor("#263445"));
                item.setTextSize(15);
                item.setTypeface(Typeface.DEFAULT);
                item.setGravity(Gravity.CENTER_VERTICAL);

                item.setPadding(
                        dp(16),
                        dp(14),
                        dp(16),
                        dp(14)
                );

                item.setMinHeight(dp(110));
                item.setLineSpacing(dp(3), 1.0f);
                item.setElevation(dp(2));

                return item;
            }
        };

        lvDanhSachMaGiamGia.setAdapter(adapterMaGiamGia);

// Tạo khoảng cách giữa các thẻ
        lvDanhSachMaGiamGia.setDivider(
                new ColorDrawable(Color.TRANSPARENT)
        );

        lvDanhSachMaGiamGia.setDividerHeight(dp(12));

        spnSuKienGiamGia.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            android.view.View view,
                            int position,
                            long id
                    ) {
                        hienThiDanhSachMaGiamGia();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );

        btnThemMaGiamGia.setOnClickListener(
                v -> hienThiFormThemMa()
        );

        // Nhấn giữ mã giảm giá để xóa
        lvDanhSachMaGiamGia.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    if (position >= 0 &&
                            position < danhSachDangHienThi.size()) {

                        xacNhanXoa(
                                danhSachDangHienThi.get(position)
                        );
                    }

                    return true;
                }
        );
    }

    // Dữ liệu mẫu
    private void khoiTaoDuLieuMau() {

        danhSachSuKien.add("Hội chợ sinh viên 2026");
        danhSachSuKien.add("Đêm nhạc mùa đông");
        danhSachSuKien.add("Ngày hội việc làm");

        danhSachMaGiamGia.add(
                new MaGiamGia(
                        idTiepTheo++, 1,
                        "SALE20", 20, 100, 0, "2027-06-30"
                )
        );

        danhSachMaGiamGia.add(
                new MaGiamGia(
                        idTiepTheo++, 1,
                        "VIP30", 30, 50, 0, "2027-03-31"
                )
        );

        danhSachMaGiamGia.add(
                new MaGiamGia(
                        idTiepTheo++, 1,
                        "STUDENT10", 10, 200, 0, "2027-12-31"
                )
        );
    }

    // Form thêm mã giảm giá
    private void hienThiFormThemMa() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(layout);

        EditText edtMa = taoONhap("Mã giảm giá (VD: SALE20)");
        EditText edtPhanTram = taoONhap("Phần trăm giảm giá (%)");
        EditText edtSoLuot = taoONhap("Số lượt sử dụng tối đa");
        EditText edtNgayHetHan = taoONhap("Ngày hết hạn (YYYY-MM-DD)");

        edtMa.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
        );

        edtPhanTram.setInputType(InputType.TYPE_CLASS_NUMBER);
        edtSoLuot.setInputType(InputType.TYPE_CLASS_NUMBER);

        layout.addView(edtMa);
        layout.addView(edtPhanTram);
        layout.addView(edtSoLuot);
        layout.addView(edtNgayHetHan);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Thêm mã giảm giá")
                .setView(scrollView)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Thêm", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String ma = edtMa.getText()
                                .toString().trim().toUpperCase();

                        String phanTramText = edtPhanTram.getText()
                                .toString().trim();

                        String soLuotText = edtSoLuot.getText()
                                .toString().trim();

                        String ngayHetHan = edtNgayHetHan.getText()
                                .toString().trim();

                        if (ma.isEmpty() ||
                                phanTramText.isEmpty() ||
                                soLuotText.isEmpty() ||
                                ngayHetHan.isEmpty()) {

                            thongBao("Vui lòng nhập đầy đủ thông tin!");
                            return;
                        }

                        if (!ma.matches("[A-Z0-9_-]{3,20}")) {
                            thongBao("Mã giảm giá phải có 3-20 ký tự chữ hoặc số!");
                            return;
                        }

                        try {

                            int phanTram = Integer.parseInt(phanTramText);
                            int soLuot = Integer.parseInt(soLuotText);

                            if (phanTram < 1 || phanTram > 100) {
                                thongBao("Phần trăm giảm phải từ 1 đến 100!");
                                return;
                            }

                            if (soLuot <= 0) {
                                thongBao("Số lượt sử dụng phải lớn hơn 0!");
                                return;
                            }

                            if (!ngayHopLe(ngayHetHan)) {
                                thongBao("Ngày hết hạn không hợp lệ hoặc đã qua!");
                                return;
                            }

                            // Kiểm tra mã trùng
                            for (MaGiamGia item : danhSachMaGiamGia) {

                                if (item.ma.equalsIgnoreCase(ma)) {
                                    thongBao("Mã giảm giá đã tồn tại!");
                                    return;
                                }
                            }

                            int suKienId =
                                    spnSuKienGiamGia.getSelectedItemPosition() + 1;

                            MaGiamGia maMoi = new MaGiamGia(
                                    idTiepTheo++,
                                    suKienId,
                                    ma,
                                    phanTram,
                                    soLuot,
                                    0,
                                    ngayHetHan
                            );

                            danhSachMaGiamGia.add(maMoi);

                            hienThiDanhSachMaGiamGia();

                            thongBao("Thêm mã giảm giá thành công!");

                            dialog.dismiss();

                        } catch (NumberFormatException e) {

                            thongBao("Thông tin số không hợp lệ!");
                        }
                    });
        });

        dialog.show();
    }

    // Kiểm tra ngày hết hạn
    private boolean ngayHopLe(String ngay) {

        try {

            SimpleDateFormat sdf =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.US);

            sdf.setLenient(false);

            Date date = sdf.parse(ngay);

            if (date == null || !sdf.format(date).equals(ngay)) {
                return false;
            }

            String homNay = sdf.format(new Date());

            return ngay.compareTo(homNay) >= 0;

        } catch (Exception e) {

            return false;
        }
    }

    // Hiển thị danh sách theo sự kiện
    private void hienThiDanhSachMaGiamGia() {

        danhSachHienThi.clear();
        danhSachDangHienThi.clear();

        int suKienId =
                spnSuKienGiamGia.getSelectedItemPosition() + 1;

        for (MaGiamGia item : danhSachMaGiamGia) {

            if (item.suKienId == suKienId) {

                danhSachDangHienThi.add(item);

                String thongTin =
                        "Mã: " + item.ma
                                + "\nGiảm giá: " + item.phanTramGiam + "%"
                                + "\nĐã sử dụng: " + item.daSuDung
                                + "/" + item.soLuotToiDa
                                + "\nHết hạn: " + item.ngayHetHan;

                danhSachHienThi.add(thongTin);
            }
        }

        adapterMaGiamGia.notifyDataSetChanged();
    }

    // Xác nhận xóa
    private void xacNhanXoa(MaGiamGia item) {

        new AlertDialog.Builder(this)
                .setTitle("Xóa mã giảm giá")
                .setMessage(
                        "Bạn có chắc muốn xóa mã "
                                + item.ma + " không?"
                )
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {

                    danhSachMaGiamGia.remove(item);

                    hienThiDanhSachMaGiamGia();

                    thongBao("Đã xóa mã giảm giá!");
                })
                .show();
    }

    // Tạo ô nhập
    private EditText taoONhap(String hint) {

        EditText editText = new EditText(this);
        editText.setHint(hint);

        editText.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        return editText;
    }

    private void thongBao(String noiDung) {

        Toast.makeText(
                this,
                noiDung,
                Toast.LENGTH_SHORT
        ).show();
    }
    private int dp(int value) {
        return Math.round(
                value * getResources()
                        .getDisplayMetrics().density
        );
    }
}