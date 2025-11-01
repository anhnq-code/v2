// File: TaoLoaiChiTieuActivity.java
package com.example.expensetracker.System.Loaichitieu;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Feature.Activity.LoaiChiTieu.LoadLoaiChitieuActivity;
import com.example.expensetracker.Model.LoaichitieuModel;
import com.example.expensetracker.R;
import com.example.expensetracker.System.ChiTieuThang.TaochitieuActivity;
import com.example.expensetracker.db.DatabaseHelper;

import java.util.ArrayList;

public class TaoLoaiChiTieuActivity extends AppCompatActivity {

    private EditText editTextTenNgDung, editTextTenLoai, editTextMoTa;
    private Button buttonSave, buttonEdit;
    private ImageView btnBack;
    private DatabaseHelper dbHelper;
    private RecyclerView recyclerView;
    private LoaiChiTieuAdapter adapter;
    private ArrayList<LoaichitieuModel> loaiChiTieuList;
    private int currentUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loaichitieu);

        dbHelper = new DatabaseHelper(this);

        // Ánh xạ các view
        editTextTenNgDung = findViewById(R.id.edit_name_ngdung);
        editTextTenLoai = findViewById(R.id.edit_type);
        editTextMoTa = findViewById(R.id.edit_description);
        buttonSave = findViewById(R.id.button_save);
        buttonEdit = findViewById(R.id.button_edit);
        btnBack = findViewById(R.id.button_back);


        // Lấy thông tin session
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String userName = sharedPreferences.getString("USER_NAME", "");
        currentUserId = sharedPreferences.getInt("USER_ID", -1);

        editTextTenNgDung.setText(userName);
        editTextTenNgDung.setEnabled(false);

        // Cài đặt RecyclerView
        recyclerView = findViewById(R.id.recycler_view_expenses);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Khởi tạo danh sách và adapter
        loaiChiTieuList = new ArrayList<>();
        adapter = new LoaiChiTieuAdapter(this, loaiChiTieuList);
        recyclerView.setAdapter(adapter);

        // Tải dữ liệu ban đầu
        loadDataToList();

        // Xử lý sự kiện nút bấm
        buttonSave.setOnClickListener(v -> saveLoaiChiTieu());

        buttonEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoadLoaiChitieuActivity.class);
            startActivity(intent);
        });

        btnBack.setOnClickListener(v -> {
            finish();
        });
    }

    private void saveLoaiChiTieu() {
        String tenLoai = editTextTenLoai.getText().toString().trim();
        String moTa = editTextMoTa.getText().toString().trim();

        if (TextUtils.isEmpty(tenLoai)) {
            Toast.makeText(this, "Vui lòng nhập tên loại chi tiêu", Toast.LENGTH_SHORT).show();
            editTextTenLoai.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(moTa)) {
            Toast.makeText(this, "Vui lòng nhập mô tả chi tiêu", Toast.LENGTH_SHORT).show();
            editTextMoTa.requestFocus();
            return;
        }

        if (currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không tìm thấy thông tin người dùng.", Toast.LENGTH_SHORT).show();
            return;
        }

        // SỬA 1: Giả sử dbHelper.checkLoaiChiTieu cũng cần userId
        // Nếu bạn muốn check trùng tên trong CÙNG 1 user
        if (dbHelper.checkLoaiChiTieu(tenLoai, currentUserId)) {
            Toast.makeText(this, "Loại chi tiêu đã tồn tại", Toast.LENGTH_SHORT).show();
        } else {
            // SỬA 2 (FIX CHÍNH): Truyền currentUserId vào constructor
            // Giả sử LoaichitieuModel có constructor (int userId, String tenLoai, String moTa)
            LoaichitieuModel dataLoaiChitieu = new LoaichitieuModel(currentUserId, tenLoai, moTa);

            long result = dbHelper.Taoloaichitieu(dataLoaiChitieu);

            if (result > 0) {
                Toast.makeText(this, "Thêm thành công", Toast.LENGTH_SHORT).show();
                editTextTenLoai.setText("");
                editTextMoTa.setText("");
                editTextTenLoai.requestFocus();

                // SỬA 3: Bỏ comment dòng này để cập nhật RecyclerView
                loadDataToList();
            } else {
                Toast.makeText(this, "Thêm thất bại, vui lòng thử lại.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Phương thức để tải dữ liệu từ database và làm mới RecyclerView.
     */
    private void loadDataToList() {
        // SỬA 4: Chỉ tải dữ liệu của user hiện tại
        if (currentUserId != -1) {
            loaiChiTieuList.clear();
            // Giả sử bạn có phương thức getAllLoaiChiTieuByUserId trong DatabaseHelper
            loaiChiTieuList.addAll(dbHelper.getLoaiChiTieuById(currentUserId));
            adapter.notifyDataSetChanged();
        }
    }
}