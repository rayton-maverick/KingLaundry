package com.example.kinglaundry.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.kinglaundry.model.AppConfig;
import com.example.kinglaundry.model.LaundryOrder;
import com.example.kinglaundry.model.User;

@Database(entities = {LaundryOrder.class, AppConfig.class, User.class}, version = 5)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract LaundryDao laundryDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "king_laundry_db")
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build();
        }
        return instance;
    }
}
