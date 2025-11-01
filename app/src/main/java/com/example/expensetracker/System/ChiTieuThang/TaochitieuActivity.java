package com.example.expensetracker.System.ChiTieuThang;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.Feature.Activity.ChiTieu.LoadChiTieuActivity;
import com.example.expensetracker.Model.ChitieuModel;
import com.example.expensetracker.R;
import com.example.expensetracker.db.DatabaseHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class TaochitieuActivity extends AppCompatActivity {

    private EditText editNameNgdung, editTenChiTieu, editMoTa, editSoTien;
    private EditText edtDateStart, edtDateEnd;
    private Calendar myCalendarStart, myCalendarEnd;
    private DatabaseHelper dbHelper;
    private Button buttonSave, btnEdit;
    private ImageView buttonCancel;

    private SimpleDateFormat displaySdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    private ChiTieuAdapter ChitieuAdapter;
    private ArrayList<ChitieuModel> taochitieuList;
    private int currentUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_taochitieu);

        dbHelper = new DatabaseHelper(this);

        // Ánh xạ
        edtDateStart = findViewById(R.id.edtDateStart);
        edtDateEnd = findViewById(R.id.edtDateEnd);
        myCalendarStart = Calendar.getInstance();
        myCalendarEnd = Calendar.getInstance();
        editNameNgdung = findViewById(R.id.edit_name_ngdung);
        editTenChiTieu = findViewById(R.id.edit_ten_chitieu);
        editMoTa = findViewById(R.id.edit_description);
        editSoTien = findViewById(R.id.edit_soTien);
        btnEdit = findViewById(R.id.button_edit);
        buttonSave = findViewById(R.id.button_save);
        buttonCancel = findViewById(R.id.button_back);


        // Lấy thông tin session
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String userName = sharedPreferences.getString("USER_NAME", "");
        currentUserId = sharedPreferences.getInt("USER_ID", -1);

        editNameNgdung.setText(userName);
        editNameNgdung.setEnabled(false);

        // Danh sách chi tiêu
        RecyclerView recyclerView = findViewById(R.id.recycler_view_expenses);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        taochitieuList = new ArrayList<>();
        ChitieuAdapter = new ChiTieuAdapter(this, taochitieuList);
        recyclerView.setAdapter(ChitieuAdapter);

        loadDataToList(); // Tải dữ liệu ban đầu

        DatePickerDialog.OnDateSetListener dateSetListenerStart = (view, year, month, dayOfMonth) -> {
            myCalendarStart.set(Calendar.YEAR, year);
            myCalendarStart.set(Calendar.MONTH, month);
            myCalendarStart.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateLabelStart();

            if (!edtDateEnd.getText().toString().isEmpty()) {
                try {
                    Date endDate = displaySdf.parse(edtDateEnd.getText().toString());
                    myCalendarEnd.setTime(endDate);
                    if (myCalendarStart.after(myCalendarEnd)) {
                        edtDateEnd.setText("");
                        Toast.makeText(TaochitieuActivity.this, "Vui lòng chọn lại ngày kết thúc.", Toast.LENGTH_LONG).show();
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
        };

        edtDateStart.setOnClickListener(v -> new DatePickerDialog(TaochitieuActivity.this, dateSetListenerStart,
                myCalendarStart.get(Calendar.YEAR),
                myCalendarStart.get(Calendar.MONTH),
                myCalendarStart.get(Calendar.DAY_OF_MONTH)).show());

        // --- Cấu hình cho Ngày kết thúc ---
        DatePickerDialog.OnDateSetListener dateSetListenerEnd = (view, year, month, dayOfMonth) -> {
            if (edtDateStart.getText().toString().isEmpty()) {
                Toast.makeText(TaochitieuActivity.this, "Vui lòng chọn ngày bắt đầu trước", Toast.LENGTH_SHORT).show();
                return;
            }

            Calendar tempCalendarEnd = Calendar.getInstance();
            tempCalendarEnd.set(Calendar.YEAR, year);
            tempCalendarEnd.set(Calendar.MONTH, month);
            tempCalendarEnd.set(Calendar.DAY_OF_MONTH, dayOfMonth);

            if (tempCalendarEnd.after(myCalendarStart)) {
                myCalendarEnd = tempCalendarEnd;
                updateLabelEnd();
            } else {
                Toast.makeText(TaochitieuActivity.this, "Ngày kết thúc phải sau ngày bắt đầu", Toast.LENGTH_SHORT).show();
            }
        };

        edtDateEnd.setOnClickListener(v -> new DatePickerDialog(TaochitieuActivity.this, dateSetListenerEnd,
                myCalendarStart.get(Calendar.YEAR),
                myCalendarStart.get(Calendar.MONTH),
                myCalendarStart.get(Calendar.DAY_OF_MONTH)).show());


        buttonSave.setOnClickListener(v -> saveChiTieu());
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoadChiTieuActivity.class);
            startActivity(intent);
        });
        buttonCancel.setOnClickListener(v -> {
            finish();
        });
    }

    private void updateLabelStart() {
        edtDateStart.setText(displaySdf.format(myCalendarStart.getTime()));
    }

    private void updateLabelEnd() {
        edtDateEnd.setText(displaySdf.format(myCalendarEnd.getTime()));
    }

    public void saveChiTieu() {
        String tenChiTieu = editTenChiTieu.getText().toString().trim();
        String moTa = editMoTa.getText().toString().trim();
        String soTienStr = editSoTien.getText().toString().trim();
        String ngayBatDauStr = edtDateStart.getText().toString().trim();
        String ngayKetThucStr = edtDateEnd.getText().toString().trim();

        // <-- SỬA LỖI 3: Kiểm tra biến toàn cục 'currentUserId'
        if (currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không tìm thấy ID người dùng. Vui lòng đăng nhập lại.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(tenChiTieu) || TextUtils.isEmpty(soTienStr) ||
                TextUtils.isEmpty(ngayBatDauStr) || TextUtils.isEmpty(ngayKetThucStr)) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        SimpleDateFormat dbSdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String ngayBatDauForDb;
        String ngayKetThucForDb;
        try {
            Date dateStart = displaySdf.parse(ngayBatDauStr);
            Date dateEnd = displaySdf.parse(ngayKetThucStr);
            ngayBatDauForDb = dbSdf.format(dateStart);
            ngayKetThucForDb = dbSdf.format(dateEnd);
        } catch (ParseException e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi định dạng ngày tháng nội bộ.", Toast.LENGTH_SHORT).show();
            return;
        }

        long soTien;
        try {
            soTienStr = editSoTien.getText().toString().trim();
            if (soTienStr.endsWith(".0")) {
                soTienStr = soTienStr.substring(0, soTienStr.length() - 2);
            }
            soTien = Long.parseLong(soTienStr);
            if (soTien <= 0) {
                Toast.makeText(this, "Số tiền phải lớn hơn 0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Số tiền không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }
        if (dbHelper.checkTenChiTieu(tenChiTieu, currentUserId)) {
            Toast.makeText(this, "Tên chi tiêu đã tồn tại", Toast.LENGTH_SHORT).show();
            return;
        } else {
            ChitieuModel taochitieu = new ChitieuModel();

            taochitieu.setUserID(currentUserId);

            // Gán các giá trị khác
            taochitieu.setTenchitieu(tenChiTieu);
            taochitieu.setSotien(soTien);
            taochitieu.setMota(moTa);
            taochitieu.setNgaytao(ngayBatDauForDb);
            taochitieu.setNgayketthuc(ngayKetThucForDb);

            // (Lưu ý: Bạn phải sửa cả hàm Taochitieu trong DatabaseHelper như tôi đã hướng dẫn)
            long result = dbHelper.Taochitieu(taochitieu);

            if (result > 0) {
                Toast.makeText(this, "Thêm thành công", Toast.LENGTH_SHORT).show();
                loadDataToList(); // Tải lại danh sách

                // Xóa trống các ô input
                editTenChiTieu.setText("");
                editMoTa.setText("");
                editSoTien.setText("");
                edtDateStart.setText("");
                edtDateEnd.setText("");
            }
            else {
                Toast.makeText(this, "Thêm thất bại, vui lòng thử lại.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void loadDataToList() {
        // <-- SỬA LỖI 6: Dùng biến toàn cục 'currentUserId' đã lấy ở onCreate

        if (currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không thể tải dữ liệu người dùng.", Toast.LENGTH_SHORT).show();
            taochitieuList.clear(); // Xóa danh sách cũ nếu có lỗi
            ChitieuAdapter.notifyDataSetChanged();
            return;
        }

        // Chuyển int ID thành String để truyền vào hàm (nếu hàm getAllChiTieu yêu cầu String)
        String userIdString = String.valueOf(currentUserId);

        taochitieuList.clear(); // Xóa dữ liệu cũ
        taochitieuList.addAll(dbHelper.getAllChiTieu(userIdString)); // Thêm dữ liệu mới
        ChitieuAdapter.notifyDataSetChanged(); // Báo cho Adapter biết dữ liệu đã thay đổi
    }
}