package com.example.onlineadmission; // Replace with your package name

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AdminProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_profile);

        // Initialize views
        TextView adminEmail = findViewById(R.id.adminEmail);
        TextView adminRole = findViewById(R.id.adminRole);
        TextView adminLastLogin = findViewById(R.id.adminLastLogin);
        Button logoutButton = findViewById(R.id.logoutButton);

        // Get email from intent
        String email = getIntent().getStringExtra("ADMIN_EMAIL");

        // Set admin details
        adminEmail.setText(email != null ? email : "admin@example.com");
        adminRole.setText("System Administrator");

        // Set current date/time as last login
        String currentDateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        adminLastLogin.setText(currentDateTime);

        // Logout button click
        logoutButton.setOnClickListener(v -> {
            // Redirect back to login page
            startActivity(new Intent(this, AdminLoginActivity.class));
            finish();
        });
    }
}