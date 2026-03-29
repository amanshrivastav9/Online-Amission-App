package com.example.onlineadmission; // Replace with your package name

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import java.util.HashMap;
import java.util.Map;

public class ManageApplicationsActivity extends AppCompatActivity {

    private TableLayout studentTable;
    private TextView fullNameDetail, emailDetail, phoneDetail, paymentIdDetail, statusLabel;
    private Button approveButton, rejectButton;
    private FirebaseFirestore db;
    private String selectedEmail = ""; // Store selected student's email
    private ListenerRegistration registration; // For real-time updates

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_applications);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize views
        studentTable = findViewById(R.id.studentTable);
        fullNameDetail = findViewById(R.id.fullNameDetail);
        emailDetail = findViewById(R.id.emailDetail);
        phoneDetail = findViewById(R.id.phoneDetail);
        paymentIdDetail = findViewById(R.id.paymentIdDetail);
        approveButton = findViewById(R.id.approveButton);
        rejectButton = findViewById(R.id.rejectButton);
        statusLabel = findViewById(R.id.statusLabel);

        // Load student applications in real-time
        loadStudentApplications();

        // Approve Button Click
        approveButton.setOnClickListener(v -> {
            if (!selectedEmail.isEmpty()) {
                updateApplicationStatus(selectedEmail, "Approved");
            }
        });

        // Reject Button Click
        rejectButton.setOnClickListener(v -> {
            if (!selectedEmail.isEmpty()) {
                updateApplicationStatus(selectedEmail, "Rejected");
            }
        });
    }

    // Load student applications from Firestore in real-time
    private void loadStudentApplications() {
        registration = db.collection("users")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error loading applications: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Clear existing rows
                    studentTable.removeViews(1, studentTable.getChildCount() - 1);

                    // Add new rows
                    for (QueryDocumentSnapshot document : value) {
                        String fullName = document.getString("fullName");
                        String email = document.getString("email");
                        String phone = document.getString("phone");
                        String paymentId = document.getString("razorpayPaymentID");
                        String status = document.getString("status");

                        // Add row to the table
                        addTableRow(fullName, email, phone, paymentId, status);
                    }
                });
    }

    // Add a row to the table
    private void addTableRow(String fullName, String email, String phone, String paymentId, String status) {
        TableRow row = new TableRow(this);

        // Full Name
        TextView nameView = new TextView(this);
        nameView.setText(fullName);
        nameView.setPadding(8, 8, 8, 8);
        nameView.setGravity(View.TEXT_ALIGNMENT_CENTER);
        row.addView(nameView);

        // Email
        TextView emailView = new TextView(this);
        emailView.setText(email);
        emailView.setPadding(8, 8, 8, 8);
        emailView.setGravity(View.TEXT_ALIGNMENT_CENTER);
        row.addView(emailView);

        // Action Button
        Button actionButton = new Button(this);
        actionButton.setText("View Details");
        actionButton.setOnClickListener(v -> showStudentDetails(fullName, email, phone, paymentId, status));
        row.addView(actionButton);

        // Add row to the table
        studentTable.addView(row);
    }

    // Show student details
    private void showStudentDetails(String fullName, String email, String phone, String paymentId, String status) {
        selectedEmail = email; // Store selected email
        fullNameDetail.setText("Full Name: " + fullName);
        emailDetail.setText("Email: " + email);
        phoneDetail.setText("Phone: " + phone);
        paymentIdDetail.setText("Payment ID: " + paymentId);

        // Update status label and button visibility
        if (status != null && !status.equals("Pending")) {
            statusLabel.setText("Status: " + status);
            statusLabel.setVisibility(View.VISIBLE);
            approveButton.setVisibility(View.GONE);
            rejectButton.setVisibility(View.GONE);
        } else {
            statusLabel.setVisibility(View.GONE);
            approveButton.setVisibility(View.VISIBLE);
            rejectButton.setVisibility(View.VISIBLE);
        }
    }

    // Update application status in Firestore
    private void updateApplicationStatus(String email, String status) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", status);

        db.collection("users").document(email)
                .update(updates)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Application " + status.toLowerCase(), Toast.LENGTH_SHORT).show();
                        // Update UI
                        statusLabel.setText("Status: " + status);
                        statusLabel.setVisibility(View.VISIBLE);
                        approveButton.setVisibility(View.GONE);
                        rejectButton.setVisibility(View.GONE);
                    } else {
                        Toast.makeText(this, "Error updating status: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Remove the Firestore listener
        if (registration != null) {
            registration.remove();
        }
    }
}