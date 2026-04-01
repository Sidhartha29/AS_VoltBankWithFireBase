# SecureBank - Mobile Banking Application

SecureBank is a robust and secure Android application designed for modern digital banking. It features a sleek user interface, real-time transaction tracking, and high-priority security measures for protecting user data.

## 🚀 Features

### 1. Secure Authentication
*   **Two-Step Login**: Users log in by first verifying their username and then entering their 6-digit UPI PIN.
*   **Encrypted Storage**: UPI PINs are hashed using **SHA-256** before being stored in the Firebase Realtime Database.
*   **Comprehensive Registration**: Collects user details including Name, Mobile Number, Email, Bank Selection, and a secure PIN.

### 2. Digital Wallet & Dashboard
*   **Privacy-First Card View**: A premium gradient card (Electric Love & Crimson Red theme) that masks the card number and balance by default.
*   **Toggle Visibility**: A secure lock icon allows users to toggle the visibility of sensitive financial information.
*   **Dynamic Balance**: Real-time balance updates synced with Firebase.

### 3. Payment Suite
*   **Pay to Contact**: Seamlessly send money using a 10-digit mobile number.
*   **UPI Transfer**: Transfer funds using a UPI Username/ID.
*   **Bank Transfer**: Send money using Account Number (12-digit) and IFSC Code (3 Alpha + 8 Numeric).

### 4. Transaction Tracking
*   **Persistent History**: Every transaction is logged to Firebase and persists across logins.
*   **Real-time Feed**: Dashboard features a `RecyclerView` that updates instantly upon payment.
*   **Detailed Insights**: Click on any transaction to see unique IDs, descriptions, and timestamps.

### 5. Smart Notifications
*   **Debit Alerts**: Persistent, non-dismissible notifications for every transaction.
*   **Acknowledge System**: Notifications remain active until the user taps the "Acknowledge" action button.
*   **Delayed Reminders**: If an alert isn't acknowledged within 2 minutes, a follow-up reminder is automatically triggered.

## 🛡️ Data Validations
*   **Email**: Verified using standard regex (`^[^\s@]+@[^\s@]+\.[^\s@]+$`).
*   **Mobile Number**: Strictly enforced 10-digit format.
*   **Account Number**: Strictly enforced 12-digit format.
*   **IFSC Code**: Validated for 3 Alpha characters followed by 8 Numeric digits (e.g., `SBI12345678`).
*   **UPI PIN**: Must be exactly 6 digits.

## 🎨 Theme
The application uses a custom **Electric Love** (#B026FF) and **Crimson Red** (#DC143C) color palette for a modern and energetic financial experience.

## 🛠️ Tech Stack
*   **Language**: Java
*   **UI Architecture**: Material Design 3, ViewBinding
*   **Navigation**: Android Navigation Component (NavGraph)
*   **Database**: Firebase Realtime Database
*   **Concurrency**: Handler/Looper for scheduled tasks

## ⚙️ Setup & Installation
1.  Clone the repository.
2.  Add your `google-services.json` file to the `app/` directory.
3.  Ensure your Firebase Realtime Database rules allow read/write access:
    ```json
    {
      "rules": {
        ".read": true,
        ".write": true
      }
    }
    ```
4.  Build and run the app on an Android device (API 23+).

---
*Developed as a secure banking prototype.*
