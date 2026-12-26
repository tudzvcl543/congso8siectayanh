package vn.edu.vhu.ltdd.eventmanagementadmin;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class BaoCaoThongKeActivity extends AppCompatActivity {

    TextView tvTongDoanhThu;
    TextView tvTongVeDaBan;
    TextView tvKhachDaVao;
    TextView tvVeChuaSuDung;

    TextView tvTyLeVeKhongSuDung;
    TextView tvChiTietVeKhongSuDung;

    ProgressBar progressVeKhongSuDung;

    LinearLayout layoutDoanhThuTheoLoaiVe;
    LinearLayout layoutLuotKhachTheoGio;

    ArrayList<LoaiVeBaoCao> danhSachLoaiVe;
    ArrayList<LuotKhach> danhSachLuotKhach;

    int tongVeDaBan = 500;
    int tongKhachDaVao = 350;

    // ================= MODEL LOẠI VÉ =================

    static class LoaiVeBaoCao {

        String tenLoaiVe;
        int soVeDaBan;
        double giaVe;

        LoaiVeBaoCao(
                String tenLoaiVe,
                int soVeDaBan,
                double giaVe
        ) {
            this.tenLoaiVe = tenLoaiVe;
            this.soVeDaBan = soVeDaBan;
            this.giaVe = giaVe;
        }

        double tinhDoanhThu() {
            return soVeDaBan * giaVe;
        }
    }

    // ================= MODEL LƯỢT KHÁCH =================

    static class LuotKhach {

        String khungGio;
        int soLuong;

        LuotKhach(String khungGio, int soLuong) {
            this.khungGio = khungGio;
            this.soLuong = soLuong;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bao_cao_thong_ke);

        anhXaGiaoDien();

        khoiTaoDuLieuMau();

        capNhatBaoCao();
    }

    // ================= ÁNH XẠ GIAO DIỆN =================

    private void anhXaGiaoDien() {

        tvTongDoanhThu = findViewById(R.id.tvTongDoanhThu);
        tvTongVeDaBan = findViewById(R.id.tvTongVeDaBan);
        tvKhachDaVao = findViewById(R.id.tvKhachDaVao);
        tvVeChuaSuDung = findViewById(R.id.tvVeChuaSuDung);

        tvTyLeVeKhongSuDung =
                findViewById(R.id.tvTyLeVeKhongSuDung);

        tvChiTietVeKhongSuDung =
                findViewById(R.id.tvChiTietVeKhongSuDung);

        progressVeKhongSuDung =
                findViewById(R.id.progressVeKhongSuDung);

        layoutDoanhThuTheoLoaiVe =
                findViewById(R.id.layoutDoanhThuTheoLoaiVe);

        layoutLuotKhachTheoGio =
                findViewById(R.id.layoutLuotKhachTheoGio);
    }

    // ================= DỮ LIỆU MẪU =================

    private void khoiTaoDuLieuMau() {

        danhSachLoaiVe = new ArrayList<>();
        danhSachLuotKhach = new ArrayList<>();

        /*
         * Dữ liệu minh họa tổng hợp của hệ thống.
         * Tổng cộng 500 vé đã bán.
         */

        danhSachLoaiVe.add(
                new LoaiVeBaoCao(
                        "Vé thường",
                        250,
                        100000
                )
        );

        danhSachLoaiVe.add(
                new LoaiVeBaoCao(
                        "Vé VIP",
                        100,
                        300000
                )
        );

        danhSachLoaiVe.add(
                new LoaiVeBaoCao(
                        "Vé sinh viên",
                        100,
                        50000
                )
        );

        danhSachLoaiVe.add(
                new LoaiVeBaoCao(
                        "Vé đặc biệt",
                        50,
                        200000
                )
        );

        /*
         * Tổng 350 lượt khách đã vào cổng.
         */

        danhSachLuotKhach.add(
                new LuotKhach("08:00 - 09:00", 35)
        );

        danhSachLuotKhach.add(
                new LuotKhach("09:00 - 10:00", 70)
        );

        danhSachLuotKhach.add(
                new LuotKhach("10:00 - 11:00", 95)
        );

        danhSachLuotKhach.add(
                new LuotKhach("11:00 - 12:00", 80)
        );

        danhSachLuotKhach.add(
                new LuotKhach("12:00 - 13:00", 45)
        );

        danhSachLuotKhach.add(
                new LuotKhach("13:00 - 14:00", 25)
        );
    }

    // ================= CẬP NHẬT BÁO CÁO =================

    private void capNhatBaoCao() {

        double tongDoanhThu = 0;

        int tongSoLuongTrongBaoCao = 0;

        for (LoaiVeBaoCao ve : danhSachLoaiVe) {

            tongDoanhThu += ve.tinhDoanhThu();

            tongSoLuongTrongBaoCao += ve.soVeDaBan;
        }

        int soVeChuaSuDung =
                tongVeDaBan - tongKhachDaVao;

        int tyLeKhongSuDung = 0;

        if (tongVeDaBan > 0) {

            tyLeKhongSuDung = Math.round(
                    soVeChuaSuDung * 100f / tongVeDaBan
            );
        }

        // Kiểm tra tính nhất quán dữ liệu mẫu
        if (tongSoLuongTrongBaoCao != tongVeDaBan) {
            throw new IllegalStateException(
                    "Tổng vé theo loại không khớp tổng vé đã bán!"
            );
        }

        // Tổng quan
        tvTongDoanhThu.setText(
                "Tổng doanh thu\n"
                        + dinhDangTien(tongDoanhThu)
        );

        tvTongVeDaBan.setText(
                "Vé đã bán\n" + tongVeDaBan
        );

        tvKhachDaVao.setText(
                "Khách đã vào\n" + tongKhachDaVao
        );

        tvVeChuaSuDung.setText(
                "Vé chưa dùng\n" + soVeChuaSuDung
        );

        // Tỷ lệ vé không sử dụng
        tvTyLeVeKhongSuDung.setText(
                "Tỷ lệ vé không sử dụng: "
                        + tyLeKhongSuDung + "%"
        );

        progressVeKhongSuDung.setMax(100);

        progressVeKhongSuDung.setProgress(
                tyLeKhongSuDung
        );

        tvChiTietVeKhongSuDung.setText(
                "Tổng vé đã bán: " + tongVeDaBan
                        + "\nKhách đã vào cổng: " + tongKhachDaVao
                        + "\nVé chưa sử dụng: " + soVeChuaSuDung
        );

        hienThiDoanhThuTheoLoaiVe();

        hienThiLuotKhachTheoGio();
    }

    // ================= BÁO CÁO DOANH THU =================

    private void hienThiDoanhThuTheoLoaiVe() {

        layoutDoanhThuTheoLoaiVe.removeAllViews();

        String[] mauNen = {
                "#EAF2FF",
                "#EAF7F0",
                "#FFF4E5",
                "#F4EDFA"
        };

        String[] mauChu = {
                "#164B8B",
                "#16834A",
                "#B36B00",
                "#7542A6"
        };

        for (int i = 0; i < danhSachLoaiVe.size(); i++) {

            LoaiVeBaoCao ve = danhSachLoaiVe.get(i);

            LinearLayout card = taoThe(
                    mauNen[i % mauNen.length]
            );

            TextView tvTen = taoText(
                    ve.tenLoaiVe,
                    17,
                    mauChu[i % mauChu.length],
                    true
            );

            TextView tvSoVe = taoText(
                    "Số vé đã bán: " + ve.soVeDaBan,
                    14,
                    "#444444",
                    false
            );

            TextView tvGia = taoText(
                    "Giá vé: " + dinhDangTien(ve.giaVe),
                    14,
                    "#444444",
                    false
            );

            TextView tvDoanhThu = taoText(
                    "Doanh thu: "
                            + dinhDangTien(ve.tinhDoanhThu()),
                    15,
                    "#164B8B",
                    true
            );

            card.addView(tvTen);
            card.addView(tvSoVe);
            card.addView(tvGia);
            card.addView(tvDoanhThu);

            layoutDoanhThuTheoLoaiVe.addView(
                    card,
                    taoLayoutParams()
            );
        }
    }

    // ================= LƯỢT KHÁCH THEO GIỜ =================

    private void hienThiLuotKhachTheoGio() {

        layoutLuotKhachTheoGio.removeAllViews();

        int maxKhach = 1;

        for (LuotKhach item : danhSachLuotKhach) {
            maxKhach = Math.max(maxKhach, item.soLuong);
        }

        String[] mauNen = {
                "#EAF2FF",
                "#EAF7F0",
                "#FFF4E5",
                "#F4EDFA"
        };

        for (int i = 0; i < danhSachLuotKhach.size(); i++) {

            LuotKhach item = danhSachLuotKhach.get(i);

            LinearLayout card = taoThe(
                    mauNen[i % mauNen.length]
            );

            // Dòng thời gian và số lượng
            LinearLayout dongThongTin = new LinearLayout(this);

            dongThongTin.setOrientation(LinearLayout.HORIZONTAL);
            dongThongTin.setGravity(Gravity.CENTER_VERTICAL);

            TextView tvGio = taoText(
                    item.khungGio,
                    14,
                    "#333333",
                    true
            );

            TextView tvSoLuong = taoText(
                    item.soLuong + " khách",
                    14,
                    "#164B8B",
                    true
            );

            LinearLayout.LayoutParams gioParams =
                    new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            1
                    );

            dongThongTin.addView(tvGio, gioParams);
            dongThongTin.addView(tvSoLuong);

            // Thanh biểu đồ
            ProgressBar thanhBieuDo = new ProgressBar(
                    this,
                    null,
                    android.R.attr.progressBarStyleHorizontal
            );

            thanhBieuDo.setMax(maxKhach);
            thanhBieuDo.setProgress(item.soLuong);

            thanhBieuDo.setProgressTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.rgb(65, 139, 210)
                    )
            );

            LinearLayout.LayoutParams barParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            dp(12)
                    );

            barParams.setMargins(0, dp(8), 0, dp(3));

            card.addView(dongThongTin);
            card.addView(thanhBieuDo, barParams);

            layoutLuotKhachTheoGio.addView(
                    card,
                    taoLayoutParams()
            );
        }

        // Kiểm tra tổng lượt khách
        int tongLuot = 0;

        for (LuotKhach item : danhSachLuotKhach) {
            tongLuot += item.soLuong;
        }

        TextView tvTongLuot = taoText(
                "Tổng lượt khách đã vào: " + tongLuot,
                15,
                "#16834A",
                true
        );

        layoutLuotKhachTheoGio.addView(
                tvTongLuot,
                taoLayoutParams()
        );
    }

    // ================= HÀM HỖ TRỢ GIAO DIỆN =================

    private LinearLayout taoThe(String mauNen) {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);

        card.setPadding(
                dp(16),
                dp(12),
                dp(16),
                dp(12)
        );

        GradientDrawable nen = new GradientDrawable();

        nen.setColor(Color.parseColor(mauNen));

        nen.setCornerRadius(dp(14));

        nen.setStroke(
                dp(1),
                Color.parseColor("#DCE4EF")
        );

        card.setBackground(nen);

        card.setElevation(dp(2));

        return card;
    }

    private TextView taoText(
            String noiDung,
            int kichThuoc,
            String mauChu,
            boolean inDam
    ) {

        TextView textView = new TextView(this);

        textView.setText(noiDung);

        textView.setTextSize(kichThuoc);

        textView.setTextColor(
                Color.parseColor(mauChu)
        );

        if (inDam) {
            textView.setTypeface(
                    null,
                    Typeface.BOLD
            );
        }

        textView.setPadding(
                0,
                dp(3),
                0,
                dp(3)
        );

        return textView;
    }

    private LinearLayout.LayoutParams taoLayoutParams() {

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(
                0,
                dp(0),
                0,
                dp(12)
        );

        return params;
    }

    private String dinhDangTien(double tien) {

        NumberFormat dinhDang =
                NumberFormat.getNumberInstance(
                        new Locale("vi", "VN")
                );

        return dinhDang.format(tien) + " VNĐ";
    }

    private int dp(int value) {

        return Math.round(
                value * getResources()
                        .getDisplayMetrics().density
        );
    }
}