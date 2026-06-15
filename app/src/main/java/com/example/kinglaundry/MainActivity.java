package com.example.kinglaundry;

import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kinglaundry.adapter.OrderAdapter;
import com.example.kinglaundry.api.ApiClient;
import com.example.kinglaundry.api.ApiResponse;
import com.example.kinglaundry.api.ApiService;
import com.example.kinglaundry.database.AppDatabase;
import com.example.kinglaundry.model.AppConfig;
import com.example.kinglaundry.model.LaundryOrder;
import com.example.kinglaundry.util.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Main Activity of the King Laundry app.
 * Displays the list of laundry orders and handles primary navigation, 
 * filtering, and personalization settings.
 */
public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private RecyclerView rvOrders;
    private OrderAdapter adapter;
    private List<LaundryOrder> orderList = new ArrayList<>();
    private TextView tvTotalCount, tvActiveCount, tvUnpaidCount;
    private String currentStatusFilter = "Semua";
    private String currentPaymentFilter = "Semua";
    private String currentQuery = "";
    private SessionManager sessionManager;
    private DrawerLayout drawerLayout;
    private AppConfig appConfig;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Load configuration from database before setting up UI
        appConfig = AppDatabase.getInstance(this).laundryDao().getConfig();
        if (appConfig == null) {
            appConfig = new AppConfig();
            AppDatabase.getInstance(this).laundryDao().saveConfig(appConfig);
        }
        
        applyAppTheme(); // Apply saved Light/Dark theme
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setupToolbar();
        setupNavigation();
        setupRecyclerView();
        setupSearchAndFilters();

        findViewById(R.id.fabAdd).setOnClickListener(v -> 
            startActivity(new Intent(MainActivity.this, AddOrderActivity.class)));
            
        setupOnBackPressed();
    }

    /** Sets up the top toolbar with the saved brand color */
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setBackgroundDrawable(new ColorDrawable(appConfig.primaryBrandColor));
        }
        
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setBackgroundTintList(android.content.res.ColorStateList.valueOf(appConfig.primaryBrandColor));
    }

    /** Sets up the side navigation drawer */
    private void setupNavigation() {
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        View headerView = navigationView.getHeaderView(0);
        TextView tvUserFullName = headerView.findViewById(R.id.tvUserFullName);
        tvUserFullName.setText(sessionManager.getFullName());

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, 
                (Toolbar) findViewById(R.id.toolbar),
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
    }

    /** Initializes the RecyclerView and its adapter with personalization settings */
    private void setupRecyclerView() {
        rvOrders = findViewById(R.id.rvOrders);
        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvActiveCount = findViewById(R.id.tvActiveCount);
        tvUnpaidCount = findViewById(R.id.tvUnpaidCount);

        adapter = new OrderAdapter(orderList, new OrderAdapter.OnOrderClickListener() {
            @Override
            public void onEdit(LaundryOrder order) {
                Intent intent = new Intent(MainActivity.this, AddOrderActivity.class);
                intent.putExtra("ORDER_ID", order.id);
                startActivity(intent);
            }

            @Override
            public void onDelete(LaundryOrder order) {
                showDeleteConfirmation(order);
            }

            @Override
            public void onStatusChange(LaundryOrder order) {
                showStatusChangeDialog(order);
            }

            @Override
            public void onWhatsApp(LaundryOrder order) {
                sendWhatsAppMessage(order);
            }

            @Override
            public void onPaymentStatusChange(LaundryOrder order) {
                showPaymentChangeDialog(order);
            }
        });
        
        adapter.setConfig(appConfig); // Pass colors and font settings to adapter
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(adapter);
    }

    private void setupSearchAndFilters() {
        SearchView searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                currentQuery = newText;
                adapter.filter(currentQuery, currentStatusFilter, currentPaymentFilter);
                return true;
            }
        });

        findViewById(R.id.btnFilter).setOnClickListener(v -> showFilterDialog());
    }

    /** Applies Light or Dark mode globally */
    private void applyAppTheme() {
        if ("DARK".equals(appConfig.appTheme)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }

    /** Fetches the latest orders from the remote PHP server */
    private void loadOrders() {
        ApiService service = ApiClient.getService();
        service.getOrders().enqueue(new Callback<ApiResponse<List<LaundryOrder>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<LaundryOrder>>> call, Response<ApiResponse<List<LaundryOrder>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    orderList = response.body().data;
                    adapter.setOrders(orderList);
                    adapter.filter(currentQuery, currentStatusFilter, currentPaymentFilter);
                    updateStats();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<LaundryOrder>>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Gagal memuat data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** Updates the statistics dashboard at the top of the screen */
    private void updateStats() {
        tvTotalCount.setText(String.valueOf(orderList.size()));
        int active = 0, unpaid = 0;
        for (LaundryOrder o : orderList) {
            if (!"Selesai".equals(o.status)) active++;
            if (!o.isPaid) unpaid++;
        }
        tvActiveCount.setText(String.valueOf(active));
        tvUnpaidCount.setText(String.valueOf(unpaid));
    }

    /** Shows the configuration dialog for personalization */
    private void showSettingsDialog() {
        View settingsView = LayoutInflater.from(this).inflate(R.layout.dialog_settings, null);
        RadioGroup rgTheme = settingsView.findViewById(R.id.rgTheme);
        RadioGroup rgFontSize = settingsView.findViewById(R.id.rgFontSize);
        CheckBox cbShowEstimated = settingsView.findViewById(R.id.cbShowEstimated);

        // Pre-fill dialog with current settings
        if ("DARK".equals(appConfig.appTheme)) rgTheme.check(R.id.rbThemeDark);
        else rgTheme.check(R.id.rbThemeLight);

        if (appConfig.fontSizeMultiplier < 1.0f) rgFontSize.check(R.id.rbSmall);
        else if (appConfig.fontSizeMultiplier > 1.0f) rgFontSize.check(R.id.rbLarge);
        else rgFontSize.check(R.id.rbNormal);

        cbShowEstimated.setChecked(appConfig.showEstimatedDate);

        // Setup color pickers
        settingsView.findViewById(R.id.btnCardBg).setOnClickListener(v -> 
            showColorPickerDialog("Pilih Warna Background", color -> appConfig.cardBackgroundColor = color));
        settingsView.findViewById(R.id.btnCardText).setOnClickListener(v -> 
            showColorPickerDialog("Pilih Warna Teks", color -> appConfig.cardTextColor = color));

        // Setup brand color presets
        settingsView.findViewById(R.id.colorBlue).setOnClickListener(v -> appConfig.primaryBrandColor = 0xFF2196F3);
        settingsView.findViewById(R.id.colorGreen).setOnClickListener(v -> appConfig.primaryBrandColor = 0xFF4CAF50);
        settingsView.findViewById(R.id.colorPurple).setOnClickListener(v -> appConfig.primaryBrandColor = 0xFF9C27B0);
        settingsView.findViewById(R.id.colorOrange).setOnClickListener(v -> appConfig.primaryBrandColor = 0xFFFF9800);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Pengaturan")
                .setView(settingsView)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    // Save theme choice
                    int themeId = rgTheme.getCheckedRadioButtonId();
                    appConfig.appTheme = (themeId == R.id.rbThemeDark) ? "DARK" : "LIGHT";

                    // Save font choice
                    int fontSizeId = rgFontSize.getCheckedRadioButtonId();
                    if (fontSizeId == R.id.rbSmall) appConfig.fontSizeMultiplier = 0.8f;
                    else if (fontSizeId == R.id.rbLarge) appConfig.fontSizeMultiplier = 1.2f;
                    else appConfig.fontSizeMultiplier = 1.0f;

                    appConfig.showEstimatedDate = cbShowEstimated.isChecked();

                    // Persist to local database and restart activity to apply
                    AppDatabase.getInstance(this).laundryDao().saveConfig(appConfig);
                    recreate();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private interface ColorSelectListener {
        void onColorSelected(int color);
    }

    /** Shows a selection dialog for various colors */
    private void showColorPickerDialog(String title, ColorSelectListener listener) {
        int[] colors = {
                0xFFFFFFFF, 0xFF000000, 0xFF2196F3, 0xFF4CAF50,
                0xFF9C27B0, 0xFFFF9800, 0xFFF44336, 0xFF9E9E9E,
                0xFF607D8B, 0xFF795548, 0xFFE91E63, 0xFF00BCD4
        };
        String[] colorNames = {
                "Putih", "Hitam", "Biru", "Hijau",
                "Ungu", "Oranye", "Merah", "Abu-abu",
                "Blue Gray", "Cokelat", "Pink", "Cyan"
        };

        new MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setItems(colorNames, (dialog, which) -> listener.onColorSelected(colors[which]))
                .show();
    }

    // --- Helper Methods for Dialogs and API Calls ---

    private void showDeleteConfirmation(LaundryOrder order) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Order")
                .setMessage("Apakah Anda yakin ingin menghapus order ini?")
                .setPositiveButton("Ya", (dialog, which) -> deleteOrder(order))
                .setNegativeButton("Tidak", null)
                .show();
    }

    private void showStatusChangeDialog(LaundryOrder order) {
        String[] options = {"Diterima", "Dicuci", "Selesai"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Ubah Status Proses")
                .setItems(options, (dialog, which) -> updateStatus(order, options[which]))
                .show();
    }

    private void showPaymentChangeDialog(LaundryOrder order) {
        String[] options = {"Belum Lunas", "Lunas"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Ubah Status Bayar")
                .setItems(options, (dialog, which) -> updatePayment(order, which == 1))
                .show();
    }

    private void showFilterDialog() {
        View filterView = LayoutInflater.from(this).inflate(R.layout.dialog_filter, null);
        RadioGroup rgStatus = filterView.findViewById(R.id.rgStatus);
        RadioGroup rgPayment = filterView.findViewById(R.id.rgPayment);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Filter Pesanan")
                .setView(filterView)
                .setPositiveButton("Terapkan", (dialog, which) -> {
                    int statusId = rgStatus.getCheckedRadioButtonId();
                    if (statusId == R.id.rbStatusDiterima) currentStatusFilter = "Diterima";
                    else if (statusId == R.id.rbStatusDicuci) currentStatusFilter = "Dicuci";
                    else if (statusId == R.id.rbStatusSelesai) currentStatusFilter = "Selesai";
                    else currentStatusFilter = "Semua";

                    int paymentId = rgPayment.getCheckedRadioButtonId();
                    if (paymentId == R.id.rbPayLunas) currentPaymentFilter = "Lunas";
                    else if (paymentId == R.id.rbPayBelum) currentPaymentFilter = "Belum Lunas";
                    else currentPaymentFilter = "Semua";

                    adapter.filter(currentQuery, currentStatusFilter, currentPaymentFilter);
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    /** Opens WhatsApp with a pre-filled message for the customer */
    private void sendWhatsAppMessage(LaundryOrder order) {
        try {
            String message = "Halo Kak " + order.customerName + ",\n\n" +
                    "Kami dari King Laundry ingin menginformasikan bahwa pesanan laundry Anda dengan status: *" + order.status + "*.\n" +
                    "Total Biaya: *Rp " + String.format("%,.0f", order.totalPrice) + "*\n\n" +
                    "Terima kasih telah mempercayai layanan kami!";
            String phone = order.phoneNumber;
            if (phone.startsWith("0")) phone = "62" + phone.substring(1);
            else if (!phone.startsWith("62")) phone = "62" + phone;

            Intent intent = new Intent(Intent.ACTION_VIEW);
            String url = "https://api.whatsapp.com/send?phone=" + phone + "&text=" + URLEncoder.encode(message, "UTF-8");
            intent.setPackage("com.whatsapp");
            intent.setData(Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "WhatsApp tidak terpasang", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteOrder(LaundryOrder order) {
        ApiClient.getService().deleteOrder(order.id).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                loadOrders();
                Toast.makeText(MainActivity.this, "Order dihapus", Toast.LENGTH_SHORT).show();
            }
            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {}
        });
    }

    private void updateStatus(LaundryOrder order, String status) {
        ApiClient.getService().updateOrderStatus(order.id, status).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) { loadOrders(); }
            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {}
        });
    }

    private void updatePayment(LaundryOrder order, boolean isPaid) {
        ApiClient.getService().updatePaymentStatus(order.id, String.valueOf(isPaid)).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) { loadOrders(); }
            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {}
        });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_logout) {
            sessionManager.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        } else if (id == R.id.nav_settings) {
            showSettingsDialog();
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void setupOnBackPressed() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                    setEnabled(true);
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrders();
    }
}
