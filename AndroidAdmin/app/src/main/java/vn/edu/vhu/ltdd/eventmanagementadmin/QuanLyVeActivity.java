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

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class QuanLyVeActivity extends AppCompatActivity {

    Spinner spnSuKien;
    Button btnThemLoaiVe;
    ListView lvDanhSachLoaiVe;

    ArrayList<String> danhSachSuKien;
    ArrayList<LoaiVe> danhSachLoaiVe;
    ArrayList<String> danhSachHienThi;

    ArrayAdapter<String> adapterSuKien;
    ArrayAdapter<String> adapterLoaiVe;

    int idTiepTheo = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quan_ly_ve);

        spnSuKien = findViewById(R.id.spnSuKien);
        btnThemLoaiVe = findViewById(R.id.btnThemLoaiVe);
        lvDanhSachLoaiVe = findViewById(R.id.lvDanhSachLoaiVe);

        danhSachSuKien = new ArrayList<>();
        danhSachLoaiVe = new ArrayList<>();
        danhSachHienThi = new ArrayList<>();

        // Danh sách sự kiện mẫu
        danhSachSuKien.add("Hội chợ sinh viên 2026");
        danhSachSuKien.add("Đêm nhạc mùa đông");
        danhSachSuKien.add("Ngày hội việc làm");

        adapterSuKien = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                danhSachSuKien
        );

        adapterSuKien.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spnSuKien.setAdapter(adapterSuKien);

        adapterLoaiVe = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                danhSachHienThi
        );

        lvDanhSachLoaiVe.setAdapter(adapterLoaiVe);

        // Khi chọn sự kiện, hiển thị loại vé của sự kiện đó
        spnSuKien.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            android.view.View view,
                            int position,
                            long id
                    ) {
                        hienThiDanhSachLoaiVe();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent
                    ) {
                    }
                }
        );

        // Nút thêm loại vé
        btnThemLoaiVe.setOnClickListener(v -> hienThiFormThemVe());
    }

    private void hienThiFormThemVe() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(layout);

        EditText edtTen = taoONhap("Tên loại vé (VD: Vé VIP)");
        EditText edtGia = taoONhap("Giá vé (VNĐ)");
        EditText edtSoLuong = taoONhap("Số lượng vé");

        edtGia.setInputType(InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_FLAG_DECIMAL);

        edtSoLuong.setInputType(InputType.TYPE_CLASS_NUMBER);

        EditText edtMoBan = taoONhap("Mở bán (VD: 2026-12-10 08:00)");
        EditText edtDongBan = taoONhap("Đóng bán (VD: 2026-12-20 22:00)");

        layout.addView(edtTen);
        layout.addView(edtGia);
        layout.addView(edtSoLuong);
        layout.addView(edtMoBan);
        layout.addView(edtDongBan);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Thêm loại vé")
                .setView(scrollView)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Thêm", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String ten = edtTen.getText().toString().trim();
                        String giaText = edtGia.getText().toString().trim();
                        String soLuongText = edtSoLuong.getText().toString().trim();
                        String moBan = edtMoBan.getText().toString().trim();
                        String dongBan = edtDongBan.getText().toString().trim();

                        if (ten.isEmpty() || giaText.isEmpty()
                                || soLuongText.isEmpty()
                                || moBan.isEmpty() || dongBan.isEmpty()) {

                            Toast.makeText(this,
                                    "Vui lòng nhập đầy đủ thông tin!",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        try {

                            double gia = Double.parseDouble(giaText);
                            int soLuong = Integer.parseInt(soLuongText);

                            if (gia < 0 || soLuong <= 0) {
                                Toast.makeText(this,
                                        "Giá vé phải từ 0 trở lên và số lượng phải lớn hơn 0!",
                                        Toast.LENGTH_LONG).show();
                                return;
                            }

                            if (moBan.compareTo(dongBan) >= 0) {
                                Toast.makeText(this,
                                        "Thời gian đóng bán phải sau thời gian mở bán!",
                                        Toast.LENGTH_LONG).show();
                                return;
                            }

                            int suKienId = spnSuKien.getSelectedItemPosition() + 1;

                            LoaiVe loaiVe = new LoaiVe(
                                    idTiepTheo++,
                                    suKienId,
                                    ten,
                                    gia,
                                    soLuong,
                                    0,
                                    moBan,
                                    dongBan
                            );

                            danhSachLoaiVe.add(loaiVe);

                            hienThiDanhSachLoaiVe();

                            Toast.makeText(this,
                                    "Thêm loại vé thành công!",
                                    Toast.LENGTH_SHORT).show();

                            dialog.dismiss();

                        } catch (NumberFormatException e) {

                            Toast.makeText(this,
                                    "Giá vé và số lượng phải là số hợp lệ!",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        dialog.show();
    }

    private EditText taoONhap(String hint) {

        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        return editText;
    }

    private void hienThiDanhSachLoaiVe() {

        danhSachHienThi.clear();

        int suKienId = spnSuKien.getSelectedItemPosition() + 1;

        for (LoaiVe ve : danhSachLoaiVe) {

            if (ve.getSuKienId() == suKienId) {

                String thongTin =
                        "Tên vé: " + ve.getTen()
                                + "\nGiá: " + String.format("%,.0f", ve.getGia()) + " VNĐ"
                                + "\nTổng số lượng: " + ve.getSoLuong()
                                + "\nĐã bán: " + ve.getDaBan()
                                + "\nCòn lại: " + ve.getSoLuongConLai()
                                + "\nMở bán: " + ve.getMoBanLuc()
                                + "\nĐóng bán: " + ve.getDongBanLuc();

                danhSachHienThi.add(thongTin);
            }
        }

        adapterLoaiVe.notifyDataSetChanged();
    }
}