package com.example.onlineadmission;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class StudentDashboardActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String userEmail;
    private TextView studentNameText, studentCourseText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Get user email from intent or Firebase Auth
        userEmail = getIntent().getStringExtra("USER_EMAIL");
        if (userEmail == null || userEmail.isEmpty()) {
            if (mAuth.getCurrentUser() != null) {
                userEmail = mAuth.getCurrentUser().getEmail();
            } else {
                Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return;
            }
        }

        // Initialize all views (keeping all your original view code)
        studentNameText = findViewById(R.id.studentNameText);
        studentCourseText = findViewById(R.id.studentCourseText);
        Button logoutButton = findViewById(R.id.logoutButton);

        // Set all click listeners (keeping all your original navigation)
        findViewById(R.id.profileCard).setOnClickListener(v -> openProfile());
        findViewById(R.id.feeCard).setOnClickListener(v -> openFeeDetails());
        findViewById(R.id.documentCard).setOnClickListener(v -> openDocuments());
        findViewById(R.id.formDetailCard).setOnClickListener(v -> openFormDetails());
        findViewById(R.id.receiptCard).setOnClickListener(v -> openReceipt());
        findViewById(R.id.noticeCard).setOnClickListener(v -> openNotices());
        logoutButton.setOnClickListener(v -> logoutUser());

        // Load student data with enhanced error handling
        loadStudentDataWithRetry();
    }

    private void loadStudentDataWithRetry() {
        // First try: Check admissions collection
        db.collection("admissionForms").document(userEmail)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            // Success case - data found
                            String name = document.getString("fullName");
                            String course = document.getString("course");

                            studentNameText.setText("Name: " + (name != null ? name : "Not available"));
                            studentCourseText.setText("Course: " + (course != null ? course : "Not selected"));
                        } else {
                            // Data not found - try users collection as fallback
                            checkUsersCollection();
                        }
                    } else {
                        // Error occurred
                        handleDataError(task.getException());
                    }
                });
    }

    private void checkUsersCollection() {
        // Second try: Check users collection
        db.collection("users").document(userEmail)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            String status = document.getString("admissionStatus");
                            if ("complete".equals(status)) {
                                // Admission marked complete but data missing
                                handleCorruptedAdmission();
                            } else {
                                // Admission not completed
                                handleIncompleteAdmission();
                            }
                        } else {
                            // User document not found
                            handleUserNotFound();
                        }
                    } else {
                        // Error checking users collection
                        handleDataError(task.getException());
                    }
                });
    }

    private void handleCorruptedAdmission() {
        Toast.makeText(this,
                "Admission data missing. Please contact admin.",
                Toast.LENGTH_LONG).show();
        Log.w("Dashboard", "Admission marked complete but data missing for: " + userEmail);
    }

    private void handleIncompleteAdmission() {
        Toast.makeText(this,
                "Please complete your admission first",
                Toast.LENGTH_LONG).show();
        // Optionally redirect to admission form
        // startActivity(new Intent(this, FillAdmissionFormActivity.class));
    }

    private void handleUserNotFound() {
        Toast.makeText(this,
                "User record not found. Please contact support.",
                Toast.LENGTH_LONG).show();
        Log.w("Dashboard", "User document not found for: " + userEmail);
    }

    private void handleDataError(Exception e) {
        Toast.makeText(this,
                "Error loading data. Please try again.",
                Toast.LENGTH_SHORT).show();
        Log.e("Dashboard", "Data load error", e);
    }

    /* ALL YOUR ORIGINAL NAVIGATION METHODS EXACTLY AS THEY WERE */
    private void openProfile() {
        startActivity(new Intent(this, ProfileActivity.class)
                .putExtra("USER_EMAIL", userEmail));
    }

    private void openFeeDetails() {
        startActivity(new Intent(this, FeeDetailsActivity.class)
                .putExtra("USER_EMAIL", userEmail));
    }

    private void openDocuments() {
//        Intent intent = new Intent(StudentDashboardActivity.this, UploadDocumentsActivity.class);
//        startActivity(intent);
        startActivity(new Intent(this, UploadDocumentsActivity.class)
                .putExtra("USER_EMAIL", userEmail));
    }

    private void openFormDetails() {
        startActivity(new Intent(this, StudentDetailsActivity.class)
                .putExtra("USER_EMAIL", userEmail));
    }

    private void openReceipt() {
        startActivity(new Intent(this, FormReceiptActivity.class)
                .putExtra("USER_EMAIL", userEmail));
    }

    private void openNotices() {
        startActivity(new Intent(this, MessageActivity.class));
    }

    private void logoutUser() {
        FirebaseAuth.getInstance().signOut();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning to dashboard
        if (userEmail != null) {
            loadStudentDataWithRetry();
        }
    }
}