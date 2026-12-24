package vn.edu.vhu.ltdd.eventmanagementadmin;

import android.os.Bundle;
import android.app.AlertDialog;
import android.net.Uri;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import java.util.ArrayList;
import java.util.Locale;

public class QuanLySuKienActivity extends AppCompatActivity {

    Button btnThemSuKien;
    ListView lvDanhSachSuKien;

    ArrayList<SuKien> danhSachSuKien;
    ArrayAdapter<SuKien> adapter;

    EditText edtTen, edtMoTa, edtDiaDiem;
    EditText edtBatDau, edtKetThuc;

    Spinner spnTrangThai;

    ImageView imgAnhBia;
    Uri anhDangChon;

    ActivityResultLauncher<String> chonAnhLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quan_ly_su_kien);

        btnThemSuKien = findViewById(R.id.btnThemSuKien);
        lvDanhSachSuKien = findViewById(R.id.lvDanhSachSuKien);

        // Chọn ảnh từ thư viện
        chonAnhLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        anhDangChon = uri;

                        if (imgAnhBia != null) {
                            imgAnhBia.setImageURI(uri);
                        }
                    }
                }
        );

        // Khởi tạo danh sách
        danhSachSuKien = new ArrayList<>();

        // Sự kiện mẫu
        danhSachSuKien.add(new SuKien(
                "Hội chợ sinh viên 2026",
                "Ngày hội giao lưu sinh viên",
                "TP.HCM",
                "20/12/2026",
                "21/12/2026",
                "ĐANG_MỞ",
                ""
        ));

        danhSachSuKien.add(new SuKien(
                "Đêm nhạc mùa đông",
                "Chương trình âm nhạc cuối năm",
                "TP.HCM",
                "25/12/2026",
                "25/12/2026",
                "SẮP_DIỄN_RA",
                ""
        ));

        danhSachSuKien.add(new SuKien(
                "Ngày hội việc làm",
                "Kết nối doanh nghiệp và sinh viên",
                "TP.HCM",
                "30/12/2026",
                "30/12/2026",
                "ĐANG_MỞ",
                ""
        ));

        // Hiển thị danh sách sự kiện dạng thẻ
        adapter = new ArrayAdapter<SuKien>(
                this,
                android.R.layout.simple_list_item_1,
                danhSachSuKien
        ) {
            @Override
            public View getView(
                    int position,
                    View convertView,
                    ViewGroup parent
            ) {

                SuKien suKien = getItem(position);

                if (suKien == null) {
                    return new View(QuanLySuKienActivity.this);
                }

                // Màu nền pastel luân phiên
                String[] mauNen = {
                        "#EAF2FF",
                        "#EAF7F0",
                        "#FFF4E5",
                        "#F4EDFA"
                };

                // Khung sự kiện
                LinearLayout card = new LinearLayout(
                        QuanLySuKienActivity.this
                );

                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setGravity(Gravity.CENTER_VERTICAL);
                card.setPadding(dp(12), dp(12), dp(12), dp(12));

                GradientDrawable nenCard = new GradientDrawable();
                nenCard.setColor(Color.parseColor(
                        mauNen[position % mauNen.length]
                ));
                nenCard.setCornerRadius(dp(14));
                nenCard.setStroke(
                        dp(1),
                        Color.parseColor("#DCE4EF")
                );

                card.setBackground(nenCard);
                card.setElevation(dp(2));

                card.setLayoutParams(
                        new android.widget.AbsListView.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                );

                // Ảnh bìa sự kiện
                ImageView img = new ImageView(
                        QuanLySuKienActivity.this
                );

                img.setScaleType(ImageView.ScaleType.CENTER_CROP);

                String anhBia = suKien.getAnhBia();

                if (anhBia != null && !anhBia.isEmpty()) {
                    try {
                        img.setImageURI(Uri.parse(anhBia));
                    } catch (Exception e) {
                        img.setImageResource(android.R.drawable.ic_menu_gallery);
                    }
                } else {
                    img.setImageResource(android.R.drawable.ic_menu_gallery);
                }

                LinearLayout.LayoutParams anhParams =
                        new LinearLayout.LayoutParams(
                                dp(90),
                                dp(105)
                        );

                anhParams.setMargins(0, 0, dp(12), 0);

                card.addView(img, anhParams);

                // Nội dung sự kiện
                LinearLayout noiDung = new LinearLayout(
                        QuanLySuKienActivity.this
                );

                noiDung.setOrientation(LinearLayout.VERTICAL);

                LinearLayout.LayoutParams noiDungParams =
                        new LinearLayout.LayoutParams(
                                0,
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                1
                        );

                card.addView(noiDung, noiDungParams);

                // Tên sự kiện
                TextView tvTen = taoDongThongTin(
                        suKien.getTen(),
                        17,
                        "#164B8B"
                );

                tvTen.setTypeface(null, android.graphics.Typeface.BOLD);

                // Mô tả
                TextView tvMoTa = taoDongThongTin(
                        suKien.getMoTa(),
                        13,
                        "#555555"
                );

                // Địa điểm
                TextView tvDiaDiem = taoDongThongTin(
                        "Địa điểm: " + suKien.getDiaDiem(),
                        13,
                        "#444444"
                );

                // Thời gian
                TextView tvThoiGian = taoDongThongTin(
                        "Thời gian: "
                                + suKien.getThoiGianBatDau()
                                + " - "
                                + suKien.getThoiGianKetThuc(),
                        12,
                        "#555555"
                );

                // Trạng thái
                String trangThai = suKien.getTrangThai();

                if (trangThai == null) {
                    trangThai = "CHƯA CẬP NHẬT";
                }

                int mauTrangThai;

                if (trangThai.contains("ĐANG_MỞ")) {
                    mauTrangThai = Color.rgb(22, 131, 74);
                } else if (trangThai.contains("SẮP_DIỄN_RA")) {
                    mauTrangThai = Color.rgb(4, 104, 215);
                } else if (trangThai.contains("ĐÃ_HỦY")) {
                    mauTrangThai = Color.rgb(198, 40, 40);
                } else {
                    mauTrangThai = Color.GRAY;
                }

                TextView tvTrangThai = taoDongThongTin(
                        "Trạng thái: " + trangThai.replace("_", " "),
                        12,
                        "#" + String.format(
                                Locale.getDefault(),
                                "%06X",
                                0xFFFFFF & mauTrangThai
                        )
                );

                tvTrangThai.setTypeface(
                        null,
                        android.graphics.Typeface.BOLD
                );

                noiDung.addView(tvTen);
                noiDung.addView(tvMoTa);
                noiDung.addView(tvDiaDiem);
                noiDung.addView(tvThoiGian);
                noiDung.addView(tvTrangThai);

                return card;
            }
        };

        lvDanhSachSuKien.setAdapter(adapter);

