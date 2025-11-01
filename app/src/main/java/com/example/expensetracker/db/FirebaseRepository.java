package com.example.expensetracker.db;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.expensetracker.Model.AuthenModel;
import com.example.expensetracker.Model.BudgetModel;
import com.example.expensetracker.Model.ExpenseItemModel;
import com.example.expensetracker.Model.LoaichitieuModel;
import com.example.expensetracker.Model.NotificationModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class FirebaseRepository {
    
    private static final String TAG = "FirebaseRepository";
    private Context context;
    private DatabaseReference databaseRef;
    private DatabaseHelper dbHelper;
    
    public FirebaseRepository(Context context) {
        this.context = context;
        this.dbHelper = new DatabaseHelper(context);
        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
        this.databaseRef = firebaseDatabase.getReference("expense_tracker");
    }
    
    // ============================================================================
    // SYNC USER DATA
    // ============================================================================
    
    /**
     * Sync user data to Firebase
     */
    public void syncUserToFirebase(int userId, SyncCallback callback) {
        try {
            // Get user email from SharedPreferences or database
            SharedPreferences prefs = context.getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
            String email = prefs.getString("EMAIL", "");
            
            AuthenModel user = null;
            if (!email.isEmpty()) {
                user = dbHelper.getUserInfoByEmail(email);
            }
            
            if (user == null || user.getId() != userId) {
                // Try to get user data differently - just create a simple map
                DatabaseReference userRef = databaseRef.child("users").child(String.valueOf(userId));
                
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", userId);
                userMap.put("syncedAt", System.currentTimeMillis());
                
                userRef.setValue(userMap)
                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                Log.d(TAG, "User synced successfully to Firebase");
                                callback.onSuccess("User synced successfully");
                            } else {
                                Log.e(TAG, "Failed to sync user: " + task.getException());
                                callback.onError(task.getException().getMessage());
                            }
                        }
                    });
                return;
            }
            
            DatabaseReference userRef = databaseRef.child("users").child(String.valueOf(userId));
            
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("name", user.getHoTen());
            userMap.put("email", user.getEmail());
            // Don't sync password for security
            
            userRef.setValue(userMap)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "User synced successfully to Firebase");
                            callback.onSuccess("User synced successfully");
                        } else {
                            Log.e(TAG, "Failed to sync user: " + task.getException());
                            callback.onError(task.getException().getMessage());
                        }
                    }
                });
        } catch (Exception e) {
            Log.e(TAG, "Error syncing user", e);
            callback.onError(e.getMessage());
        }
    }
    
    /**
     * Sync user data from Firebase to local
     */
    public void syncUserFromFirebase(int userId, SyncCallback callback) {
        DatabaseReference userRef = databaseRef.child("users").child(String.valueOf(userId));
        
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    try {
                        AuthenModel user = snapshot.getValue(AuthenModel.class);
                        if (user != null) {
                            // User data already exists, no need to update
                            callback.onSuccess("User data exists in Firebase");
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error syncing user from Firebase", e);
                        callback.onError(e.getMessage());
                    }
                } else {
                    callback.onSuccess("No user data in Firebase");
                }
            }
            
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error reading user from Firebase", error.toException());
                callback.onError(error.getMessage());
            }
        });
    }
    
    // ============================================================================
    // SYNC EXPENSE ITEMS
    // ============================================================================
    
    /**
     * Sync expense items to Firebase
     */
    public void syncExpensesToFirebase(int userId, SyncCallback callback) {
        try {
            ArrayList<ExpenseItemModel> expenses = dbHelper.getAllExpenseItems(userId);
            DatabaseReference expensesRef = databaseRef.child("users").child(String.valueOf(userId)).child("expense_items");
            
            Map<String, Object> expenseMap = new HashMap<>();
            for (ExpenseItemModel expense : expenses) {
                Map<String, Object> itemMap = new HashMap<>();
                itemMap.put("id", expense.getId());
                itemMap.put("userId", expense.getUserId());
                itemMap.put("categoryId", expense.getCategoryId());
                itemMap.put("name", expense.getName());
                itemMap.put("amount", expense.getAmount());
                itemMap.put("description", expense.getDescription());
                itemMap.put("date", expense.getDate());
                expenseMap.put(String.valueOf(expense.getId()), itemMap);
            }
            
            expensesRef.setValue(expenseMap)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "Expenses synced successfully to Firebase: " + expenses.size());
                            callback.onSuccess("Synced " + expenses.size() + " expense items");
                        } else {
                            Log.e(TAG, "Failed to sync expenses", task.getException());
                            callback.onError(task.getException().getMessage());
                        }
                    }
                });
        } catch (Exception e) {
            Log.e(TAG, "Error syncing expenses", e);
            callback.onError(e.getMessage());
        }
    }
    
    /**
     * Sync expense items from Firebase to local
     */
    public void syncExpensesFromFirebase(int userId, SyncCallback callback) {
        DatabaseReference expensesRef = databaseRef.child("users").child(String.valueOf(userId)).child("expense_items");
        
        expensesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                try {
                    int count = 0;
                    for (DataSnapshot itemSnapshot : snapshot.getChildren()) {
                        ExpenseItemModel expense = itemSnapshot.getValue(ExpenseItemModel.class);
                        if (expense != null) {
                            // Check if expense already exists
                            ExpenseItemModel existing = dbHelper.getExpenseItemById(expense.getId(), userId);
                            if (existing == null) {
                                // Add new expense
                                dbHelper.addExpenseItem(
                                    expense.getUserId(),
                                    expense.getCategoryId(),
                                    expense.getName(),
                                    expense.getAmount(),
                                    expense.getDescription(),
                                    expense.getDate()
                                );
                                count++;
                            }
                        }
                    }
                    callback.onSuccess("Synced " + count + " new expense items from Firebase");
                } catch (Exception e) {
                    Log.e(TAG, "Error syncing expenses from Firebase", e);
                    callback.onError(e.getMessage());
                }
            }
            
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error reading expenses from Firebase", error.toException());
                callback.onError(error.getMessage());
            }
        });
    }
    
    // ============================================================================
    // SYNC CATEGORIES
    // ============================================================================
    
    /**
     * Sync categories to Firebase
     */
    public void syncCategoriesToFirebase(int userId, SyncCallback callback) {
        try {
            ArrayList<LoaichitieuModel> categories = dbHelper.getLoaiChiTieuById(userId);
            DatabaseReference categoriesRef = databaseRef.child("users").child(String.valueOf(userId)).child("categories");
            
            Map<String, Object> categoryMap = new HashMap<>();
            for (LoaichitieuModel category : categories) {
                Map<String, Object> itemMap = new HashMap<>();
                itemMap.put("id", category.getId());
                itemMap.put("userId", category.getUserID());
                itemMap.put("name", category.getTenloaichitieu());
                itemMap.put("description", category.getMotaloaichitieu());
                categoryMap.put(String.valueOf(category.getId()), itemMap);
            }
            
            categoriesRef.setValue(categoryMap)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "Categories synced successfully to Firebase: " + categories.size());
                            callback.onSuccess("Synced " + categories.size() + " categories");
                        } else {
                            Log.e(TAG, "Failed to sync categories", task.getException());
                            callback.onError(task.getException().getMessage());
                        }
                    }
                });
        } catch (Exception e) {
            Log.e(TAG, "Error syncing categories", e);
            callback.onError(e.getMessage());
        }
    }
    
    /**
     * Sync categories from Firebase to local
     */
    public void syncCategoriesFromFirebase(int userId, SyncCallback callback) {
        DatabaseReference categoriesRef = databaseRef.child("users").child(String.valueOf(userId)).child("categories");
        
        categoriesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                try {
                    int count = 0;
                    for (DataSnapshot itemSnapshot : snapshot.getChildren()) {
                        LoaichitieuModel category = itemSnapshot.getValue(LoaichitieuModel.class);
                        if (category != null) {
                            LoaichitieuModel existing = dbHelper.getLoaiChiTieuByIdAndUser(category.getId(), userId);
                            if (existing == null) {
                                dbHelper.Taoloaichitieu(category);
                                count++;
                            }
                        }
                    }
                    callback.onSuccess("Synced " + count + " new categories from Firebase");
                } catch (Exception e) {
                    Log.e(TAG, "Error syncing categories from Firebase", e);
                    callback.onError(e.getMessage());
                }
            }
            
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error reading categories from Firebase", error.toException());
                callback.onError(error.getMessage());
            }
        });
    }
    
    // ============================================================================
    // SYNC BUDGETS
    // ============================================================================
    
    /**
     * Sync budgets to Firebase
     */
    public void syncBudgetsToFirebase(int userId, SyncCallback callback) {
        try {
            ArrayList<BudgetModel> budgets = dbHelper.getAllBudgets(userId);
            DatabaseReference budgetsRef = databaseRef.child("users").child(String.valueOf(userId)).child("budgets");
            
            Map<String, Object> budgetMap = new HashMap<>();
            for (BudgetModel budget : budgets) {
                Map<String, Object> itemMap = new HashMap<>();
                itemMap.put("id", budget.getId());
                itemMap.put("userId", budget.getUserId());
                itemMap.put("categoryId", budget.getCategoryId());
                itemMap.put("budgetAmount", budget.getBudgetAmount());
                itemMap.put("periodType", budget.getPeriodType());
                itemMap.put("startDate", budget.getStartDate());
                itemMap.put("endDate", budget.getEndDate());
                itemMap.put("isActive", budget.isActive());
                itemMap.put("alertPercentage", budget.getAlertPercentage());
                budgetMap.put(String.valueOf(budget.getId()), itemMap);
            }
            
            budgetsRef.setValue(budgetMap)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "Budgets synced successfully to Firebase: " + budgets.size());
                            callback.onSuccess("Synced " + budgets.size() + " budgets");
                        } else {
                            Log.e(TAG, "Failed to sync budgets", task.getException());
                            callback.onError(task.getException().getMessage());
                        }
                    }
                });
        } catch (Exception e) {
            Log.e(TAG, "Error syncing budgets", e);
            callback.onError(e.getMessage());
        }
    }
    
    /**
     * Sync budgets from Firebase to local
     */
    public void syncBudgetsFromFirebase(int userId, SyncCallback callback) {
        DatabaseReference budgetsRef = databaseRef.child("users").child(String.valueOf(userId)).child("budgets");
        
        budgetsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                try {
                    int count = 0;
                    for (DataSnapshot itemSnapshot : snapshot.getChildren()) {
                        BudgetModel budget = itemSnapshot.getValue(BudgetModel.class);
                        if (budget != null) {
                            BudgetModel existing = dbHelper.getBudgetById(budget.getId(), userId);
                            if (existing == null) {
                                dbHelper.insertBudget(budget);
                                count++;
                            }
                        }
                    }
                    callback.onSuccess("Synced " + count + " new budgets from Firebase");
                } catch (Exception e) {
                    Log.e(TAG, "Error syncing budgets from Firebase", e);
                    callback.onError(e.getMessage());
                }
            }
            
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error reading budgets from Firebase", error.toException());
                callback.onError(error.getMessage());
            }
        });
    }
    
    // ============================================================================
    // FULL SYNC
    // ============================================================================
    
    /**
     * Full sync: Upload all local data to Firebase
     */
    public void fullSyncToFirebase(int userId, FullSyncCallback callback) {
        final SyncResult result = new SyncResult();
        
        // Sync user
        syncUserToFirebase(userId, new SyncCallback() {
            @Override
            public void onSuccess(String message) {
                result.successCount++;
                Log.d(TAG, message);
                checkFullSyncComplete(result, userId, callback);
            }
            
            @Override
            public void onError(String error) {
                result.errorCount++;
                Log.e(TAG, "User sync error: " + error);
                checkFullSyncComplete(result, userId, callback);
            }
        });
        
        // Sync expenses
        syncExpensesToFirebase(userId, new SyncCallback() {
            @Override
            public void onSuccess(String message) {
                result.successCount++;
                Log.d(TAG, message);
                checkFullSyncComplete(result, userId, callback);
            }
            
            @Override
            public void onError(String error) {
                result.errorCount++;
                Log.e(TAG, "Expenses sync error: " + error);
                checkFullSyncComplete(result, userId, callback);
            }
        });
        
        // Sync categories
        syncCategoriesToFirebase(userId, new SyncCallback() {
            @Override
            public void onSuccess(String message) {
                result.successCount++;
                Log.d(TAG, message);
                checkFullSyncComplete(result, userId, callback);
            }
            
            @Override
            public void onError(String error) {
                result.errorCount++;
                Log.e(TAG, "Categories sync error: " + error);
                checkFullSyncComplete(result, userId, callback);
            }
        });
        
        // Sync budgets
        syncBudgetsToFirebase(userId, new SyncCallback() {
            @Override
            public void onSuccess(String message) {
                result.successCount++;
                Log.d(TAG, message);
                checkFullSyncComplete(result, userId, callback);
            }
            
            @Override
            public void onError(String error) {
                result.errorCount++;
                Log.e(TAG, "Budgets sync error: " + error);
                checkFullSyncComplete(result, userId, callback);
            }
        });
    }
    
    /**
     * Full sync: Download all data from Firebase to local
     */
    public void fullSyncFromFirebase(int userId, FullSyncCallback callback) {
        final SyncResult result = new SyncResult();
        
        // Sync user
        syncUserFromFirebase(userId, new SyncCallback() {
            @Override
            public void onSuccess(String message) {
                result.successCount++;
                Log.d(TAG, message);
                checkFullSyncComplete(result, userId, callback);
            }
            
            @Override
            public void onError(String error) {
                result.errorCount++;
                Log.e(TAG, "User sync error: " + error);
                checkFullSyncComplete(result, userId, callback);
            }
        });
        
        // Sync expenses
        syncExpensesFromFirebase(userId, new SyncCallback() {
            @Override
            public void onSuccess(String message) {
                result.successCount++;
                Log.d(TAG, message);
                checkFullSyncComplete(result, userId, callback);
            }
            
            @Override
            public void onError(String error) {
                result.errorCount++;
                Log.e(TAG, "Expenses sync error: " + error);
                checkFullSyncComplete(result, userId, callback);
            }
        });
        
        // Sync categories
        syncCategoriesFromFirebase(userId, new SyncCallback() {
            @Override
            public void onSuccess(String message) {
                result.successCount++;
                Log.d(TAG, message);
                checkFullSyncComplete(result, userId, callback);
            }
            
            @Override
            public void onError(String error) {
                result.errorCount++;
                Log.e(TAG, "Categories sync error: " + error);
                checkFullSyncComplete(result, userId, callback);
            }
        });
        
        // Sync budgets
        syncBudgetsFromFirebase(userId, new SyncCallback() {
            @Override
            public void onSuccess(String message) {
                result.successCount++;
                Log.d(TAG, message);
                checkFullSyncComplete(result, userId, callback);
            }
            
            @Override
            public void onError(String error) {
                result.errorCount++;
                Log.e(TAG, "Budgets sync error: " + error);
                checkFullSyncComplete(result, userId, callback);
            }
        });
    }
    
    private void checkFullSyncComplete(SyncResult result, int userId, FullSyncCallback callback) {
        result.totalCount++;
        if (result.totalCount >= 4) { // 4 operations: user, expenses, categories, budgets
            if (callback != null) {
                callback.onComplete(result);
            }
        }
    }
    
    // ============================================================================
    // CALLBACKS AND HELPERS
    // ============================================================================
    
    public interface SyncCallback {
        void onSuccess(String message);
        void onError(String error);
    }
    
    public interface FullSyncCallback {
        void onComplete(SyncResult result);
    }
    
    public static class SyncResult {
        public int successCount = 0;
        public int errorCount = 0;
        public int totalCount = 0;
        
        public boolean isSuccessful() {
            return errorCount == 0;
        }
        
        public String getSummary() {
            return String.format(Locale.getDefault(), "Success: %d, Errors: %d", successCount, errorCount);
        }
    }
}

