package com.example.expensetracker.System.ChiTieuThang;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.example.expensetracker.Model.ChitieuModel;
import com.example.expensetracker.R;
import com.example.expensetracker.db.DatabaseHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class SuachitieuActivity extends AppCompatActivity {
    private EditText editNameNgdung, editTenChiTieu, editSoTien, editMoTa;
    private EditText edtDateStart, edtDateEnd;

    private Calendar myCalendarStart, myCalendarEnd;
    private DatabaseHelper dbHelper;
    private Button buttonSave, buttonXoa;
    private ImageView buttonCancel;

    private ChitieuModel chitieuCanSua;
    private int chiTieuId;

    private SimpleDateFormat displayFormat;
    private SimpleDateFormat dbFormat;
    public static final String EXTRA_CHITIEU_ID = "CHITIEU_ID";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_suachitieu);

        // Ánh xạ
        editNameNgdung = findViewById(R.id.edit_name_ngdung);
        editTenChiTieu = findViewById(R.id.edit_ten_chitieu);
        editSoTien = findViewById(R.id.edit_soTien);
        editMoTa = findViewById(R.id.edit_description);
        edtDateStart = findViewById(R.id.edtDateStart);
        edtDateEnd = findViewById(R.id.edtDateEnd);
        buttonSave = findViewById(R.id.button_save);
        buttonCancel = findViewById(R.id.view_details_button);
        buttonXoa = findViewById(R.id.button_delete);

        // Khởi tạo
        dbHelper = new DatabaseHelper(this);
        myCalendarStart = Calendar.getInstance();
        myCalendarEnd = Calendar.getInstance();
        displayFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        dbFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        // Đoạn code đã sửa
        Intent intent = getIntent();
        // Sửa "CHITINOUS_ID" thành "CHITIEU_ID"
        if (intent != null && intent.hasExtra("CHITIEU_ID")) {
            chiTieuId = intent.getIntExtra("CHITIEU_ID", -1);
        } else {
            Toast.makeText(this, "Lỗi: Không có dữ liệu để sửa", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load dữ liệu
        loadData();

        // Cài đặt Date Pickers
        setupDatePicker();

        // Cài đặt nút bấm
        buttonCancel.setOnClickListener(v -> finish());
        buttonSave.setOnClickListener(v -> saveData());
        buttonXoa.setOnClickListener(v -> hienThiHopThoaiXacNhan(chitieuCanSua));
    }

    private void loadData() {

        // Lấy ID người dùng hiện tại từ SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        int currentUserId = sharedPreferences.getInt("USER_ID", -1);

        // Kiểm tra xem ID người dùng có hợp lệ không
        if (currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không xác định được người dùng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        if (chiTieuId == -1) {
            Toast.makeText(this, "Lỗi: ID chi tiêu không hợp lệ", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        chitieuCanSua = dbHelper.getChiTieuById(chiTieuId, currentUserId);

        if (chitieuCanSua == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy dữ liệu", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Lấy tên người dùng từ SharedPreferences
        String userName = sharedPreferences.getString("USER_NAME", "");
        editNameNgdung.setText(userName);
        editNameNgdung.setEnabled(false);

        // Hiển thị dữ liệu hiện tại
        editTenChiTieu.setText(chitieuCanSua.getTenchitieu());
        editSoTien.setText(String.valueOf(chitieuCanSua.getSotien()));
        editMoTa.setText(chitieuCanSua.getMota());

        // Định dạng và hiển thị ngày
        try {
            if (chitieuCanSua.getNgaytao() != null && !chitieuCanSua.getNgaytao().isEmpty()) {
                edtDateStart.setText(displayFormat.format(dbFormat.parse(chitieuCanSua.getNgaytao())));
                myCalendarStart.setTime(dbFormat.parse(chitieuCanSua.getNgaytao()));
            }
            if (chitieuCanSua.getNgayketthuc() != null && !chitieuCanSua.getNgayketthuc().isEmpty()) {
                edtDateEnd.setText(displayFormat.format(dbFormat.parse(chitieuCanSua.getNgayketthuc())));
                myCalendarEnd.setTime(dbFormat.parse(chitieuCanSua.getNgayketthuc()));
            }
        } catch (ParseException e) {
            e.printStackTrace();
            // Nếu có lỗi parse, sử dụng giá trị gốc
            edtDateStart.setText(chitieuCanSua.getNgaytao());
            edtDateEnd.setText(chitieuCanSua.getNgayketthuc());
        }
    }

    private void setupDatePicker() {
        DatePickerDialog.OnDateSetListener dateStartSetListener = (view, year, month, dayOfMonth) -> {
            myCalendarStart.set(Calendar.YEAR, year);
            myCalendarStart.set(Calendar.MONTH, month);
            myCalendarStart.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateLabel(edtDateStart, myCalendarStart);
        };

        DatePickerDialog.OnDateSetListener dateEndSetListener = (view, year, month, dayOfMonth) -> {
            myCalendarEnd.set(Calendar.YEAR, year);
            myCalendarEnd.set(Calendar.MONTH, month);
            myCalendarEnd.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateLabel(edtDateEnd, myCalendarEnd);
        };

        edtDateStart.setOnClickListener(v -> new DatePickerDialog(SuachitieuActivity.this, dateStartSetListener,
                myCalendarStart.get(Calendar.YEAR),
                myCalendarStart.get(Calendar.MONTH),
                myCalendarStart.get(Calendar.DAY_OF_MONTH)).show());

        edtDateEnd.setOnClickListener(v -> new DatePickerDialog(SuachitieuActivity.this, dateEndSetListener,
                myCalendarEnd.get(Calendar.YEAR),
                myCalendarEnd.get(Calendar.MONTH),
                myCalendarEnd.get(Calendar.DAY_OF_MONTH)).show());
    }

    private void updateLabel(EditText editText, Calendar calendar) {
        editText.setText(displayFormat.format(calendar.getTime()));
    }

    private void saveData() {
        if (chitieuCanSua == null) {
            Toast.makeText(this, "Lỗi: Không có dữ liệu để lưu", Toast.LENGTH_SHORT).show();
            return;
        }

        // Lấy dữ liệu mới
        String tenChiTieu = editTenChiTieu.getText().toString().trim();
        String soTienStr = editSoTien.getText().toString().trim();
        String moTa = editMoTa.getText().toString().trim();
        String ngayBatDauDisplay = edtDateStart.getText().toString().trim();
        String ngayKetThucDisplay = edtDateEnd.getText().toString().trim();

        // Kiểm tra rỗng
        if (TextUtils.isEmpty(tenChiTieu) || TextUtils.isEmpty(soTienStr)) {
            Toast.makeText(this, "Vui lòng nhập tên chi tiêu và số tiền", Toast.LENGTH_SHORT).show();
            return;
        }

        double soTienDouble;
        int soTien; // Giữ nguyên kiểu int
        try {
            // 1. Parse chuỗi (ví dụ "10.0") sang kiểu double
            soTienDouble = Double.parseDouble(soTienStr);

            // 2. Kiểm tra xem có phải là số nguyên không (ví dụ: 10.0)
            // Nếu là số thập phân (ví dụ: 10.5), thì (soTienDouble % 1) sẽ khác 0
            if (soTienDouble % 1 != 0) {
                Toast.makeText(this, "Số tiền phải là số nguyên", Toast.LENGTH_SHORT).show();
                return;
            }

            // 3. Ép kiểu double (10.0) về int (10)
            soTien = (int) soTienDouble;

            // 4. Kiểm tra số tiền
            if (soTien <= 0) {
                Toast.makeText(this, "Số tiền phải lớn hơn 0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Số tiền không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }


        // Chuyển đổi ngày tháng
        String ngayBatDauForDb = ngayBatDauDisplay;
        String ngayKetThucForDb = ngayKetThucDisplay;

        try {
            if (!TextUtils.isEmpty(ngayBatDauDisplay)) {
                ngayBatDauForDb = dbFormat.format(displayFormat.parse(ngayBatDauDisplay));
            }
            if (!TextUtils.isEmpty(ngayKetThucDisplay)) {
                ngayKetThucForDb = dbFormat.format(displayFormat.parse(ngayKetThucDisplay));
            }
        } catch (ParseException e) {
            Toast.makeText(this, "Định dạng ngày không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        // Cập nhật model
        chitieuCanSua.setTenchitieu(tenChiTieu);
        chitieuCanSua.setSotien(soTien);
        chitieuCanSua.setMota(moTa);
        chitieuCanSua.setNgaytao(ngayBatDauForDb);
        chitieuCanSua.setNgayketthuc(ngayKetThucForDb);

        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        int currentUserId = sharedPreferences.getInt("USER_ID", -1);
        chitieuCanSua.setUserID(currentUserId);

        boolean success = dbHelper.updateChiTieu(chitieuCanSua);

        if (success) {
            Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            // --- SỬA DÒNG NÀY ---
            // Chúng ta sẽ hiển thị ID và UserID ngay trên Toast
            Toast.makeText(this, "Thất bại! Đang sửa ID: " + chitieuCanSua.getId() + " của User: " + chitieuCanSua.getUserID(), Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Hàm này được gọi khi người dùng bấm nút "Xóa" trên giao diện.
     * Nó hiển thị hộp thoại xác nhận.
     */
    private void hienThiHopThoaiXacNhan(final ChitieuModel chitieuCanXoa) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.confirm_delete));
        builder.setMessage(getString(R.string.confirm_delete_expense));
        builder.setIcon(android.R.drawable.ic_dialog_alert);

        // Nút "Xóa"
        builder.setPositiveButton(getString(R.string.delete_button), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // Khi người dùng bấm "Xóa", gọi hàm thực hiện xóa
                thucHienXoa(chitieuCanXoa);
            }
        });

        // Nút "Hủy"
        builder.setNegativeButton(getString(R.string.cancel), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }
    private void thucHienXoa(ChitieuModel chitieuCanXoa) {
        if (chitieuCanXoa == null) {
            Toast.makeText(this, "Lỗi: Không có đối tượng để xóa", Toast.LENGTH_SHORT).show();
            return;
        }

        // Giả sử dbHelper đã được khởi tạo
        boolean success = dbHelper.deleteChiTieu(chitieuCanXoa);

        if (success) {
            Toast.makeText(this, getString(R.string.delete_success), Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Xóa thất bại! Lỗi xóa ID: " + chitieuCanXoa.getId() + " của User: " + chitieuCanSua.getUserID(), Toast.LENGTH_LONG).show();
        }
    }
}