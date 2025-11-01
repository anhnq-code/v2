package com.example.expensetracker;

import android.app.Application;

import com.example.expensetracker.utils.LanguageHelper;
import com.example.expensetracker.utils.ThemeHelper;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.FirebaseDatabase;

public class ExpenseTrackerApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this);
        FirebaseDatabase.getInstance().setPersistenceEnabled(true); // Enable offline support
        
        // Apply app themes
        ThemeHelper.applyTheme(this);
        LanguageHelper.applyLanguage(this);
    }
}

