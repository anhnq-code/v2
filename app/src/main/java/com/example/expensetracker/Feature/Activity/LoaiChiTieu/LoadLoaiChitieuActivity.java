package com.example.expensetracker.Feature.Activity.LoaiChiTieu;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.expensetracker.Model.LoaichitieuModel;
import com.example.expensetracker.R;
import com.example.expensetracker.System.Loaichitieu.SuaLoaiChiTieuActivity;
import com.example.expensetracker.db.DatabaseHelper;
import java.util.ArrayList;

public class LoadLoaiChitieuActivity extends AppCompatActivity implements LoadLoaiChitieuAdapter.OnItemClickListener, LoadLoaiChitieuAdapter.OnDeleteClickListener {
    private ImageView buttonBack;
    private DatabaseHelper dbHelper;
    private LoadLoaiChitieuAdapter loadLoaiChitieuAdapter;
    private ArrayList<LoaichitieuModel> loaichitieuList;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_danh_muc_chi_tieu);

        buttonBack = findViewById(R.id.button_back);
        buttonBack.setOnClickListener(v -> {
            // TỐT HƠN: Dùng finish() để quay lại màn hình trước đó một cách tự nhiên.
            finish();
        });

        recyclerView = findViewById(R.id.recycler_view_expenses);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new DatabaseHelper(this);
        loaichitieuList = new ArrayList<>();
        loadLoaiChitieuAdapter = new LoadLoaiChitieuAdapter(this, loaichitieuList, this);
        loadLoaiChitieuAdapter.setOnDeleteClickListener(this);
        recyclerView.setAdapter(loadLoaiChitieuAdapter);
        
        loadDataToList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Luôn load lại dữ liệu khi quay lại Activity này để cập nhật thay đổi
        loadDataToList();
    }

    private void loadDataToList() {
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        int currentUserId = sharedPreferences.getInt("USER_ID", -1);

        // THÊM: Kiểm tra ID người dùng hợp lệ, giống như file mẫu
        if (currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không tìm thấy ID người dùng.", Toast.LENGTH_SHORT).show();
            loaichitieuList.clear();
            loadLoaiChitieuAdapter.notifyDataSetChanged();
            return;
        }

        loaichitieuList.clear();
        // SỬA 1: Gọi đúng hàm để lấy về DANH SÁCH các loại chi tiêu theo User ID.
        // Tên hàm này phải là hàm trả về ArrayList trong DatabaseHelper của bạn.
        loaichitieuList.addAll(dbHelper.getLoaiChiTieuById(currentUserId));
        loadLoaiChitieuAdapter.notifyDataSetChanged();
        Log.d("LoadLoaiChiTieu", "Data loaded, list size: " + loaichitieuList.size());
    }

    @Override
    public void onItemClick(LoaichitieuModel loaichitieuModel) {
        Intent intent = new Intent(this, SuaLoaiChiTieuActivity.class);
        intent.putExtra(SuaLoaiChiTieuActivity.EXTRA_LOAICHITIEU_ID, loaichitieuModel.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(LoaichitieuModel loaichitieuModel) {
        showDeleteConfirmationDialog(loaichitieuModel);
    }

    private void showDeleteConfirmationDialog(final LoaichitieuModel loaichitieuModel) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.confirm_delete));
        builder.setMessage(getString(R.string.confirm_delete_category, loaichitieuModel.getTenloaichitieu()));
        builder.setIcon(android.R.drawable.ic_dialog_alert);

        builder.setPositiveButton("Xóa", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                deleteLoaiChiTieu(loaichitieuModel);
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

    private void deleteLoaiChiTieu(LoaichitieuModel loaichitieuModel) {
        boolean success = dbHelper.deleteLoaiChiTieu(loaichitieuModel);

        if (success) {
            Toast.makeText(this, "Xóa thành công!", Toast.LENGTH_SHORT).show();
            loadDataToList();
        } else {
            Toast.makeText(this, "Xóa thất bại!", Toast.LENGTH_SHORT).show();
        }
    }
}