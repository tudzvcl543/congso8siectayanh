package vn.edu.vhu.ltdd.eventmanagementadmin;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class QuanLyVeMoiActivity extends AppCompatActivity {

    Spinner spnSuKienVeMoi;
    TextView tvTongVeMoi, tvChuaSuDung, tvDaSuDung;
    Button btnThemVeMoi;
    ListView lvDanhSachVeMoi;

    ArrayList<String> danhSachSuKien;
    ArrayList<VeMoi> danhSachVeMoi;
    ArrayList<VeMoi> danhSachDangHienThi;

    ArrayAdapter<String> adapterSuKien;
    VeMoiAdapter adapterVeMoi;

    int idTiepTheo = 1;

    // ================= MODEL VÉ MỜI =================

    static class VeMoi {

        int id;
        int suKienId;

        String maVe;
        String tenNguoiNhan;
        String lienHe;
        String loaiVe;
        String trangThai;

        VeMoi(
                int id,
                int suKienId,
                String maVe,
                String tenNguoiNhan,
                String lienHe,
                String loaiVe,
                String trangThai
        ) {
            this.id = id;
            this.suKienId = suKienId;
            this.maVe = maVe;
            this.tenNguoiNhan = tenNguoiNhan;
            this.lienHe = lienHe;
            this.loaiVe = loaiVe;
            this.trangThai = trangThai;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quan_ly_ve_moi);

        spnSuKienVeMoi = findViewById(R.id.spnSuKienVeMoi);

        tvTongVeMoi = findViewById(R.id.tvTongVeMoi);
        tvChuaSuDung = findViewById(R.id.tvChuaSuDung);
        tvDaSuDung = findViewById(R.id.tvDaSuDung);

        btnThemVeMoi = findViewById(R.id.btnThemVeMoi);
        lvDanhSachVeMoi = findViewById(R.id.lvDanhSachVeMoi);

        danhSachSuKien = new ArrayList<>();
        danhSachVeMoi = new ArrayList<>();
        danhSachDangHienThi = new ArrayList<>();

        khoiTaoDuLieuMau();

        // Adapter sự kiện
        adapterSuKien = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                danhSachSuKien
        );

        adapterSuKien.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spnSuKienVeMoi.setAdapter(adapterSuKien);

        // Adapter vé mời dạng thẻ pastel
        adapterVeMoi = new VeMoiAdapter();

        lvDanhSachVeMoi.setAdapter(adapterVeMoi);

        lvDanhSachVeMoi.setDivider(
                new android.graphics.drawable.ColorDrawable(
                        Color.TRANSPARENT
                )
        );

        lvDanhSachVeMoi.setDividerHeight(dp(12));
        lvDanhSachVeMoi.setPadding(0, dp(8), 0, dp(8));
        lvDanhSachVeMoi.setClipToPadding(false);

        // Chọn sự kiện
        spnSuKienVeMoi.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        capNhatDanhSach();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );

        // Thêm vé mời
        btnThemVeMoi.setOnClickListener(
                v -> hienThiFormThemVeMoi()
        );

        // Nhấn vào vé để xem thông tin
        lvDanhSachVeMoi.setOnItemClickListener(
                (parent, view, position, id) -> {

                    if (position < danhSachDangHienThi.size()) {
                        hienThiChiTiet(
                                danhSachDangHienThi.get(position)
                        );
                    }
                }
        );

        // Nhấn giữ để xóa
        lvDanhSachVeMoi.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    if (position < danhSachDangHienThi.size()) {
                        xacNhanXoa(
                                danhSachDangHienThi.get(position)
                        );
                    }

                    return true;
                }
        );

        capNhatDanhSach();
    }

    // ================= DỮ LIỆU MẪU =================

    private void khoiTaoDuLieuMau() {

        danhSachSuKien.add("Hội chợ sinh viên 2026");
        danhSachSuKien.add("Đêm nhạc mùa đông");
        danhSachSuKien.add("Ngày hội việc làm");

        danhSachVeMoi.add(new VeMoi(
                idTiepTheo++,
                1,
                "MOI-0001",
                "Nguyễn Văn A",
                "0900000001",
                "Vé VIP",
                "CHUA_SU_DUNG"
        ));

        danhSachVeMoi.add(new VeMoi(
                idTiepTheo++,
                1,
                "MOI-0002",
                "Trần Thị B",
                "0900000002",
                "Vé thường",
                "DA_SU_DUNG"
        ));

        danhSachVeMoi.add(new VeMoi(
                idTiepTheo++,
                1,
                "MOI-0003",
                "Lê Văn C",
                "0900000003",
                "Vé sinh viên",
                "CHUA_SU_DUNG"
        ));

        danhSachVeMoi.add(new VeMoi(
                idTiepTheo++,
                2,
                "MOI-0004",
                "Phạm Thị D",
                "0900000004",
                "Vé VIP",
                "CHUA_SU_DUNG"
        ));
    }

    // ================= THÊM VÉ MỜI =================

    private void hienThiFormThemVeMoi() {

        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(10), dp(20), dp(10));

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(layout);

        EditText edtTen = taoONhap("Họ tên người nhận");

        EditText edtLienHe = taoONhap(
                "Số điện thoại hoặc email"
        );

        TextView tvLoaiVe = new TextView(this);

        tvLoaiVe.setText("Chọn loại vé");
        tvLoaiVe.setTextSize(15);
        tvLoaiVe.setTextColor(Color.DKGRAY);
        tvLoaiVe.setPadding(0, dp(12), 0, dp(5));

        Spinner spnLoaiVe = new Spinner(this);

        String[] loaiVe = {
                "Vé thường",
                "Vé VIP",
                "Vé sinh viên"
        };

        ArrayAdapter<String> adapterLoaiVe = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                loaiVe
        );

        adapterLoaiVe.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spnLoaiVe.setAdapter(adapterLoaiVe);

        layout.addView(edtTen);
        layout.addView(edtLienHe);
        layout.addView(tvLoaiVe);
        layout.addView(spnLoaiVe);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Tạo vé mời")
                .setView(scrollView)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Tạo vé", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String ten = edtTen.getText()
                                .toString().trim();

                        String lienHe = edtLienHe.getText()
                                .toString().trim();

                        if (ten.isEmpty() || lienHe.isEmpty()) {

                            thongBao(
                                    "Vui lòng nhập đầy đủ thông tin!"
                            );

                            return;
                        }

                        int suKienId =
                                spnSuKienVeMoi.getSelectedItemPosition() + 1;

                        String maVe = String.format(
                                Locale.US,
                                "MOI-%04d",
                                idTiepTheo
                        );

                        String loai = spnLoaiVe.getSelectedItem().toString();

                        VeMoi veMoi = new VeMoi(
                                idTiepTheo++,
                                suKienId,
                                maVe,
                                ten,
                                lienHe,
                                loai,
                                "CHUA_SU_DUNG"
                        );

                        danhSachVeMoi.add(veMoi);

                        capNhatDanhSach();

                        thongBao("Tạo vé mời thành công!");

                        dialog.dismiss();
                    });
        });

        dialog.show();
    }

    // ================= HIỂN THỊ DANH SÁCH =================

    private void capNhatDanhSach() {

        danhSachDangHienThi.clear();

        int suKienId =
                spnSuKienVeMoi.getSelectedItemPosition() + 1;

        int tong = 0;
        int chuaSuDung = 0;
        int daSuDung = 0;

        for (VeMoi ve : danhSachVeMoi) {

            if (ve.suKienId == suKienId) {

                danhSachDangHienThi.add(ve);

                tong++;

                if ("CHUA_SU_DUNG".equals(ve.trangThai)) {
                    chuaSuDung++;
                } else if ("DA_SU_DUNG".equals(ve.trangThai)) {
                    daSuDung++;
                }
            }
        }

        tvTongVeMoi.setText("Tổng vé mời\n" + tong);

        tvChuaSuDung.setText(
                "Chưa sử dụng\n" + chuaSuDung
        );

        tvDaSuDung.setText(
                "Đã sử dụng\n" + daSuDung
        );

        adapterVeMoi.notifyDataSetChanged();
    }

    // ================= ADAPTER THẺ PASTEL =================

    private class VeMoiAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return danhSachDangHienThi.size();
        }

        @Override
        public Object getItem(int position) {
            return danhSachDangHienThi.get(position);
        }

        @Override
        public long getItemId(int position) {
            return danhSachDangHienThi.get(position).id;
        }

        @Override
        public View getView(
                int position,
                View convertView,
                ViewGroup parent
        ) {

            VeMoi ve = danhSachDangHienThi.get(position);

            LinearLayout card = new LinearLayout(
                    QuanLyVeMoiActivity.this
            );

            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(16), dp(14), dp(16), dp(14));

            String[] mauNen = {
                    "#EAF2FF",
                    "#EAF7F0",
                    "#FFF4E5",
                    "#F4EDFA"
            };

            GradientDrawable background = new GradientDrawable();

            background.setColor(
                    Color.parseColor(
                            mauNen[position % mauNen.length]
                    )
            );

            background.setCornerRadius(dp(14));

            background.setStroke(
                    dp(1),
                    Color.parseColor("#D8E1ED")
            );

            card.setBackground(background);
            card.setElevation(dp(2));

            card.setLayoutParams(
                    new android.widget.AbsListView.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    )
            );

            TextView tvMa = taoDong(
                    "VÉ MỜI: " + ve.maVe,
                    17,
                    "#164B8B",
                    true
            );

            TextView tvTen = taoDong(
                    "Người nhận: " + ve.tenNguoiNhan,
                    14,
                    "#333333",
                    false
            );

            TextView tvLienHe = taoDong(
                    "Liên hệ: " + ve.lienHe,
                    13,
                    "#555555",
                    false
            );

            TextView tvLoai = taoDong(
                    "Loại vé: " + ve.loaiVe,
                    13,
                    "#555555",
                    false
            );

            String tenSuKien =
                    danhSachSuKien.get(ve.suKienId - 1);

            TextView tvSuKien = taoDong(
                    "Sự kiện: " + tenSuKien,
                    13,
                    "#555555",
                    false
            );

            String trangThai = ve.trangThai.equals("DA_SU_DUNG")
                    ? "ĐÃ SỬ DỤNG"
                    : "CHƯA SỬ DỤNG";

            String mauTrangThai = ve.trangThai.equals("DA_SU_DUNG")
                    ? "#D17A00"
                    : "#16834A";

            TextView tvTrangThai = taoDong(
                    "Trạng thái: " + trangThai,
                    13,
                    mauTrangThai,
                    true
            );

            card.addView(tvMa);
            card.addView(tvTen);
            card.addView(tvLienHe);
            card.addView(tvSuKien);
            card.addView(tvLoai);
            card.addView(tvTrangThai);

            return card;
        }
    }

    // ================= XEM CHI TIẾT =================

    private void hienThiChiTiet(VeMoi ve) {

        String noiDung =
                "Mã vé: " + ve.maVe
                        + "\nNgười nhận: " + ve.tenNguoiNhan
                        + "\nLiên hệ: " + ve.lienHe
                        + "\nLoại vé: " + ve.loaiVe
                        + "\nSự kiện: " + danhSachSuKien.get(ve.suKienId - 1)
                        + "\nTrạng thái: "
                        + (ve.trangThai.equals("DA_SU_DUNG")
                        ? "Đã sử dụng" : "Chưa sử dụng");

        new AlertDialog.Builder(this)
                .setTitle("Thông tin vé mời")
                .setMessage(noiDung)
                .setPositiveButton("Đóng", null)
                .show();
    }

    // ================= XÓA VÉ MỜI =================

    private void xacNhanXoa(VeMoi ve) {

        new AlertDialog.Builder(this)
                .setTitle("Xóa vé mời")
                .setMessage(
                        "Bạn có chắc muốn xóa vé "
                                + ve.maVe + " không?"
                )
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {

                    danhSachVeMoi.remove(ve);

                    capNhatDanhSach();

                    thongBao("Đã xóa vé mời!");
                })
                .show();
    }

    // ================= HỖ TRỢ =================

    private EditText taoONhap(String hint) {

        EditText editText = new EditText(this);

        editText.setHint(hint);
        editText.setSingleLine(true);
        editText.setTextSize(15);

        editText.setLayoutParams(
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                )
        );

        return editText;
    }

    private TextView taoDong(
            String noiDung,
            int kichThuoc,
            String mau,
            boolean dam
    ) {

        TextView textView = new TextView(this);

        textView.setText(noiDung);
        textView.setTextSize(kichThuoc);
        textView.setTextColor(Color.parseColor(mau));

        if (dam) {
            textView.setTypeface(
                    null,
                    Typeface.BOLD
            );
        }

        textView.setPadding(0, dp(3), 0, dp(3));

        return textView;
    }

    private int dp(int value) {

        return Math.round(
                value * getResources()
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
}