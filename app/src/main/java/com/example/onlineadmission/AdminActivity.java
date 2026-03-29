package com.example.onlineadmission; // Replace with your package name

import static com.example.onlineadmission.R.*;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.auth.FirebaseAuth;

public class AdminActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Initialize views
        CardView manageApplicationsCard = findViewById(R.id.manageApplicationsCard);
        CardView manageStudentsCard = findViewById(R.id.manageStudentsCard);
        CardView generateIdCard = findViewById(R.id.generateIdCard);
        CardView sendNoticeCard = findViewById(R.id.sendNoticeCard);
        CardView profileCard = findViewById(R.id.profileCard);
        CardView logoutCard = findViewById(R.id.logoutCard);

//        // Set click listeners
        manageApplicationsCard.setOnClickListener(v -> {
            startActivity(new Intent(this, ManageApplicationsActivity.class)); // Replace with your activity
        });

        manageStudentsCard.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminUsersListActivity.class)); // Replace with your activity
        });

        generateIdCard.setOnClickListener(v -> {
            startActivity(new Intent(this, GenerateIdActivity.class)); // Replace with your activity
        });
//
        sendNoticeCard.setOnClickListener(v -> {
            startActivity(new Intent(this, MessageActivity.class)); // Replace with your activity
        });
//
        profileCard.setOnClickListener(v -> {
            //startActivity(new Intent(this, AdminProfileActivity.class)); // Replace with your activity
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, AdminProfileActivity.class));
            finish();
        });
//
       // });
    }
}