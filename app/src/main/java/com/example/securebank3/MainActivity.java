package com.example.securebank3;

import android.Manifest;
import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.securebank3.databinding.ActivityMainBinding;
import com.example.securebank3.models.Transaction;
import com.example.securebank3.models.User;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private boolean isLocked = true;
    private boolean isCardHidden = true;
    private static final String CHANNEL_ID = "transaction_alerts";
    private static final int NOTIFICATION_PERMISSION_CODE = 123;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private DatabaseReference mDatabase;
    private String username;
    private User currentUser;
    private List<Transaction> transactionList = new ArrayList<>();
    private TransactionAdapter transactionAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        getSupportActionBar().setTitle("VoltBank");

        mDatabase = FirebaseDatabase.getInstance().getReference();
        username = getIntent().getStringExtra("username");

        setupCardLock();
        setupPaymentButtons();
        setupTransactionHistory();
        createNotificationChannel();
        requestNotificationPermission();

        if (username != null) {
            loadUserData();
            loadTransactions();
            
            // Add shortcut to credit 100,000 to siddu2975
            if (username.equals("siddu2975")) {
                mDatabase.child("users").child("siddu2975").child("balance").addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Double currentBalance = snapshot.getValue(Double.class);
                        if (currentBalance != null && currentBalance < 100000) {
                            mDatabase.child("users").child("siddu2975").child("balance").setValue(100000.0);
                            Toast.makeText(MainActivity.this, "VoltBank: ₹1,00,000 Credited!", Toast.LENGTH_LONG).show();
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
            }
        }

        binding.fab.setOnClickListener(v -> showLogoutConfirmation());
        binding.fab.setImageResource(android.R.drawable.ic_lock_power_off);
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_CODE);
            }
        }
    }

    private void setupCardLock() {
        ImageView ivCardLock = findViewById(R.id.iv_card_lock);
        TextView tvCardNumber = findViewById(R.id.tv_card_number);
        TextView tvBalance = findViewById(R.id.tv_balance);

        ivCardLock.setOnClickListener(v -> {
            isCardHidden = !isCardHidden;
            if (isCardHidden) {
                ivCardLock.setImageResource(R.drawable.ic_locked);
                tvCardNumber.setText("**** **** **** ****");
                tvBalance.setText("₹ * * * *");
            } else {
                ivCardLock.setImageResource(R.drawable.ic_unlocked);
                if (currentUser != null) {
                    tvCardNumber.setText(currentUser.cardNumber);
                    tvBalance.setText("₹" + String.format("%.2f", currentUser.balance));
                }
            }
        });

        tvCardNumber.setText("**** **** **** ****");
        tvBalance.setText("₹ * * * *");
    }

    private void setupPaymentButtons() {
        findViewById(R.id.btn_pay_contact).setOnClickListener(v -> showContactPaymentDialog());
        findViewById(R.id.btn_pay_upi).setOnClickListener(v -> showUpiPaymentDialog());
        findViewById(R.id.btn_pay_bank).setOnClickListener(v -> showBankPaymentDialog());
    }

    private void showContactPaymentDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        final EditText etNumber = new EditText(this);
        etNumber.setHint("Enter Mobile Number");
        etNumber.setInputType(InputType.TYPE_CLASS_PHONE);
        layout.addView(etNumber);

        final EditText etAmount = new EditText(this);
        etAmount.setHint("Enter Amount (₹)");
        etAmount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etAmount);

        new AlertDialog.Builder(this)
                .setTitle("Pay to Contact")
                .setView(layout)
                .setPositiveButton("Pay Now", (dialog, which) -> {
                    String number = etNumber.getText().toString().trim();
                    String amount = etAmount.getText().toString().trim();
                    if (number.length() == 10 && !amount.isEmpty()) {
                        promptForPin(number, amount, "Contact Payment");
                    } else if (number.length() != 10) {
                        Toast.makeText(this, "Mobile number must be exactly 10 digits", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Please enter amount", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showUpiPaymentDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.fragment_upi_payment, null);
        EditText etUpiId = view.findViewById(R.id.et_upi_id);
        EditText etAmount = view.findViewById(R.id.et_amount);

        new AlertDialog.Builder(this)
                .setView(view)
                .setPositiveButton("Pay Now", (dialog, which) -> {
                    String upiId = etUpiId.getText().toString().trim();
                    String amount = etAmount.getText().toString().trim();
                    if (!upiId.isEmpty() && !amount.isEmpty()) {
                        promptForPin(upiId, amount, "UPI Payment");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showBankPaymentDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.fragment_bank_payment, null);
        AutoCompleteTextView autoBank = view.findViewById(R.id.auto_bank_name);
        EditText etAcc = view.findViewById(R.id.et_acc_number);
        EditText etIfsc = view.findViewById(R.id.et_ifsc);

        String[] banks = {"SBI", "HDFC", "ICICI", "Axis"};
        autoBank.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, banks));

        new AlertDialog.Builder(this)
                .setView(view)
                .setPositiveButton("Proceed", (dialog, which) -> {
                    String acc = etAcc.getText().toString().trim();
                    String ifsc = etIfsc.getText().toString().trim().toUpperCase();
                    String bankName = autoBank.getText().toString().trim();
                    
                    if (acc.length() != 12) {
                        Toast.makeText(this, "Account number must be 12 digits", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    String ifscPattern = "^[A-Z]{3}[0-9]{8}$";
                    if (!Pattern.matches(ifscPattern, ifsc)) {
                        Toast.makeText(this, "IFSC must be 3 letters followed by 8 numbers", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    promptForPin(acc, "500", "Bank Transfer (" + bankName + ")"); 
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void promptForPin(String receiver, String amount, String type) {
        final EditText etPin = new EditText(this);
        etPin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        etPin.setHint("Enter 6-digit UPI PIN");
        etPin.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Security Check")
                .setMessage("Enter PIN to pay ₹" + amount + " to " + receiver)
                .setView(etPin)
                .setPositiveButton("Confirm", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();
        
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String pin = etPin.getText().toString().trim();
            if (pin.length() != 6) {
                Toast.makeText(this, "PIN must be exactly 6 digits", Toast.LENGTH_SHORT).show();
            } else if (hashPin(pin).equals(currentUser.upiPinHash)) {
                processPayment(amount, receiver, type);
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        etPin.requestFocus();
    }

    private void processPayment(String amountStr, String receiver, String type) {
        double amount = Double.parseDouble(amountStr);
        if (currentUser.balance >= amount) {
            currentUser.balance -= amount;
            mDatabase.child("users").child(username).child("balance").setValue(currentUser.balance);

            String date = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(new Date());
            Transaction txn = new Transaction("TXN" + System.currentTimeMillis(), "Debit", receiver, "-₹" + amountStr, date, type);
            
            mDatabase.child("users").child(username).child("transactions").push().setValue(txn);

            Intent intent = new Intent(MainActivity.this, SuccessActivity.class);
            intent.putExtra("amount", amountStr);
            startActivity(intent);

            sendTransactionNotification(amountStr, receiver, type);
        } else {
            Toast.makeText(this, "Insufficient Balance", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadUserData() {
        mDatabase.child("users").child(username).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                currentUser = snapshot.getValue(User.class);
                if (currentUser != null && !isCardHidden) {
                    ((TextView)findViewById(R.id.tv_card_number)).setText(currentUser.cardNumber);
                    ((TextView)findViewById(R.id.tv_balance)).setText("₹" + String.format("%.2f", currentUser.balance));
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadTransactions() {
        mDatabase.child("users").child(username).child("transactions").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                transactionList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Transaction txn = data.getValue(Transaction.class);
                    if (txn != null) {
                        transactionList.add(txn);
                    }
                }
                Collections.reverse(transactionList); 
                transactionAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupTransactionHistory() {
        RecyclerView rvTransactions = findViewById(R.id.rv_transactions);
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        transactionAdapter = new TransactionAdapter(transactionList);
        rvTransactions.setAdapter(transactionAdapter);
    }

    private String hashPin(String pin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(pin.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            return pin;
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "VoltBank Alerts", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Bank transaction alerts");
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void sendTransactionNotification(String amount, String receiver, String type) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && 
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("VoltBank: Debit Alert")
                .setContentText("₹" + amount + " debited to " + receiver)
                .setStyle(new NotificationCompat.BigTextStyle()
                    .bigText("₹" + amount + " debited from your account to " + receiver + " via " + type + ".\nAvailable Balance: ₹" + String.format("%.2f", currentUser.balance)))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify((int)System.currentTimeMillis(), builder.build());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem lockItem = menu.findItem(R.id.action_lock_toggle);
        if (lockItem != null) lockItem.setIcon(isLocked ? R.drawable.ic_locked : R.drawable.ic_unlocked);
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_lock_toggle) {
            isLocked = !isLocked;
            invalidateOptionsMenu();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure?")
                .setPositiveButton("Yes", (d, w) -> {
                    startActivity(new Intent(this, LoginActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }
}