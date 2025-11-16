package com.example.androiddashboard;

import android.app.Application;
import com.google.firebase.database.FirebaseDatabase;

public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Habilitar persistencia offline de Firebase aquí
        FirebaseDatabase.getInstance().setPersistenceEnabled(true);
    }
}


