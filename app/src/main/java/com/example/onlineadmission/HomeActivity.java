package com.example.onlineadmission;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

public class HomeActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String userEmail;
    private ListenerRegistration registration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        userEmail = mAuth.getCurrentUser().getEmail();

        // Initialize buttons
        Button logoutButton = findViewById(R.id.logoutButton);
        Button contactAdminButton = findViewById(R.id.contactAdminButton);
        Button fillAdmissionFormButton = findViewById(R.id.fillAdmissionFormButton);
        Button checkStatusButton = findViewById(R.id.checkStatusButton);
        Button goToDashboardButton = findViewById(R.id.goToDashboardButton);

        // Load user data (real-time updates)
        loadUserData();

        // Button click listeners
        logoutButton.setOnClickListener(v -> logoutUser());
        contactAdminButton.setOnClickListener(v -> openContactAdmin());
        fillAdmissionFormButton.setOnClickListener(v -> openAdmissionForm());
        checkStatusButton.setOnClickListener(v -> refreshStatus());
        goToDashboardButton.setOnClickListener(v -> openDashboard());
    }

    private void loadUserData() {
        if (registration != null) registration.remove(); // Remove old listener

        registration = db.collection("users").document(userEmail)
                .addSnapshotListener((document, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error loading data", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (document != null && document.exists()) {
                        String status = document.getString("status");
                        updateUI(status);
                    } else {
                        showPendingContainer(); // Default if no status
                    }
                });
    }

    private void updateUI(String status) {
        if (status == null) {
            showPendingContainer();
            return;
        }

        switch (status) {
            case "Rejected":
                showRejectedContainer();
                break;
            case "Approved":
                showApprovedContainer();
                break;
            case "complete":
                showAdmissionCompleteContainers();
                break;
            default:
                showPendingContainer();
        }
    }

    private void showRejectedContainer() {
        setVisibility(R.id.rejectedContainer, View.VISIBLE);
        setVisibility(R.id.approvedContainer, View.GONE);
        setVisibility(R.id.pendingContainer, View.GONE);
        setVisibility(R.id.goToDashboardButton, View.GONE);
        hidePostAdmissionContainers();
    }

    private void showApprovedContainer() {
        setVisibility(R.id.approvedContainer, View.VISIBLE);
        setVisibility(R.id.rejectedContainer, View.GONE);
        setVisibility(R.id.pendingContainer, View.GONE);
        setVisibility(R.id.goToDashboardButton, View.GONE);
        hidePostAdmissionContainers();
    }

    private void showPendingContainer() {
        setVisibility(R.id.pendingContainer, View.VISIBLE);
        setVisibility(R.id.rejectedContainer, View.GONE);
        setVisibility(R.id.approvedContainer, View.GONE);
        setVisibility(R.id.goToDashboardButton, View.GONE);
        hidePostAdmissionContainers();
    }

    private void showAdmissionCompleteContainers() {
        hideAllStatusContainers();
        setVisibility(R.id.profileContainer, View.VISIBLE);
        setVisibility(R.id.feeContainer, View.VISIBLE);
        setVisibility(R.id.noticeContainer, View.VISIBLE);
        setVisibility(R.id.goToDashboardButton, View.VISIBLE);
    }

    private void hideAllStatusContainers() {
        setVisibility(R.id.rejectedContainer, View.GONE);
        setVisibility(R.id.approvedContainer, View.GONE);
        setVisibility(R.id.pendingContainer, View.GONE);
    }

    private void hidePostAdmissionContainers() {
        setVisibility(R.id.profileContainer, View.GONE);
        setVisibility(R.id.feeContainer, View.GONE);
        setVisibility(R.id.noticeContainer, View.GONE);
    }

    private void setVisibility(int viewId, int visibility) {
        findViewById(viewId).setVisibility(visibility);
    }

    private void logoutUser() {
        mAuth.signOut();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private void openContactAdmin() {
        startActivity(new Intent(this, ContactAdminActivity.class));
    }

    private void openAdmissionForm() {
        startActivity(new Intent(this, FillAdmissionFormActivity.class));
    }

    private void openDashboard() {
        Intent intent = new Intent(this, StudentDashboardActivity.class);
        intent.putExtra("USER_EMAIL", userEmail);  // Pass email to StudentDashboard
        startActivity(intent);
        finish();
    }

    private void refreshStatus() {
        loadUserData();
        Toast.makeText(this, "Status refreshed!", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (registration != null) registration.remove();
    }
}
