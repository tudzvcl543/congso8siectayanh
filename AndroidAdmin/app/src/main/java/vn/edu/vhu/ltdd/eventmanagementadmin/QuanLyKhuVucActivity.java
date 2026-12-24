package vn.edu.vhu.ltdd.eventmanagementadmin;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class QuanLyKhuVucActivity extends AppCompatActivity {

    Spinner spnSuKienKhuVuc, spnKhuVuc;

    Button btnThemKhuVuc, btnSuaKhuVuc;
    Button btnXoaKhuVuc, btnThemHang;

    TextView tvThongBaoKhuVuc;
    LinearLayout layoutDanhSachHang;

    ArrayList<String> danhSachSuKien = new ArrayList<>();
    ArrayList<KhuVuc> danhSachKhuVuc = new ArrayList<>();
    ArrayList<KhuVuc> danhSachKhuVucDangHienThi = new ArrayList<>();

    ArrayAdapter<String> adapterSuKien;
    ArrayAdapter<String> adapterKhuVuc;

    int idKhuVucTiepTheo = 1;

    // ================= MODEL KHU VỰC =================

    static class KhuVuc {
        int id;
        int suKienId;
        String ten;

        ArrayList<HangGhe> danhSachHang = new ArrayList<>();

        KhuVuc(int id, int suKienId, String ten) {
            this.id = id;
            this.suKienId = suKienId;
            this.ten = ten;
        }
    }

    // ================= MODEL HÀNG GHẾ =================

    static class HangGhe {
        String ten;
        ArrayList<Ghe> danhSachGhe = new ArrayList<>();

        HangGhe(String ten) {
            this.ten = ten;
        }
    }

    // ================= MODEL GHẾ =================

    static class Ghe {
        String maGhe;
        String trangThai;

        Ghe(String maGhe, String trangThai) {
            this.maGhe = maGhe;
            this.trangThai = trangThai;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quan_ly_khu_vuc);

        spnSuKienKhuVuc = findViewById(R.id.spnSuKienKhuVuc);
        spnKhuVuc = findViewById(R.id.spnKhuVuc);

        btnThemKhuVuc = findViewById(R.id.btnThemKhuVuc);
        btnSuaKhuVuc = findViewById(R.id.btnSuaKhuVuc);
        btnXoaKhuVuc = findViewById(R.id.btnXoaKhuVuc);
        btnThemHang = findViewById(R.id.btnThemHang);

        tvThongBaoKhuVuc = findViewById(R.id.tvThongBaoKhuVuc);
        layoutDanhSachHang = findViewById(R.id.layoutDanhSachHang);

        khoiTaoDuLieuMau();

        adapterSuKien = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                danhSachSuKien
        );

        adapterSuKien.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spnSuKienKhuVuc.setAdapter(adapterSuKien);

        spnSuKienKhuVuc.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        capNhatDanhSachKhuVuc();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent
                    ) {
                    }
                }
        );

        spnKhuVuc.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        hienThiDanhSachHang();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent
                    ) {
                    }
                }
        );

        btnThemKhuVuc.setOnClickListener(v -> themKhuVuc());
        btnSuaKhuVuc.setOnClickListener(v -> suaKhuVuc());
        btnXoaKhuVuc.setOnClickListener(v -> xoaKhuVuc());
        btnThemHang.setOnClickListener(v -> themHang());

        capNhatDanhSachKhuVuc();
    }

    // ================= DỮ LIỆU MẪU =================

    private void khoiTaoDuLieuMau() {

        danhSachSuKien.add("Hội chợ sinh viên 2026");
        danhSachSuKien.add("Đêm nhạc mùa đông");
        danhSachSuKien.add("Ngày hội việc làm");

        KhuVuc vip = taoKhuVucMau(1, "Khu VIP");

        vip.danhSachHang.add(
                taoHangMau("A", "TRONG", "DA_BAN", "TRONG", "KHOA")
        );

        vip.danhSachHang.add(
                taoHangMau("B", "TRONG", "DANG_GIU", "TRONG", "TRONG")
        );

        danhSachKhuVuc.add(vip);

        KhuVuc thuong = taoKhuVucMau(1, "Khu thường");

        thuong.danhSachHang.add(
                taoHangMau("A", "TRONG", "TRONG", "TRONG", "TRONG")
        );

        thuong.danhSachHang.add(
                taoHangMau("B", "TRONG", "DA_BAN", "TRONG", "TRONG")
        );

        danhSachKhuVuc.add(thuong);

        KhuVuc amNhac = taoKhuVucMau(2, "Khu sân khấu");

        amNhac.danhSachHang.add(
                taoHangMau("A", "TRONG", "TRONG", "DA_BAN", "TRONG")
        );

        danhSachKhuVuc.add(amNhac);

        idKhuVucTiepTheo = 4;
    }

    private KhuVuc taoKhuVucMau(int suKienId, String ten) {
        return new KhuVuc(
                idKhuVucTiepTheo++,
                suKienId,
                ten
        );
    }

    private HangGhe taoHangMau(String ten, String... trangThais) {

        HangGhe hang = new HangGhe(ten);

        for (int i = 0; i < trangThais.length; i++) {

            String ma = ten + String.format(
                    Locale.getDefault(),
                    "%02d",
                    i + 1
            );

            hang.danhSachGhe.add(
                    new Ghe(ma, trangThais[i])
            );
        }

        return hang;
    }

    // ================= KHU VỰC =================

    private KhuVuc layKhuVucDangChon() {

        int position = spnKhuVuc.getSelectedItemPosition();

        if (position < 0 ||
                position >= danhSachKhuVucDangHienThi.size()) {
            return null;
        }

        return danhSachKhuVucDangHienThi.get(position);
    }

    private void capNhatDanhSachKhuVuc() {

        danhSachKhuVucDangHienThi.clear();

        int suKienId =
                spnSuKienKhuVuc.getSelectedItemPosition() + 1;

        ArrayList<String> tenKhuVuc = new ArrayList<>();

        for (KhuVuc khu : danhSachKhuVuc) {

            if (khu.suKienId == suKienId) {

                danhSachKhuVucDangHienThi.add(khu);
                tenKhuVuc.add(khu.ten);
            }
        }

        adapterKhuVuc = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                tenKhuVuc
        );

        adapterKhuVuc.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spnKhuVuc.setAdapter(adapterKhuVuc);

        hienThiDanhSachHang();
    }

    private void themKhuVuc() {

        hienThiDialogNhap(
                "Thêm khu vực",
                "Tên khu vực (VD: Khu VIP)",
                "",
                "Thêm",
                ten -> {

                    if (ten.isEmpty()) {
                        thongBao("Vui lòng nhập tên khu vực!");
                        return false;
                    }

                    int suKienId =
                            spnSuKienKhuVuc.getSelectedItemPosition() + 1;

                    for (KhuVuc khu : danhSachKhuVuc) {

                        if (khu.suKienId == suKienId
                                && khu.ten.equalsIgnoreCase(ten)) {

                            thongBao("Khu vực đã tồn tại!");
                            return false;
                        }
                    }

                    danhSachKhuVuc.add(
                            new KhuVuc(
                                    idKhuVucTiepTheo++,
                                    suKienId,
                                    ten
                            )
                    );

                    capNhatDanhSachKhuVuc();

                    spnKhuVuc.setSelection(
                            danhSachKhuVucDangHienThi.size() - 1
                    );

                    thongBao("Thêm khu vực thành công!");
                    return true;
                }
        );
    }

    private void suaKhuVuc() {

        KhuVuc khu = layKhuVucDangChon();

        if (khu == null) {
            thongBao("Vui lòng chọn khu vực!");
            return;
        }

        hienThiDialogNhap(
                "Sửa khu vực",
                "Tên khu vực",
                khu.ten,
                "Lưu",
                ten -> {

                    if (ten.isEmpty()) {
                        thongBao("Tên khu vực không được để trống!");
                        return false;
                    }

                    for (KhuVuc k : danhSachKhuVuc) {

                        if (k != khu
                                && k.suKienId == khu.suKienId
                                && k.ten.equalsIgnoreCase(ten)) {

                            thongBao("Tên khu vực đã tồn tại!");
                            return false;
                        }
                    }

                    khu.ten = ten;

                    capNhatDanhSachKhuVuc();

                    thongBao("Cập nhật khu vực thành công!");
                    return true;
                }
        );
    }

    private void xoaKhuVuc() {

        KhuVuc khu = layKhuVucDangChon();

        if (khu == null) {
            thongBao("Vui lòng chọn khu vực!");
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Xóa khu vực")
                .setMessage(
                        "Bạn có chắc muốn xóa "
                                + khu.ten
                                + " cùng toàn bộ hàng và ghế bên trong không?"
                )
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {

                    danhSachKhuVuc.remove(khu);

                    capNhatDanhSachKhuVuc();

                    thongBao("Đã xóa khu vực!");
                })
                .show();
    }

    // ================= HÀNG GHẾ =================

    private void themHang() {

        KhuVuc khu = layKhuVucDangChon();

        if (khu == null) {
            thongBao("Vui lòng chọn khu vực trước!");
            return;
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(35, 10, 35, 5);

        EditText edtTenHang = new EditText(this);
        edtTenHang.setHint("Tên hàng (VD: A)");

        EditText edtSoGhe = new EditText(this);
        edtSoGhe.setHint("Số lượng ghế");
        edtSoGhe.setInputType(InputType.TYPE_CLASS_NUMBER);
        edtSoGhe.setText("4");

        layout.addView(edtTenHang);
        layout.addView(edtSoGhe);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Thêm hàng ghế")
                .setView(layout)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Thêm", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String ten = edtTenHang.getText()
                                .toString().trim().toUpperCase();

                        String soLuongText = edtSoGhe.getText()
                                .toString().trim();

                        if (ten.isEmpty() || soLuongText.isEmpty()) {
                            thongBao("Vui lòng nhập đầy đủ thông tin!");
                            return;
                        }

                        int soLuong;

                        try {
                            soLuong = Integer.parseInt(soLuongText);
                        } catch (NumberFormatException e) {
                            thongBao("Số lượng ghế không hợp lệ!");
                            return;
                        }

                        if (soLuong <= 0 || soLuong > 30) {
                            thongBao("Số lượng ghế phải từ 1 đến 30!");
                            return;
                        }

                        for (HangGhe h : khu.danhSachHang) {

                            if (h.ten.equalsIgnoreCase(ten)) {
                                thongBao("Tên hàng đã tồn tại!");
                                return;
                            }
                        }

                        HangGhe hang = new HangGhe(ten);

                        for (int i = 1; i <= soLuong; i++) {

                            String maGhe = ten + String.format(
                                    Locale.getDefault(),
                                    "%02d",
                                    i
                            );

                            hang.danhSachGhe.add(
                                    new Ghe(maGhe, "TRONG")
                            );
                        }

                        khu.danhSachHang.add(hang);

                        hienThiDanhSachHang();

                        thongBao("Thêm hàng ghế thành công!");

                        dialog.dismiss();
                    });
        });

        dialog.show();
    }

    private void suaHang(KhuVuc khu, HangGhe hang) {

        hienThiDialogNhap(
                "Sửa tên hàng",
                "Tên hàng mới",
                hang.ten,
                "Lưu",
                tenMoi -> {

                    String ten = tenMoi.toUpperCase();

                    if (ten.isEmpty()) {
                        thongBao("Tên hàng không được để trống!");
                        return false;
                    }

                    for (HangGhe h : khu.danhSachHang) {

                        if (h != hang && h.ten.equalsIgnoreCase(ten)) {
                            thongBao("Tên hàng đã tồn tại!");
                            return false;
                        }
                    }

                    hang.ten = ten;

                    for (int i = 0; i < hang.danhSachGhe.size(); i++) {

                        hang.danhSachGhe.get(i).maGhe =
                                ten + String.format(
                                        Locale.getDefault(),
                                        "%02d",
                                        i + 1
                                );
                    }

                    hienThiDanhSachHang();

                    thongBao("Đã cập nhật hàng ghế!");
                    return true;
                }
        );
    }

    private void xoaHang(KhuVuc khu, HangGhe hang) {

        new AlertDialog.Builder(this)
                .setTitle("Xóa hàng ghế")
                .setMessage("Bạn có chắc muốn xóa hàng " + hang.ten + "?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {

                    khu.danhSachHang.remove(hang);

                    hienThiDanhSachHang();

                    thongBao("Đã xóa hàng ghế!");
                })
                .show();
    }

    // ================= QUẢN LÝ GHẾ =================

    private void themGhe(KhuVuc khu, HangGhe hang) {

        int so = 1;
        String maGhe;

        do {

            maGhe = hang.ten + String.format(
                    Locale.getDefault(),
                    "%02d",
                    so
            );

            so++;

        } while (daTonTaiMaGhe(khu, maGhe, null));

        hang.danhSachGhe.add(
                new Ghe(maGhe, "TRONG")
        );

        hienThiDanhSachHang();

        thongBao("Đã thêm ghế " + maGhe);
    }

    private boolean daTonTaiMaGhe(
            KhuVuc khu,
            String maGhe,
            Ghe boQua
    ) {

        for (HangGhe hang : khu.danhSachHang) {

            for (Ghe ghe : hang.danhSachGhe) {

                if (ghe != boQua
                        && ghe.maGhe.equalsIgnoreCase(maGhe)) {
                    return true;
                }
            }
        }

        return false;
    }

    private void hienThiMenuGhe(
            KhuVuc khu,
            HangGhe hang,
            Ghe ghe
    ) {

        String[] luaChon = {
                "Đổi trạng thái ghế"
        };

        new AlertDialog.Builder(this)
                .setTitle("Quản lý ghế " + ghe.maGhe)
                .setItems(luaChon, (dialog, which) -> {

                    if (which == 0) {
                        doiTrangThaiGhe(ghe);
                    }
                })
                .setNeutralButton("Sửa mã", (dialog, which) ->
                        suaMaGhe(khu, ghe))
                .setNegativeButton("Xóa ghế", (dialog, which) ->
                        xoaGhe(khu, hang, ghe))
                .setPositiveButton("Đóng", null)
                .show();
    }

    private void doiTrangThaiGhe(Ghe ghe) {

        String[] trangThai = {
                "Còn trống",
                "Đang giữ",
                "Đã bán",
                "Đã khóa"
        };

        String[] giaTri = {
                "TRONG",
                "DANG_GIU",
                "DA_BAN",
                "KHOA"
        };

        new AlertDialog.Builder(this)
                .setTitle("Trạng thái ghế " + ghe.maGhe)
                .setItems(trangThai, (dialog, which) -> {

                    ghe.trangThai = giaTri[which];

                    hienThiDanhSachHang();

                    thongBao("Đã cập nhật trạng thái ghế!");
                })
                .show();
    }

    private void suaMaGhe(KhuVuc khu, Ghe ghe) {

        hienThiDialogNhap(
                "Sửa mã ghế",
                "Nhập mã ghế mới",
                ghe.maGhe,
                "Lưu",
                maMoi -> {

                    if (maMoi.isEmpty()) {
                        thongBao("Mã ghế không được để trống!");
                        return false;
                    }

                    if (daTonTaiMaGhe(khu, maMoi, ghe)) {
                        thongBao("Mã ghế đã tồn tại trong khu vực!");
                        return false;
                    }

                    ghe.maGhe = maMoi.toUpperCase();

                    hienThiDanhSachHang();

                    thongBao("Đã sửa mã ghế!");
                    return true;
                }
        );
    }

    private void xoaGhe(
            KhuVuc khu,
            HangGhe hang,
            Ghe ghe
    ) {

        new AlertDialog.Builder(this)
                .setTitle("Xóa ghế")
                .setMessage("Bạn có chắc muốn xóa ghế " + ghe.maGhe + "?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {

                    hang.danhSachGhe.remove(ghe);

                    hienThiDanhSachHang();

                    thongBao("Đã xóa ghế!");
                })
                .show();
    }

    // ================= HIỂN THỊ DANH SÁCH =================

    private void hienThiDanhSachHang() {

        layoutDanhSachHang.removeAllViews();

        KhuVuc khu = layKhuVucDangChon();

        if (khu == null) {

            tvThongBaoKhuVuc.setText(
                    "Sự kiện này chưa có khu vực. Hãy thêm khu vực mới."
            );

            return;
        }

        if (khu.danhSachHang.isEmpty()) {

            tvThongBaoKhuVuc.setText(
                    "Khu vực chưa có hàng ghế. Hãy thêm hàng mới."
            );

            return;
        }

        tvThongBaoKhuVuc.setText(
                "Đang quản lý: " + khu.ten
        );

        for (HangGhe hang : khu.danhSachHang) {

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(12, 12, 12, 12);

            GradientDrawable nenCard = new GradientDrawable();
            nenCard.setColor(Color.WHITE);
            nenCard.setCornerRadius(dp(10));
            nenCard.setStroke(dp(1), Color.LTGRAY);

            card.setBackground(nenCard);
            card.setElevation(dp(2));

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            -1,
                            -2
                    );

            cardParams.setMargins(0, 0, 0, dp(15));

            layoutDanhSachHang.addView(card, cardParams);

            // Tiêu đề hàng
            LinearLayout dongTieuDe = new LinearLayout(this);
            dongTieuDe.setGravity(Gravity.CENTER_VERTICAL);
            dongTieuDe.setOrientation(LinearLayout.HORIZONTAL);

            TextView tvTenHang = new TextView(this);
            tvTenHang.setText("HÀNG " + hang.ten);
            tvTenHang.setTextSize(17);
            tvTenHang.setTextColor(Color.BLACK);
            tvTenHang.setTypeface(null, 1);

            dongTieuDe.addView(
                    tvTenHang,
                    new LinearLayout.LayoutParams(
                            0,
                            -2,
                            1
                    )
            );

            Button btnSua = taoNutNho("Sửa");
            Button btnXoa = taoNutNho("Xóa");
            Button btnThemGhe = taoNutNho("+ Ghế");

            btnSua.setOnClickListener(v -> suaHang(khu, hang));
            btnXoa.setOnClickListener(v -> xoaHang(khu, hang));
            btnThemGhe.setOnClickListener(v -> themGhe(khu, hang));

            dongTieuDe.addView(btnSua);
            dongTieuDe.addView(btnXoa);
            dongTieuDe.addView(btnThemGhe);

            card.addView(dongTieuDe);

            // Danh sách ghế dạng lưới
            GridLayout luoiGhe = new GridLayout(this);
            luoiGhe.setColumnCount(4);

            LinearLayout.LayoutParams gridParams =
                    new LinearLayout.LayoutParams(
                            -1,
                            -2
                    );

            gridParams.setMargins(0, dp(12), 0, dp(5));

            card.addView(luoiGhe, gridParams);

            for (Ghe ghe : hang.danhSachGhe) {

                TextView oGhe = new TextView(this);

                oGhe.setText(ghe.maGhe);
                oGhe.setTextColor(Color.WHITE);
                oGhe.setTextSize(12);
                oGhe.setTypeface(null, 1);
                oGhe.setGravity(Gravity.CENTER);

                GradientDrawable nenGhe = new GradientDrawable();
                nenGhe.setColor(mauTrangThai(ghe.trangThai));
                nenGhe.setCornerRadius(dp(7));

                oGhe.setBackground(nenGhe);

                GridLayout.LayoutParams gheParams =
                        new GridLayout.LayoutParams();

                gheParams.width = dp(68);
                gheParams.height = dp(48);
                gheParams.setMargins(
                        dp(4),
                        dp(4),
                        dp(4),
                        dp(4)
                );

                luoiGhe.addView(oGhe, gheParams);

                oGhe.setOnClickListener(v ->
                        hienThiMenuGhe(khu, hang, ghe));
            }

            TextView tvSoLuong = new TextView(this);

            tvSoLuong.setText(
                    "Số ghế trong hàng: " + hang.danhSachGhe.size()
            );

            tvSoLuong.setTextSize(12);
            tvSoLuong.setTextColor(Color.GRAY);

            card.addView(tvSoLuong);
        }
    }

    // ================= HỖ TRỢ =================

    private int mauTrangThai(String trangThai) {

        switch (trangThai) {

            case "DANG_GIU":
                return Color.rgb(230, 150, 0);

            case "DA_BAN":
                return Color.rgb(210, 55, 55);

            case "KHOA":
                return Color.rgb(100, 100, 100);

            default:
                return Color.rgb(40, 150, 80);
        }
    }

    private Button taoNutNho(String ten) {

        Button button = new Button(this);

        button.setText(ten);
        button.setTextSize(10);
        button.setAllCaps(false);
        button.setMinWidth(0);
        button.setMinHeight(dp(38));
        button.setPadding(dp(3), 0, dp(3), 0);

        return button;
    }

    private int dp(int giaTri) {

        return Math.round(
                giaTri * getResources()
                        .getDisplayMetrics().density
        );
    }

    private void thongBao(String noiDung) {

        Toast.makeText(
                this,
                noiDung,
                Toast.LENGTH_SHORT
        ).show();
    }

    // ================= FORM NHẬP THÔNG TIN =================

    private interface XuLyLuu {
        boolean onLuu(String noiDung);
    }

    private void hienThiDialogNhap(
            String tieuDe,
            String hint,
            String giaTriCu,
            String nutLuu,
            XuLyLuu xuLy
    ) {

        EditText edt = new EditText(this);

        edt.setHint(hint);
        edt.setSingleLine(true);
        edt.setText(giaTriCu);
        edt.setPadding(dp(20), dp(10), dp(20), dp(10));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(tieuDe)
                .setView(edt)
                .setNegativeButton("Hủy", null)
                .setPositiveButton(nutLuu, null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String noiDung = edt.getText()
                                .toString()
                                .trim();

                        if (xuLy.onLuu(noiDung)) {
                            dialog.dismiss();
                        }
                    });
        });

        dialog.show();
    }
}