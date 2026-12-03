package vn.edu.vhu.ltdd.eventmanagementadmin;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class QuanLyVeActivity extends AppCompatActivity {

    Spinner spnSuKien;
    Button btnThemLoaiVe;
    ListView lvDanhSachLoaiVe;

    ArrayList<String> danhSachSuKien;
    ArrayAdapter<String> adapterSuKien;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quan_ly_ve);

        spnSuKien = findViewById(R.id.spnSuKien);
        btnThemLoaiVe = findViewById(R.id.btnThemLoaiVe);
        lvDanhSachLoaiVe = findViewById(R.id.lvDanhSachLoaiVe);

        danhSachSuKien = new ArrayList<>();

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

        ArrayList<String> danhSachLoaiVe = new ArrayList<>();

        ArrayAdapter<String> adapterLoaiVe = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                danhSachLoaiVe
        );

        lvDanhSachLoaiVe.setAdapter(adapterLoaiVe);

        btnThemLoaiVe.setOnClickListener(v -> {
            // Sẽ bổ sung chức năng thêm loại vé ở bước tiếp theo.
        });
    }
}