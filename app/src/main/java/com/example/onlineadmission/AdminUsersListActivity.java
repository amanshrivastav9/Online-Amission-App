package com.example.onlineadmission;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.*;

public class AdminUsersListActivity extends AppCompatActivity {

    private TableLayout usersTable;
    private FirebaseFirestore db;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_users_list);

        db = FirebaseFirestore.getInstance();
        usersTable = findViewById(R.id.usersTable);
        progressBar = findViewById(R.id.progressBar);

        loadCompletedAdmissions();
    }

    private void loadCompletedAdmissions() {
        db.collection("admissionForms")
                .whereEqualTo("status", "complete")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    progressBar.setVisibility(View.GONE);
                    usersTable.setVisibility(View.VISIBLE);

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String email = document.getString("email");
                        String course = document.getString("course");

                        addUserToTable(email, course, document.getId());
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to load data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void addUserToTable(String email, String course, String documentId) {
        TableRow row = new TableRow(this);
        row.setLayoutParams(new TableRow.LayoutParams(
                TableRow.LayoutParams.MATCH_PARENT,
                TableRow.LayoutParams.WRAP_CONTENT));
        row.setPadding(0, 8, 0, 8);

        // Email column
        TextView emailView = new TextView(this);
        emailView.setText(email);
        emailView.setGravity(Gravity.START);
        row.addView(emailView);

        // Course column
        TextView courseView = new TextView(this);
        courseView.setText(course);
        courseView.setGravity(Gravity.CENTER);
        row.addView(courseView);

        // Action column (Delete button)
        TextView deleteButton = new TextView(this);
        deleteButton.setText("Delete");
        deleteButton.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        deleteButton.setGravity(Gravity.CENTER);
        deleteButton.setOnClickListener(v -> showDeleteConfirmation(documentId, email));
        row.addView(deleteButton);

        usersTable.addView(row);
    }

    private void showDeleteConfirmation(String documentId, String email) {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Deletion")
                .setMessage("Are you sure you want to delete admission for: " + email + "?")
                .setPositiveButton("Delete", (dialog, which) -> deleteAdmission(documentId))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteAdmission(String documentId) {
        // Create batch operation
        WriteBatch batch = db.batch();

        // 1. Delete admission form
        batch.delete(db.collection("admissionForms").document(documentId));

        // 2. Update user status to incomplete
        batch.update(db.collection("users").document(documentId),
                "status", "incomplete",
                "lastUpdate", FieldValue.serverTimestamp());

        // 3. Delete fee record
        batch.delete(db.collection("feeDetails").document(documentId));

        batch.commit()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Admission deleted successfully", Toast.LENGTH_SHORT).show();
                    recreate(); // Refresh the activity
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Deletion failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}