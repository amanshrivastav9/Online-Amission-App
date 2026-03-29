package com.example.onlineadmission;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String userEmail;
    private TextView nameText, dobText, genderText, emailText, phoneText, rollNoText;
    private Button logoutButton;
    private Button viewIdCardButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        userEmail = getIntent().getStringExtra("USER_EMAIL");
        if (userEmail == null) {
            if (mAuth.getCurrentUser() != null) {
                userEmail = mAuth.getCurrentUser().getEmail();
            } else {
                redirectToLogin();
                return;
            }
        }

        // Initialize views
        nameText = findViewById(R.id.profileNameText);
        dobText = findViewById(R.id.profileDobText);
        genderText = findViewById(R.id.profileGenderText);
        emailText = findViewById(R.id.profileEmailText);
        phoneText = findViewById(R.id.profilePhoneText);
        rollNoText = findViewById(R.id.profileRollNoText);
        logoutButton = findViewById(R.id.logoutButton);
        viewIdCardButton = findViewById(R.id.viewIdCardButton);
        viewIdCardButton.setOnClickListener(v -> showIdCardPopup());
        // Set logout button click listener
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logoutUser();
            }
        });

        // Load profile data
        loadProfileData();
    }

    private void loadProfileData() {
        // First check admissions collection
        db.collection("admissionForms").document(userEmail)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                        DocumentSnapshot admissionDoc = task.getResult();
                        updateProfileUI(admissionDoc);
                    } else {
                        // If not found in admissions, check users collection
                        db.collection("users").document(userEmail)
                                .get()
                                .addOnCompleteListener(userTask -> {
                                    if (userTask.isSuccessful() && userTask.getResult() != null && userTask.getResult().exists()) {
                                        DocumentSnapshot userDoc = userTask.getResult();
                                        updateBasicProfileUI(userDoc);
                                    } else {
                                        Toast.makeText(this, "Profile data not found", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                });
    }

    private void updateProfileUI(DocumentSnapshot document) {
        // Personal Information
        nameText.setText("Name: " + document.getString("fullName"));
        dobText.setText("Date of Birth: " + document.getString("dob"));
        genderText.setText("Gender: " + document.getString("gender"));

        // Contact Information
        emailText.setText("Email: " + userEmail);
        phoneText.setText("Phone: " + document.getString("phone"));

        // Academic Information
        rollNoText.setText("Roll No: " + document.getString("rollNo"));
        if (document.getString("rollNo") != null && !document.getString("rollNo").isEmpty()) {
            viewIdCardButton.setVisibility(View.VISIBLE);
        } else {
            viewIdCardButton.setVisibility(View.GONE);
        }

    }
    private void showIdCardPopup() {
        // Create a dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        // Inflate the ID card layout
        View view = getLayoutInflater().inflate(R.layout.id_card_popup, null);
        builder.setView(view);

        // Find views in the popup
        TextView idCardName = view.findViewById(R.id.idCardName);
        TextView idCardRollNo = view.findViewById(R.id.idCardRollNo);
        TextView idCardCourse = view.findViewById(R.id.idCardCourse);
        TextView idCardDob = view.findViewById(R.id.idCardDob);
        TextView idCardPhone = view.findViewById(R.id.idCardPhone);
        ImageView idCardPhoto = view.findViewById(R.id.idCardPhoto);

        // First get admission data
        db.collection("admissionForms").document(userEmail)
                .get()
                .addOnSuccessListener(admissionDoc -> {
                    // Set basic information from admission form
                    idCardName.setText("Name: " + admissionDoc.getString("fullName"));
                    idCardRollNo.setText("Roll No: " + admissionDoc.getString("rollNo"));
                    idCardCourse.setText("Course: " + admissionDoc.getString("course"));
                    idCardDob.setText("DOB: " + admissionDoc.getString("dob"));
                    idCardPhone.setText("Phone: " + admissionDoc.getString("phone"));

                    // Now get the photo URL from student_documents
                    db.collection("student_documents").document(userEmail)
                            .get()
                            .addOnSuccessListener(documentDoc -> {
                                if (documentDoc.exists()) {
                                    String photoUrl = documentDoc.getString("photoUrl");
                                    if (photoUrl != null && !photoUrl.isEmpty()) {
                                        Glide.with(this).load(photoUrl).into(idCardPhoto);
                                    } else {
                                        // Set a default placeholder if no photo exists
                                        idCardPhoto.setImageResource(R.drawable.profile);
                                    }
                                } else {
                                    idCardPhoto.setImageResource(R.drawable.profile);
                                }
                            })
                            .addOnFailureListener(e -> {
                                idCardPhoto.setImageResource(R.drawable.profile);
                                Log.e("ProfileActivity", "Error loading photo", e);
                            });
                });

        // Add close button
        builder.setPositiveButton("Close", (dialog, which) -> dialog.dismiss());

        // Create and show the dialog
        AlertDialog dialog = builder.create();
        dialog.show();
    }


    private void updateBasicProfileUI(DocumentSnapshot document) {
        // For when only basic user data is available
        nameText.setText("Name: " + document.getString("name"));
        emailText.setText("Email: " + userEmail);

        // Set default/empty values for missing fields
        dobText.setText("Date of Birth: Not available");
        genderText.setText("Gender: Not specified");
        phoneText.setText("Phone: Not provided");
        rollNoText.setText("Roll No: Not assigned");
    }

    private void logoutUser() {
        mAuth.signOut();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        redirectToLogin();
    }

    private void redirectToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
