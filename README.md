# 🧺 King Laundry - Smart Laundry Management System

A professional, full-stack laundry management solution designed for efficiency and ease of use. This system features an Android application for laundry owners to manage orders and a PHP/MySQL backend for secure data synchronization.

---

## ✨ Key Features

### 🛠️ Order Management (CRUD)
- **Create, Read, Update, and Delete** laundry orders seamlessly.
- Track customer names, phone numbers, laundry weight, and total price.
- Manage process status: **Diterima (Received)**, **Dicuci (Washing)**, and **Selesai (Finished)**.
- Toggle payment status: **Lunas (Paid)** or **Belum Lunas (Unpaid)**.

### 🎨 Advanced Personalization
- **Theme Support**: Switch between **Light Mode** and **Dark Mode**.
- **Brand Customization**: Personalize the app with different primary brand colors.
- **Card Customization**: Change the background and text color of order cards for a unique look.
- **Font Scaling**: Adjust text size (Small, Normal, Large) for better readability.

### 📱 Smart Communication
- **One-Tap WhatsApp**: Automatically generate and send status updates to customers via WhatsApp without saving their numbers.

### 📊 Dashboard Statistics
- Real-time statistics showing Total Orders, Active Processes, and Unpaid Balances.

---

## 🚀 Tech Stack

### Frontend (Android)
- **Language**: Java
- **Networking**: Retrofit 2 & OkHttp
- **JSON Parsing**: GSON
- **Local Database**: Room Persistence Library (for local settings)
- **Image Loading**: Glide
- **Architecture**: Material Design 3

### Backend (API)
- **Language**: PHP (Native)
- **Database**: MySQL
- **Data Format**: JSON

---

## 🛠️ Installation & Setup

### 1. Backend Setup
1. Move the `backend` folder to your local server directory (e.g., `htdocs` for XAMPP).
2. Create a database named `king_laundry` in phpMyAdmin.
3. Import the provided SQL schema (if available) or create the `orders` and `users` tables.
4. Update `db_config.php` with your database credentials.

### 2. Android Setup
1. Open the project in **Android Studio**.
2. Navigate to `com.example.kinglaundry.api.ApiClient`.
3. Update the `BASE_URL`:
   - For **Emulator**: Use `http://10.0.2.2/kinglaundry/`
   - For **Physical Device**: Use `http://[YOUR_PC_IP_ADDRESS]/kinglaundry/`
4. Sync Gradle and run the application.

---

## 📁 Project Structure

```text
KingLaundry/
├── app/                # Android Source Code (Java)
│   ├── src/main/java/  # Logic & Models
│   └── src/main/res/   # UI Layouts & Resources
├── backend/            # PHP API Scripts
│   ├── db_config.php   # Database connection
│   ├── orders.php      # Order management API
│   └── login.php       # Authentication API
└── README.md           # Project Documentation
```

---

## 👤 Author
**PDIT**

*Developed as part of a Mobile Programming.*
