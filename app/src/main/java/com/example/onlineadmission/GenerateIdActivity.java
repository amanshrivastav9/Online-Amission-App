package com.example.onlineadmission;

import android.app.AlertDialog;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.*;

import java.util.*;

public class GenerateIdActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private TableLayout studentTable;
    private List<Map<String, Object>> studentList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_generate_id);

        db = FirebaseFirestore.getInstance();
        studentTable = findViewById(R.id.studentTable);

        loadEligibleStudents();
    }

    private void loadEligibleStudents() {
        db.collection("admissionForms")
                .whereEqualTo("status", "complete")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        studentList.clear();
                        studentTable.removeAllViews();

                        // Create header row
                        TableRow headerRow = new TableRow(this);
                        addHeaderCell(headerRow, "Email");
                        addHeaderCell(headerRow, "Action");
                        studentTable.addView(headerRow);

                        for (DocumentSnapshot document : task.getResult()) {
                            String email = document.getString("email");
                            checkFeeStatusAndAddRow(email, document.getData());
                        }
                    } else {
                        Toast.makeText(this, "Error loading students", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void checkFeeStatusAndAddRow(String email, Map<String, Object> studentData) {
        db.collection("feeDetails").document(email)
                .get()
                .addOnCompleteListener(feeTask -> {
                    if (feeTask.isSuccessful() && feeTask.getResult() != null) {
                        DocumentSnapshot feeDoc = feeTask.getResult();
                        if ("paid".equals(feeDoc.getString("installment1Status"))) {
                            studentData.put("email", email);
                            studentList.add(studentData);
                            addStudentRow(email);
                        }
                    }
                });
    }

    private void addHeaderCell(TableRow row, String text) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setPadding(16, 16, 16, 16);
        textView.setTypeface(null, Typeface.BOLD);
        row.addView(textView);
    }

    private void addStudentRow(String email) {
        TableRow row = new TableRow(this);

        // Email cell
        TextView emailCell = new TextView(this);
        emailCell.setText(email);
        emailCell.setPadding(16, 16, 16, 16);
        row.addView(emailCell);

        // Action cell
        Button actionBtn = new Button(this);
        actionBtn.setText("View");
        actionBtn.setOnClickListener(v -> showStudentDetails(email));
        row.addView(actionBtn);

        studentTable.addView(row);
    }

    private void showStudentDetails(String email) {
        // Find the student in our list
        Map<String, Object> student = findStudentByEmail(email);
        if (student == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_student_details, null);

        // Initialize views
        TextView nameText = view.findViewById(R.id.detailName);
        TextView emailText = view.findViewById(R.id.detailEmail);
        TextView docStatusText = view.findViewById(R.id.detailDocStatus);
        TextView feeStatusText = view.findViewById(R.id.detailFeeStatus);
        Button assignBtn = view.findViewById(R.id.assignRollBtn);

        // Set data
        nameText.setText("Name: " + student.get("fullName"));
        emailText.setText("Email: " + email);
        docStatusText.setText("Documents: Complete");

        // Check fee status
        db.collection("feeDetails").document(email)
                .get()
                .addOnSuccessListener(feeDoc -> {
                    String feeStatus = "1st Installment: " +
                            ("paid".equals(feeDoc.getString("installment1Status")) ? "Paid" : "Pending");
                    feeStatusText.setText(feeStatus);
                });

        // Only show assign button if no roll number exists
        if (student.get("rollNo") == null || student.get("rollNo").toString().isEmpty()) {
            assignBtn.setVisibility(View.VISIBLE);
            assignBtn.setOnClickListener(v -> assignRollNumber(email));
        } else {
            assignBtn.setVisibility(View.GONE);
        }

        builder.setView(view);
        builder.setPositiveButton("Close", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void assignRollNumber(String email) {
        // Generate roll number (you can customize this logic)
        String rollNumber = "ROLL" + System.currentTimeMillis() % 10000;

        db.collection("admissionForms").document(email)
                .update("rollNo", rollNumber)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Roll number assigned: " + rollNumber, Toast.LENGTH_SHORT).show();
                    // Refresh the list
                    loadEligibleStudents();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to assign roll number", Toast.LENGTH_SHORT).show();
                });
    }

    private Map<String, Object> findStudentByEmail(String email) {
        for (Map<String, Object> student : studentList) {
            if (email.equals(student.get("email"))) {
                return student;
            }
        }
        return null;
    }
}