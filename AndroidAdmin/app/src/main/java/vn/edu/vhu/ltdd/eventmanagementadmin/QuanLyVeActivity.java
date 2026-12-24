package vn.edu.vhu.ltdd.eventmanagementadmin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Toast;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class QuanLyVeActivity extends AppCompatActivity {

    Spinner spnSuKien;
    Button btnThemLoaiVe;
    ListView lvDanhSachLoaiVe;

    TextView tvTongSoVe;
    TextView tvDaBan;
    TextView tvConLai;
    TextView tvTyLeBan;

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

        tvTongSoVe = findViewById(R.id.tvTongSoVe);
        tvDaBan = findViewById(R.id.tvDaBan);
        tvConLai = findViewById(R.id.tvConLai);
        tvTyLeBan = findViewById(R.id.tvTyLeBan);

        danhSachSuKien = new ArrayList<>();
        danhSachLoaiVe = new ArrayList<>();
        danhSachHienThi = new ArrayList<>();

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

        // Chọn sự kiện để hiển thị loại vé tương ứng
        spnSuKien.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        hienThiDanhSachLoaiVe();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );

        // Thêm loại vé
        btnThemLoaiVe.setOnClickListener(v -> hienThiFormLoaiVe(null));

        // Nhấn vào loại vé để chỉnh sửa
        lvDanhSachLoaiVe.setOnItemClickListener((parent, view, position, id) -> {
            LoaiVe loaiVe = layLoaiVeDangChon(position);

            if (loaiVe != null) {
                hienThiFormLoaiVe(loaiVe);
            }
        });

        // Nhấn giữ loại vé để xóa
        lvDanhSachLoaiVe.setOnItemLongClickListener((parent, view, position, id) -> {
            LoaiVe loaiVe = layLoaiVeDangChon(position);

            if (loaiVe != null) {
                xacNhanXoaLoaiVe(loaiVe);
            }

            return true;
        });
    }

    // Lấy loại vé theo vị trí đang hiển thị
    private LoaiVe layLoaiVeDangChon(int position) {

        int suKienId = spnSuKien.getSelectedItemPosition() + 1;
        int viTri = 0;

        for (LoaiVe ve : danhSachLoaiVe) {

            if (ve.getSuKienId() == suKienId) {

                if (viTri == position) {
                    return ve;
                }

                viTri++;
            }
        }

        return null;
    }

    // Form thêm hoặc chỉnh sửa loại vé
    private void hienThiFormLoaiVe(LoaiVe loaiVe) {

        boolean dangChinhSua = loaiVe != null;

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(layout);

        EditText edtTen = taoONhap("Tên loại vé (VD: Vé VIP)");
        EditText edtGia = taoONhap("Giá vé (VNĐ)");
        EditText edtSoLuong = taoONhap("Số lượng vé");
        EditText edtMoBan = taoONhap("Mở bán (VD: 2026-12-10 08:00)");
        EditText edtDongBan = taoONhap("Đóng bán (VD: 2026-12-20 22:00)");

        edtGia.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        edtSoLuong.setInputType(InputType.TYPE_CLASS_NUMBER);

        // Nếu đang sửa thì điền thông tin cũ vào form
        if (dangChinhSua) {
            edtTen.setText(loaiVe.getTen());
            edtGia.setText(String.valueOf(loaiVe.getGia()));
            edtSoLuong.setText(String.valueOf(loaiVe.getSoLuong()));
            edtMoBan.setText(loaiVe.getMoBanLuc());
            edtDongBan.setText(loaiVe.getDongBanLuc());
        }

        layout.addView(edtTen);
        layout.addView(edtGia);
        layout.addView(edtSoLuong);
        layout.addView(edtMoBan);
        layout.addView(edtDongBan);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(dangChinhSua ? "Chỉnh sửa loại vé" : "Thêm loại vé")
                .setView(scrollView)
                .setNegativeButton("Hủy", null)
                .setPositiveButton(dangChinhSua ? "Lưu" : "Thêm", null)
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

                            if (dangChinhSua) {

                                // Không cho giảm số lượng xuống thấp hơn số vé đã bán
                                if (soLuong < loaiVe.getDaBan()) {
                                    Toast.makeText(this,
                                            "Số lượng không được nhỏ hơn số vé đã bán!",
                                            Toast.LENGTH_LONG).show();
                                    return;
                                }

                                loaiVe.capNhat(
                                        ten,
                                        gia,
                                        soLuong,
                                        moBan,
                                        dongBan
                                );

                                Toast.makeText(this,
                                        "Cập nhật loại vé thành công!",
                                        Toast.LENGTH_SHORT).show();

                            } else {

                                int suKienId =
                                        spnSuKien.getSelectedItemPosition() + 1;

                                LoaiVe veMoi = new LoaiVe(
                                        idTiepTheo++,
                                        suKienId,
                                        ten,
                                        gia,
                                        soLuong,
                                        0,
                                        moBan,
                                        dongBan
                                );

                                danhSachLoaiVe.add(veMoi);

                                Toast.makeText(this,
                                        "Thêm loại vé thành công!",
                                        Toast.LENGTH_SHORT).show();
                            }

                            hienThiDanhSachLoaiVe();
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
                                + "\nGiá: " + String.format(
                                Locale.getDefault(),
                                "%,.0f",
                                ve.getGia()
                        ) + " VNĐ"
                                + "\nTổng số lượng: " + ve.getSoLuong()
                                + "\nĐã bán: " + ve.getDaBan()
                                + "\nCòn lại: " + ve.getSoLuongConLai()
                                + "\nMở bán: " + ve.getMoBanLuc()
                                + "\nĐóng bán: " + ve.getDongBanLuc();

                danhSachHienThi.add(thongTin);
            }
        }

        adapterLoaiVe.notifyDataSetChanged();
        capNhatThongKe();
    }

    private void xacNhanXoaLoaiVe(LoaiVe loaiVe) {

        new AlertDialog.Builder(this)
                .setTitle("Xóa loại vé")
                .setMessage("Bạn có chắc chắn muốn xóa loại vé \""
                        + loaiVe.getTen() + "\" không?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {

                    // Lưu vị trí ban đầu để có thể khôi phục đúng thứ tự
                    int viTriBanDau = danhSachLoaiVe.indexOf(loaiVe);

                    if (viTriBanDau == -1) {
                        return;
                    }

                    // Xóa loại vé
                    danhSachLoaiVe.remove(loaiVe);
                    hienThiDanhSachLoaiVe();

                    // Hiện thông báo cho phép hoàn tác
                    new AlertDialog.Builder(this)
                            .setTitle("Đã xóa loại vé")
                            .setMessage("Loại vé \"" + loaiVe.getTen()
                                    + "\" đã được xóa. Bạn có muốn khôi phục không?")
                            .setNegativeButton("Đóng", null)
                            .setPositiveButton("Hoàn tác", (undoDialog, undoWhich) -> {

                                // Khôi phục vé về đúng vị trí ban đầu
                                danhSachLoaiVe.add(
                                        Math.min(viTriBanDau, danhSachLoaiVe.size()),
                                        loaiVe
                                );

                                hienThiDanhSachLoaiVe();

                                Toast.makeText(this,
                                        "Đã khôi phục loại vé!",
                                        Toast.LENGTH_SHORT).show();
                            })
                            .show();
                })
                .show();
    }

    // Cập nhật thống kê bán vé theo sự kiện
    private void capNhatThongKe() {

        int suKienId = spnSuKien.getSelectedItemPosition() + 1;

        int tongSoVe = 0;
        int soVeDaBan = 0;

        for (LoaiVe ve : danhSachLoaiVe) {

            if (ve.getSuKienId() == suKienId) {

                tongSoVe += ve.getSoLuong();
                soVeDaBan += ve.getDaBan();
            }
        }

        int soVeConLai = tongSoVe - soVeDaBan;

        int tyLeBan = 0;

        if (tongSoVe > 0) {
            tyLeBan = Math.round(
                    soVeDaBan * 100f / tongSoVe
            );
        }

        tvTongSoVe.setText(
                "Tổng số vé\n" + tongSoVe
        );

        tvDaBan.setText(
                "Đã bán\n" + soVeDaBan
        );

        tvConLai.setText(
                "Còn lại\n" + soVeConLai
        );

        tvTyLeBan.setText(
                "Tỷ lệ bán\n" + tyLeBan + "%"
        );
    }
}