package com.example.kinglaundry.api;

import com.example.kinglaundry.model.User;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ApiResponse<T> {
    @SerializedName("success")
    public boolean success;

    @SerializedName("message")
    public String message;

    @SerializedName("data")
    public T data;

    @SerializedName("user")
    public User user;
}
