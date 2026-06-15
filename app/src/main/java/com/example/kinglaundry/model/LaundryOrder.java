package com.example.kinglaundry.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;

/**
 * Model class representing a Laundry Order.
 * Integrated with Room for local storage and Gson for API communication.
 */
@Entity(tableName = "laundry_orders")
public class LaundryOrder {
    /** Unique identifier for the order */
    @PrimaryKey(autoGenerate = true)
    @SerializedName("id")
    public int id;
    
    /** Name of the customer who placed the order */
    @SerializedName("customer_name")
    public String customerName;
    
    /** Contact number of the customer */
    @SerializedName("phone_number")
    public String phoneNumber;
    
    /** Weight of the laundry in kg */
    @SerializedName("weight")
    public double weight;
    
    /** Total cost of the order */
    @SerializedName("total_price")
    public double totalPrice;
    
    /** Current process status (e.g., Diterima, Dicuci, Selesai) */
    @SerializedName("status")
    public String status;
    
    /** Date when the order was received */
    @SerializedName("entry_date")
    public String entryDate;
    
    /** Estimated completion date */
    @SerializedName("estimated_date")
    public String estimatedDate;
    
    /** Payment status: true if paid, false if unpaid */
    @SerializedName("is_paid")
    public boolean isPaid;

    public LaundryOrder(String customerName, String phoneNumber, double weight, double totalPrice, String status, String entryDate, String estimatedDate) {
        this.customerName = customerName;
        this.phoneNumber = phoneNumber;
        this.weight = weight;
        this.totalPrice = totalPrice;
        this.status = status;
        this.entryDate = entryDate;
        this.estimatedDate = estimatedDate;
        this.isPaid = false;
    }
}
