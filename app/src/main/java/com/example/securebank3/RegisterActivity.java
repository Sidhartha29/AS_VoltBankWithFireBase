package com.example.securebank3;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.securebank3.models.User;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.regex.Pattern;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etNumber, etEmail, etUsername, etUpiPin, etReUpiPin;
    private AutoCompleteTextView autoBank;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mDatabase = FirebaseDatabase.getInstance().getReference();

        etName = findViewById(R.id.et_name);
        etNumber = findViewById(R.id.et_number);
        etEmail = findViewById(R.id.et_email);
        etUsername = findViewById(R.id.et_username);
        etUpiPin = findViewById(R.id.et_upi_pin);
        etReUpiPin = findViewById(R.id.et_re_upi_pin);
        autoBank = findViewById(R.id.auto_bank);

        String[] banks = {"State Bank of India", "HDFC Bank", "ICICI Bank", "Axis Bank", "Canara Bank"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, banks);
        autoBank.setAdapter(adapter);

        findViewById(R.id.btn_register).setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String number = etNumber.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String bank = autoBank.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String upiPin = etUpiPin.getText().toString().trim();
        String reUpiPin = etReUpiPin.getText().toString().trim();

        if (name.isEmpty() || number.isEmpty() || email.isEmpty() || bank.isEmpty() || username.isEmpty() || upiPin.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Email validation using regex: ^[^\s@]+@[^\s@]+\.[^\s@]+$
        String emailPattern = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";
        if (!Pattern.matches(emailPattern, email)) {
            etEmail.setError("Please enter a valid email address");
            return;
        }

        if (number.length() != 10) {
            etNumber.setError("Mobile number must be exactly 10 digits");
            return;
        }

        if (upiPin.length() != 6) {
            etUpiPin.setError("UPI PIN must be exactly 6 digits");
            return;
        }

        if (!upiPin.equals(reUpiPin)) {
            Toast.makeText(this, "PINs do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        String pinHash = hashPin(upiPin);
        User user = new User(name, number, email, bank, username, pinHash);

        mDatabase.child("users").child(username).setValue(user).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(RegisterActivity.this, "Registration Successful", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(RegisterActivity.this, "Registration Failed", Toast.LENGTH_SHORT).show();
            }
        });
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
}