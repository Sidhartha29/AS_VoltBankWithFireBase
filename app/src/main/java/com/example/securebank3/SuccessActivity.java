package com.example.securebank3;

import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.securebank3.R;

public class SuccessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_success);

        String amount = getIntent().getStringExtra("amount");
        TextView tvAmount = findViewById(R.id.tv_success_amount);
        if (tvAmount != null && amount != null) {
            tvAmount.setText("₹" + amount);
        }

        // Animate the App Icon instead of the checkmark
        ImageView ivIcon = findViewById(R.id.iv_success_icon);
        if (ivIcon != null) {
            Animation anim = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
            anim.setDuration(1000);
            ivIcon.startAnimation(anim);
        }

        // Auto-close after 2 seconds
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                finish();
            }
        }, 2000);
    }
}