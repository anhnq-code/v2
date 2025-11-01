package com.example.expensetracker.System.Loaichitieu;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.example.expensetracker.Model.LoaichitieuModel;
import com.example.expensetracker.R;
import com.example.expensetracker.db.DatabaseHelper;

public class SuaLoaiChiTieuActivity extends AppCompatActivity {

    private EditText editTenNgDung, editTenLoaiChiTieu, editMoTa;
    private Button buttonSave, buttonXoa;
    private ImageView buttonCancel;
    private DatabaseHelper dbHelper;

    // SỬA 1: Thêm biến để giữ đối tượng đang được sửa
    private LoaichitieuModel loaiChiTieuCanSua;
    private int loaiChiTieuId; // Sửa lại tên biến theo chuẩn camelCase

    public static final String EXTRA_LOAICHITIEU_ID = "LOAICHITIEU_ID";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sua_loai_chi_tieu);

        // Ánh xạ
        editTenNgDung = findViewById(R.id.edit_tenNgDung);
        editTenLoaiChiTieu = findViewById(R.id.edit_ten_loaichitieu);
        editMoTa = findViewById(R.id.edit_description);
        buttonSave = findViewById(R.id.button_save);
        buttonCancel = findViewById(R.id.view_details_button);
        buttonXoa = findViewById(R.id.button_delete);

        // Khởi tạo
        dbHelper = new DatabaseHelper(this);

        // Lấy ID từ Intent
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(EXTRA_LOAICHITIEU_ID)) {
            loaiChiTieuId = intent.getIntExtra(EXTRA_LOAICHITIEU_ID, -1);
        } else {
            Toast.makeText(this, "Lỗi: Không có dữ liệu để sửa", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load dữ liệu
        loadData();

        // Cài đặt nút bấm
        buttonCancel.setOnClickListener(v -> finish());
        buttonSave.setOnClickListener(v -> saveData());
        // SỬA 2: Đảm bảo truyền đúng đối tượng vào hàm xóa
        buttonXoa.setOnClickListener(v -> hienThiHopThoaiXacNhan(loaiChiTieuCanSua));
    }

    private void loadData() {
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        int currentUserId = sharedPreferences.getInt("USER_ID", -1);

        if (currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không xác định được người dùng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        if (loaiChiTieuId == -1) {
            Toast.makeText(this, "Lỗi: ID loại chi tiêu không hợp lệ", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // THÊM LOG ĐỂ KIỂM TRA
        Log.d("SUA_LOAI_DEBUG", "Đang tìm kiếm với LoaiChiTieuID: " + loaiChiTieuId + " và UserID: " + currentUserId);

        loaiChiTieuCanSua = dbHelper.getLoaiChiTieuByIdAndUser(loaiChiTieuId, currentUserId);

        // BỎ COMMENT KHỐI NÀY - RẤT QUAN TRỌNG!
        if (loaiChiTieuCanSua == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy dữ liệu trong database", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Code dưới đây chỉ được chạy khi đối tượng không phải là null
        String userName = sharedPreferences.getString("USER_NAME", "");
        editTenNgDung.setText(userName);
        editTenNgDung.setEnabled(false);

        editTenLoaiChiTieu.setText(loaiChiTieuCanSua.getTenloaichitieu());
        editMoTa.setText(loaiChiTieuCanSua.getMotaloaichitieu());
    }

    private void saveData() {
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        int currentUserId = sharedPreferences.getInt("USER_ID", -1);
        if (loaiChiTieuCanSua == null) {
            Toast.makeText(this, "Lỗi: Không có dữ liệu để lưu", Toast.LENGTH_SHORT).show();
            return;
        }

        // Lấy dữ liệu mới
        String tenLoaiChiTieuMoi = editTenLoaiChiTieu.getText().toString().trim();
        String moTaMoi = editMoTa.getText().toString().trim();

        // Kiểm tra rỗng
        if (TextUtils.isEmpty(tenLoaiChiTieuMoi)) {
            Toast.makeText(this, "Vui lòng nhập tên loại chi tiêu", Toast.LENGTH_SHORT).show();
            return;
        }

        // Cập nhật model
        loaiChiTieuCanSua.setTenloaichitieu(tenLoaiChiTieuMoi);
        loaiChiTieuCanSua.setMotaloaichitieu(moTaMoi);
        loaiChiTieuCanSua.setUserID(currentUserId);


        boolean success = dbHelper.updateLoaiChiTieu(loaiChiTieuCanSua);

        if (success) {
            Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Cập nhật thất bại! ID: " + loaiChiTieuCanSua.getId(), Toast.LENGTH_LONG).show();
        }
    }

    private void hienThiHopThoaiXacNhan(final LoaichitieuModel loaiChiTieuCanXoa) {
        if (loaiChiTieuCanXoa == null) {
            Toast.makeText(this, getString(R.string.error_nothing_to_delete), Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.confirm_delete));
        builder.setMessage(getString(R.string.confirm_delete_expense_type, loaiChiTieuCanXoa.getTenloaichitieu()));
        builder.setIcon(android.R.drawable.ic_dialog_alert);

        builder.setPositiveButton(getString(R.string.delete_button), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                thucHienXoa(loaiChiTieuCanXoa);
            }
        });

        builder.setNegativeButton(getString(R.string.cancel), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void thucHienXoa(LoaichitieuModel loaiChiTieuCanXoa) {
        if (loaiChiTieuCanXoa == null) {
            Toast.makeText(this, getString(R.string.error_no_object), Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = dbHelper.deleteLoaiChiTieu(loaiChiTieuCanXoa);

        if (success) {
            Toast.makeText(this, getString(R.string.delete_success), Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Xóa thất bại! ID: " + loaiChiTieuCanXoa.getId(), Toast.LENGTH_LONG).show();
        }
    }
}