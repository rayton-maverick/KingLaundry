package com.example.kinglaundry.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kinglaundry.R;
import com.example.kinglaundry.model.AppConfig;
import com.example.kinglaundry.model.LaundryOrder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter class for the RecyclerView to display laundry orders.
 * Handles data binding, filtering, and applying personalization settings.
 */
public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    /** Callback interface for handling clicks on order items */
    public interface OnOrderClickListener {
        void onEdit(LaundryOrder order);
        void onDelete(LaundryOrder order);
        void onStatusChange(LaundryOrder order);
        void onWhatsApp(LaundryOrder order);
        void onPaymentStatusChange(LaundryOrder order);
    }

    private List<LaundryOrder> orders;       // Currently displayed filtered list
    private List<LaundryOrder> ordersFull;   // Original unfiltered list
    private OnOrderClickListener listener;
    private AppConfig config;                // User personalization settings

    public OrderAdapter(List<LaundryOrder> orders, OnOrderClickListener listener) {
        this.orders = orders != null ? orders : new ArrayList<>();
        this.ordersFull = new ArrayList<>(this.orders);
        this.listener = listener;
    }

    /**
     * Applies the personalization configuration to the adapter.
     * Triggers a UI refresh to reflect theme or font changes.
     */
    public void setConfig(AppConfig config) {
        this.config = config;
        notifyDataSetChanged();
    }

    /**
     * Updates the main list of orders and refreshes the full list reference.
     */
    public void setOrders(List<LaundryOrder> orders) {
        this.orders = orders != null ? orders : new ArrayList<>();
        this.ordersFull = new ArrayList<>(this.orders);
        notifyDataSetChanged();
    }

    /**
     * Filters the order list based on search query, process status, and payment status.
     * @param text Search query for name or phone
     * @param statusFilter Process status (e.g., "Dicuci", "Selesai", or "Semua")
     * @param paymentFilter Payment status (e.g., "Lunas", "Belum Lunas", or "Semua")
     */
    public void filter(String text, String statusFilter, String paymentFilter) {
        List<LaundryOrder> filteredList = new ArrayList<>();
        String query = (text == null) ? "" : text.toLowerCase().trim();
        
        if (ordersFull == null) return;

        for (LaundryOrder item : ordersFull) {
            if (item == null) continue;
            String name = (item.customerName == null) ? "" : item.customerName.toLowerCase();
            String phone = (item.phoneNumber == null) ? "" : item.phoneNumber;
            String status = (item.status == null) ? "" : item.status;

            boolean matchesQuery = name.contains(query) || phone.contains(query);
            
            boolean matchesStatus = (statusFilter == null || statusFilter.equals("Semua")) || 
                                  status.equals(statusFilter);
            
            boolean matchesPayment = (paymentFilter == null || paymentFilter.equals("Semua")) ||
                                   (paymentFilter.equals("Lunas") && item.isPaid) ||
                                   (paymentFilter.equals("Belum Lunas") && !item.isPaid);
            
            if (matchesQuery && matchesStatus && matchesPayment) {
                filteredList.add(item);
            }
        }
        this.orders = filteredList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        LaundryOrder order = orders.get(position);
        holder.tvCustomerName.setText(order.customerName);
        holder.tvStatus.setText(order.status);
        holder.tvPaymentStatus.setText(order.isPaid ? "Lunas" : "Belum Lunas");
        holder.tvWeight.setText(String.format(Locale.getDefault(), "Berat: %.1f kg", order.weight));
        holder.tvPrice.setText(String.format(Locale.getDefault(), "Rp %,.0f", order.totalPrice));
        holder.tvEstimated.setText(String.format("Estimasi Selesai: %s", order.estimatedDate));

        if (config != null) {
            holder.itemView.findViewById(R.id.main_card_content).setBackgroundColor(config.cardBackgroundColor);
            holder.tvCustomerName.setTextColor(config.cardTextColor);
            holder.tvWeight.setTextColor(config.cardTextColor);
            holder.tvEstimated.setTextColor(config.cardTextColor);
            holder.tvPrice.setTextColor(config.cardTextColor);

            holder.tvCustomerName.setTextSize(18 * config.fontSizeMultiplier);
            holder.tvWeight.setTextSize(14 * config.fontSizeMultiplier);
            holder.tvPrice.setTextSize(14 * config.fontSizeMultiplier);

            holder.tvEstimated.setVisibility(config.showEstimatedDate ? View.VISIBLE : View.GONE);
        }

        if ("Diterima".equals(order.status)) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
        } else if ("Dicuci".equals(order.status)) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_washing);
        } else {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_finished);
        }

        if (order.isPaid) {
            holder.tvPaymentStatus.setBackgroundResource(R.drawable.bg_status_finished);
        } else {
            holder.tvPaymentStatus.setBackgroundResource(R.drawable.bg_status_unpaid);
        }

        holder.btnMenu.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(v.getContext(), holder.btnMenu);
            popup.getMenu().add("Ubah Status Proses");
            popup.getMenu().add("Ubah Status Bayar");
            popup.getMenu().add("Kirim WhatsApp");
            popup.getMenu().add("Edit");
            popup.getMenu().add("Hapus");
            
            popup.setOnMenuItemClickListener(item -> {
                if (item.getTitle().equals("Edit")) {
                    listener.onEdit(order);
                } else if (item.getTitle().equals("Hapus")) {
                    listener.onDelete(order);
                } else if (item.getTitle().equals("Ubah Status Proses")) {
                    listener.onStatusChange(order);
                } else if (item.getTitle().equals("Ubah Status Bayar")) {
                    listener.onPaymentStatusChange(order);
                } else if (item.getTitle().equals("Kirim WhatsApp")) {
                    listener.onWhatsApp(order);
                }
                return true;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvCustomerName, tvStatus, tvPaymentStatus, tvWeight, tvPrice, tvEstimated;
        ImageButton btnMenu;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvPaymentStatus = itemView.findViewById(R.id.tvPaymentStatus);
            tvWeight = itemView.findViewById(R.id.tvWeight);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvEstimated = itemView.findViewById(R.id.tvEstimated);
            btnMenu = itemView.findViewById(R.id.btnMenu);
        }
    }
}
