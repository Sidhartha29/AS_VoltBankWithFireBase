package com.example.securebank3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.securebank3.models.User;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etUpiPin;
    private TextInputLayout tilUpiPin;
    private Button btnNext;
    private DatabaseReference mDatabase;
    private User currentUser;
    private boolean isUpiStep = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mDatabase = FirebaseDatabase.getInstance().getReference();

        etUsername = findViewById(R.id.et_username);
        etUpiPin = findViewById(R.id.et_upi_pin);
        tilUpiPin = findViewById(R.id.til_upi_pin);
        btnNext = findViewById(R.id.btn_next);
        TextView tvRegister = findViewById(R.id.tv_register);

        btnNext.setOnClickListener(v -> {
            if (!isUpiStep) {
                checkUsername();
            } else {
                verifyPin();
            }
        });

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void checkUsername() {
        String username = etUsername.getText().toString().trim();
        if (username.isEmpty()) {
            Toast.makeText(this, "Enter username", Toast.LENGTH_SHORT).show();
            return;
        }

        mDatabase.child("users").child(username).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    currentUser = snapshot.getValue(User.class);
                    isUpiStep = true;
                    tilUpiPin.setVisibility(View.VISIBLE);
                    btnNext.setText("Login");
                } else {
                    Toast.makeText(LoginActivity.this, "User not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(LoginActivity.this, "Database error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void verifyPin() {
        String enteredPin = etUpiPin.getText().toString().trim();
        if (enteredPin.isEmpty()) {
            Toast.makeText(this, "Enter PIN", Toast.LENGTH_SHORT).show();
            return;
        }

        String hashedPin = hashPin(enteredPin);
        if (currentUser != null && hashedPin.equals(currentUser.upiPinHash)) {
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("username", currentUser.username);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
        }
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