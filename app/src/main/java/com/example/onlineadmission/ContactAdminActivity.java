package com.example.onlineadmission; // Replace with your package name

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class ContactAdminActivity extends AppCompatActivity {

    private Button callAdminButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_admin);

        // Initialize views
        callAdminButton = findViewById(R.id.callAdminButton);

        // Call Admin Button Click
        callAdminButton.setOnClickListener(v -> {
            // Directly call the admin's mobile number
            String phoneNumber = "tel:8208828249"; // Replace with the admin's number
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse(phoneNumber));
            startActivity(callIntent);
        });
    }
}