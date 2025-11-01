package com.example.expensetracker.Feature.Activity.ChiTieu;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.expensetracker.Feature.Activity.ChucNangActivity;
import com.example.expensetracker.Model.ChitieuModel;
import com.example.expensetracker.R;
import com.example.expensetracker.System.ChiTieuThang.SuachitieuActivity;
import com.example.expensetracker.db.DatabaseHelper;
import java.util.ArrayList;

public class LoadChiTieuActivity extends AppCompatActivity implements LoadChitieuAdapter.OnItemClickListener, LoadChitieuAdapter.OnDeleteClickListener {

    private ImageView buttonBack;
    private DatabaseHelper dbHelper;
    private LoadChitieuAdapter loadChitieuAdapter;
    private ArrayList<ChitieuModel> taochitieuList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chitieuthanglist);

        dbHelper = new DatabaseHelper(this);

        buttonBack = findViewById(R.id.button_back);
        buttonBack.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChucNangActivity.class);
            startActivity(intent);;
        });

        RecyclerView recyclerView = findViewById(R.id.recycler_view_expenses);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        taochitieuList = new ArrayList<>();
        loadChitieuAdapter = new LoadChitieuAdapter(this, taochitieuList, this);
        loadChitieuAdapter.setOnDeleteClickListener(this);
        recyclerView.setAdapter(loadChitieuAdapter);

        loadDataToList();
    }

    // SỬA: Load lại dữ liệu khi quay lại màn hình này (từ màn hình Sửa)
    @Override
    protected void onResume() {
        super.onResume();
        loadDataToList();
    }

    private void loadDataToList() {
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        // SỬA LỖI 1: Phải lấy "USER_ID" (int)
        int currentUserId = sharedPreferences.getInt("USER_ID", -1);

        if (currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không tìm thấy ID người dùng.", Toast.LENGTH_SHORT).show();
            taochitieuList.clear();
            loadChitieuAdapter.notifyDataSetChanged();
            return;
        }

        // Chuyển ID (int) sang ID (String) để truyền vào hàm
        String userIdString = String.valueOf(currentUserId);

        // SỬA LỖI 2: Truy vấn bằng ID (String)
        taochitieuList.clear();
        taochitieuList.addAll(dbHelper.getAllChiTieu(userIdString));
        loadChitieuAdapter.notifyDataSetChanged();
    }

    @Override
    public void onItemClick(ChitieuModel chitieuModel) {
        int chiTieuId = chitieuModel.getId();

        Intent intent = new Intent(this, SuachitieuActivity.class);
        intent.putExtra(SuachitieuActivity.EXTRA_CHITIEU_ID, chiTieuId);
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(ChitieuModel chitieuModel) {
        showDeleteConfirmationDialog(chitieuModel);
    }

    private void showDeleteConfirmationDialog(final ChitieuModel chitieuModel) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.confirm_delete));
        builder.setMessage(getString(R.string.confirm_delete_expense_limit, chitieuModel.getTenchitieu()));
        builder.setIcon(android.R.drawable.ic_dialog_alert);

        builder.setPositiveButton("Xóa", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                deleteChiTieu(chitieuModel);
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

    private void deleteChiTieu(ChitieuModel chitieuModel) {
        boolean success = dbHelper.deleteChiTieu(chitieuModel);

        if (success) {
            Toast.makeText(this, "Xóa thành công!", Toast.LENGTH_SHORT).show();
            loadDataToList();
        } else {
            Toast.makeText(this, "Xóa thất bại!", Toast.LENGTH_SHORT).show();
        }
    }
}