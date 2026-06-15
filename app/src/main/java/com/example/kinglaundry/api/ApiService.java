package com.example.kinglaundry.api;

import com.example.kinglaundry.model.LaundryOrder;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {

    @FormUrlEncoded
    @POST("login.php")
    Call<ApiResponse<Void>> login(
            @Field("username") String username,
            @Field("password") String password
    );

    @FormUrlEncoded
    @POST("register.php")
    Call<ApiResponse<Void>> register(
            @Field("username") String username,
            @Field("password") String password,
            @Field("full_name") String fullName
    );

    @GET("orders.php?action=list")
    Call<ApiResponse<List<LaundryOrder>>> getOrders();

    @FormUrlEncoded
    @POST("orders.php?action=add")
    Call<ApiResponse<Void>> addOrder(
            @Field("customer_name") String name,
            @Field("phone_number") String phone,
            @Field("weight") double weight,
            @Field("total_price") double total,
            @Field("status") String status,
            @Field("entry_date") String entry,
            @Field("estimated_date") String estimated
    );

    @FormUrlEncoded
    @POST("orders.php?action=update")
    Call<ApiResponse<Void>> updateOrder(
            @Field("id") int id,
            @Field("customer_name") String name,
            @Field("phone_number") String phone,
            @Field("weight") double weight,
            @Field("total_price") double total,
            @Field("status") String status
    );

    @FormUrlEncoded
    @POST("orders.php?action=update")
    Call<ApiResponse<Void>> updateOrderStatus(
            @Field("id") int id,
            @Field("status") String status
    );

    @FormUrlEncoded
    @POST("orders.php?action=update")
    Call<ApiResponse<Void>> updatePaymentStatus(
            @Field("id") int id,
            @Field("is_paid") String isPaid
    );

    @FormUrlEncoded
    @POST("orders.php?action=delete")
    Call<ApiResponse<Void>> deleteOrder(
            @Field("id") int id
    );
}
