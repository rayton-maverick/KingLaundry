package com.example.kinglaundry;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kinglaundry.api.ApiClient;
import com.example.kinglaundry.api.ApiResponse;
import com.example.kinglaundry.model.LaundryOrder;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddOrderActivity extends AppCompatActivity {

    private EditText etName, etPhone, etWeight, etPricePerKg;
    private int orderId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_order);

        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etWeight = findViewById(R.id.etWeight);
        etPricePerKg = findViewById(R.id.etPricePerKg);
        Button btnSave = findViewById(R.id.btnSave);

        orderId = getIntent().getIntExtra("ORDER_ID", -1);
        if (orderId != -1) {
            loadExistingOrder();
            btnSave.setText("Update Order");
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Edit Order");
            }
        }

        btnSave.setOnClickListener(v -> saveOrder());
    }

    private void loadExistingOrder() {
        ApiClient.getService().getOrders().enqueue(new Callback<ApiResponse<List<LaundryOrder>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<LaundryOrder>>> call, Response<ApiResponse<List<LaundryOrder>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (LaundryOrder order : response.body().data) {
                        if (order.id == orderId) {
                            etName.setText(order.customerName);
                            etPhone.setText(order.phoneNumber);
                            etWeight.setText(String.valueOf(order.weight));
                            etPricePerKg.setText(String.valueOf((int)(order.totalPrice / order.weight)));
                            break;
                        }
                    }
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<List<LaundryOrder>>> call, Throwable t) {}
        });
    }

    private void saveOrder() {
        String name = etName.getText().toString();
        String phone = etPhone.getText().toString();
        String weightStr = etWeight.getText().toString();
        String priceStr = etPricePerKg.getText().toString();

        if (name.isEmpty() || phone.isEmpty() || weightStr.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Harap isi semua data", Toast.LENGTH_SHORT).show();
            return;
        }

        double weight = Double.parseDouble(weightStr);
        double pricePerKg = Double.parseDouble(priceStr);
        double total = weight * pricePerKg;

        if (orderId == -1) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            String entryDate = sdf.format(new Date());
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, 3);
            String estimatedDate = sdf.format(cal.getTime());

            ApiClient.getService().addOrder(name, phone, weight, total, "Diterima", entryDate, estimatedDate)
                    .enqueue(new Callback<ApiResponse<Void>>() {
                @Override
                public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                    Toast.makeText(AddOrderActivity.this, "Order disimpan", Toast.LENGTH_SHORT).show();
                    finish();
                }
                @Override
                public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                    Toast.makeText(AddOrderActivity.this, "Gagal simpan: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            ApiClient.getService().updateOrder(orderId, name, phone, weight, total, "Diterima")
                    .enqueue(new Callback<ApiResponse<Void>>() {
                @Override
                public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                    Toast.makeText(AddOrderActivity.this, "Order diperbarui", Toast.LENGTH_SHORT).show();
                    finish();
                }
                @Override
                public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                    Toast.makeText(AddOrderActivity.this, "Gagal update: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
