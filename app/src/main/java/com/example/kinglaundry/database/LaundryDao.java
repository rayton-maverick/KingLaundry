package com.example.kinglaundry.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.kinglaundry.model.LaundryOrder;
import com.example.kinglaundry.model.AppConfig;
import com.example.kinglaundry.model.User;

import java.util.List;

@Dao
public interface LaundryDao {
    @Query("SELECT * FROM laundry_orders ORDER BY id DESC")
    List<LaundryOrder> getAllOrders();

    @Insert
    void insertOrder(LaundryOrder order);

    @Update
    void updateOrder(LaundryOrder order);

    @Delete
    void deleteOrder(LaundryOrder order);

    @Query("SELECT * FROM laundry_orders WHERE id = :id LIMIT 1")
    LaundryOrder getOrderById(int id);

    @Query("SELECT * FROM app_config WHERE id = 1")
    AppConfig getConfig();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void saveConfig(AppConfig config);

    // User Authentication
    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    User login(String username, String password);

    @Insert
    void register(User user);

    @Query("SELECT COUNT(*) FROM users")
    int getUserCount();
}