// Khoảng cách giữa các thẻ
        lvDanhSachSuKien.setDivider(
                new android.graphics.drawable.ColorDrawable(
                        Color.TRANSPARENT
                )
        );

        lvDanhSachSuKien.setDividerHeight(dp(12));
        lvDanhSachSuKien.setPadding(0, dp(8), 0, dp(8));
        lvDanhSachSuKien.setClipToPadding(false);

        // Thêm sự kiện
        btnThemSuKien.setOnClickListener(v -> themSuKien());

        // Nhấn vào để sửa
        lvDanhSachSuKien.setOnItemClickListener(
                (parent, view, position, id) -> suaSuKien(position)
        );

        // Nhấn giữ để xóa
        lvDanhSachSuKien.setOnItemLongClickListener(
                (parent, view, position, id) -> {
                    xoaSuKien(position);
                    return true;
                }
        );
    }

    // Tạo form nhập thông tin
    private LinearLayout taoForm(SuKien suKien) {

        anhDangChon = null;

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 10, 40, 10);

        // Ảnh bìa
        imgAnhBia = new ImageView(this);

        imgAnhBia.setLayoutParams(
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        400
                )
        );

        imgAnhBia.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imgAnhBia.setImageResource(android.R.drawable.ic_menu_gallery);

        Button btnChonAnh = new Button(this);
        btnChonAnh.setText("Chọn ảnh bìa");

        btnChonAnh.setOnClickListener(v ->
                chonAnhLauncher.launch("image/*")
        );

        // Các ô nhập thông tin
        edtTen = new EditText(this);
        edtTen.setHint("Tên sự kiện");

        edtMoTa = new EditText(this);
        edtMoTa.setHint("Mô tả sự kiện");
        edtMoTa.setMinLines(2);
        edtMoTa.setGravity(Gravity.TOP);

        edtDiaDiem = new EditText(this);
        edtDiaDiem.setHint("Địa điểm tổ chức");

        edtBatDau = new EditText(this);
        edtBatDau.setHint("Ngày bắt đầu (VD: 20/12/2026)");

        edtKetThuc = new EditText(this);
        edtKetThuc.setHint("Ngày kết thúc (VD: 21/12/2026)");

        // Trạng thái
        spnTrangThai = new Spinner(this);

        String[] trangThai = {
                "SẮP_DIỄN_RA",
                "ĐANG_MỞ",
                "ĐÃ_KẾT_THÚC",
                "ĐÃ_HỦY"
        };

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                trangThai
        );

        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spnTrangThai.setAdapter(spinnerAdapter);

        // Thêm các thành phần vào form
        layout.addView(imgAnhBia);
        layout.addView(btnChonAnh);
        layout.addView(edtTen);
        layout.addView(edtMoTa);
        layout.addView(edtDiaDiem);
        layout.addView(edtBatDau);
        layout.addView(edtKetThuc);
        layout.addView(spnTrangThai);

        // Nếu đang sửa thì hiển thị thông tin cũ
        if (suKien != null) {

            edtTen.setText(suKien.getTen());
            edtMoTa.setText(suKien.getMoTa());
            edtDiaDiem.setText(suKien.getDiaDiem());
            edtBatDau.setText(suKien.getThoiGianBatDau());
            edtKetThuc.setText(suKien.getThoiGianKetThuc());

            if (suKien.getAnhBia() != null
                    && !suKien.getAnhBia().isEmpty()) {

                anhDangChon = Uri.parse(suKien.getAnhBia());
                imgAnhBia.setImageURI(anhDangChon);
            }

            for (int i = 0; i < trangThai.length; i++) {

                if (trangThai[i].equals(suKien.getTrangThai())) {
                    spnTrangThai.setSelection(i);
                    break;
                }
            }
        }

        return layout;
    }

    // Thêm sự kiện
    private void themSuKien() {

        LinearLayout layout = taoForm(null);

        new AlertDialog.Builder(this)
                .setTitle("Thêm sự kiện")
                .setView(layout)
                .setPositiveButton("Thêm", (dialog, which) -> {

                    String ten = edtTen.getText().toString().trim();
                    String moTa = edtMoTa.getText().toString().trim();
                    String diaDiem = edtDiaDiem.getText().toString().trim();
                    String batDau = edtBatDau.getText().toString().trim();
                    String ketThuc = edtKetThuc.getText().toString().trim();

                    String trangThai =
                            spnTrangThai.getSelectedItem().toString();

                    if (ten.isEmpty() || moTa.isEmpty()
                            || diaDiem.isEmpty()
                            || batDau.isEmpty() || ketThuc.isEmpty()) {

                        Toast.makeText(this,
                                "Vui lòng nhập đầy đủ thông tin!",
                                Toast.LENGTH_SHORT).show();

                        return;
                    }

                    String anhBia = anhDangChon != null
                            ? anhDangChon.toString() : "";

                    SuKien suKien = new SuKien(
                            ten, moTa, diaDiem,
                            batDau, ketThuc, trangThai, anhBia
                    );

                    danhSachSuKien.add(suKien);
                    adapter.notifyDataSetChanged();

                    Toast.makeText(this,
                            "Thêm sự kiện thành công!",
                            Toast.LENGTH_SHORT).show();

                    anhDangChon = null;
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    // Sửa sự kiện
    private void suaSuKien(int position) {

        SuKien suKien = danhSachSuKien.get(position);

        LinearLayout layout = taoForm(suKien);

        new AlertDialog.Builder(this)
                .setTitle("Sửa sự kiện")
                .setView(layout)
                .setPositiveButton("Lưu", (dialog, which) -> {

                    String ten = edtTen.getText().toString().trim();
                    String moTa = edtMoTa.getText().toString().trim();
                    String diaDiem = edtDiaDiem.getText().toString().trim();
                    String batDau = edtBatDau.getText().toString().trim();
                    String ketThuc = edtKetThuc.getText().toString().trim();

                    String trangThai =
                            spnTrangThai.getSelectedItem().toString();

                    if (ten.isEmpty() || moTa.isEmpty()
                            || diaDiem.isEmpty()
                            || batDau.isEmpty() || ketThuc.isEmpty()) {

                        Toast.makeText(this,
                                "Vui lòng nhập đầy đủ thông tin!",
                                Toast.LENGTH_SHORT).show();

                        return;
                    }

                    String anhBia = anhDangChon != null
                            ? anhDangChon.toString()
                            : suKien.getAnhBia();

                    suKien.capNhat(
                            ten, moTa, diaDiem,
                            batDau, ketThuc, trangThai, anhBia
                    );

                    adapter.notifyDataSetChanged();

                    Toast.makeText(this,
                            "Cập nhật thành công!",
                            Toast.LENGTH_SHORT).show();

                    anhDangChon = null;
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    // Xóa sự kiện
    private void xoaSuKien(int position) {

        new AlertDialog.Builder(this)
                .setTitle("Xóa sự kiện")
                .setMessage("Bạn có chắc chắn muốn xóa sự kiện này?")
                .setPositiveButton("Xóa", (dialog, which) -> {

                    danhSachSuKien.remove(position);
                    adapter.notifyDataSetChanged();

                    Toast.makeText(this,
                            "Đã xóa sự kiện!",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
    // Tạo TextView dùng trong thẻ sự kiện
    private TextView taoDongThongTin(
            String noiDung,
            int kichThuoc,
            String mauSac
    ) {

        TextView textView = new TextView(this);

        textView.setText(noiDung);
        textView.setTextSize(kichThuoc);
        textView.setTextColor(Color.parseColor(mauSac));
        textView.setPadding(0, dp(3), 0, dp(3));

        return textView;
    }

    // Chuyển dp sang pixel
    private int dp(int giaTri) {

        return Math.round(
                giaTri * getResources()
                        .getDisplayMetrics().density
        );
    }
}