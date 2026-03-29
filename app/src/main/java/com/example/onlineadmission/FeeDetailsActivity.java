package com.example.onlineadmission;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class FeeDetailsActivity extends AppCompatActivity implements PaymentResultListener {

    private static final String TAG = "FeeDetailsActivity";
    private FirebaseFirestore db;
    private String userEmail;
    private String userCourse;
    private int totalFee;
    private int installmentAmount;
    private int currentInstallment = 1;
    private ProgressDialog progressDialog;
    private Button payButton;
    private TextView completionText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fee_details);

        // Initialize Firebase and Razorpay
        db = FirebaseFirestore.getInstance();
        Checkout.preload(getApplicationContext());

        // Get user email
        userEmail = getCurrentUserEmail();
        if (userEmail == null) {
            finish();
            return;
        }

        // Initialize views
        payButton = findViewById(R.id.payButton);
        completionText = findViewById(R.id.completionText);

        // Fetch fee details
        fetchFeeDetails();

        // Set payment button click listener
        payButton.setOnClickListener(v -> showInstallmentDialog());
    }

    private String getCurrentUserEmail() {
        String email = FirebaseAuth.getInstance().getCurrentUser() != null ?
                FirebaseAuth.getInstance().getCurrentUser().getEmail() : null;
        if (email == null) {
            Toast.makeText(this, "User not identified", Toast.LENGTH_SHORT).show();
        }
        return email;
    }

    private void fetchFeeDetails() {
        showProgress("Loading fee details...");

        db.collection("feeDetails").document(userEmail)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            processFeeDocument(document);
                        } else {
                            fetchFromAdmissionForms();
                        }
                    } else {
                        Log.e(TAG, "Error fetching fee details", task.getException());
                        Toast.makeText(this, "Error loading fee details", Toast.LENGTH_SHORT).show();
                        dismissProgress();
                    }
                });
    }

    private void processFeeDocument(DocumentSnapshot document) {
        userCourse = document.getString("course");
        totalFee = document.getLong("totalAmount") != null ? document.getLong("totalAmount").intValue() : 0;
        installmentAmount = document.getLong("installment1Amount") != null ?
                document.getLong("installment1Amount").intValue() : totalFee / 2;

        // Get installment statuses
        String installment1Status = document.getString("installment1Status");
        String installment2Status = document.getString("installment2Status");

        // Update UI with status
        updateFeeViews(installment1Status, installment2Status);
        dismissProgress();
    }

    private void fetchFromAdmissionForms() {
        db.collection("admissionForms").document(userEmail)
                .get()
                .addOnCompleteListener(task -> {
                    dismissProgress();
                    if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                        DocumentSnapshot document = task.getResult();
                        userCourse = document.getString("course");
                        totalFee = document.getLong("totalFee") != null ? document.getLong("totalFee").intValue() : 0;
                        installmentAmount = document.getLong("installmentAmount") != null ?
                                document.getLong("installmentAmount").intValue() : totalFee / 2;
                        updateFeeViews(null, null);
                    } else {
                        Toast.makeText(this, "Fee details not found", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void updateFeeViews(String installment1Status, String installment2Status) {
        TextView courseTextView = findViewById(R.id.courseTextView);
        TextView totalFeeTextView = findViewById(R.id.totalFeeTextView);
        TextView installment1TextView = findViewById(R.id.installment1TextView);
        TextView installment2TextView = findViewById(R.id.installment2TextView);

        courseTextView.setText("Course: " + userCourse);
        totalFeeTextView.setText(String.format("Total Fee: ₹%d", totalFee));

        // Update installment texts with status
        String installment1Text = String.format("1st Installment: ₹%d", installmentAmount);
        installment1Text += "paid".equalsIgnoreCase(installment1Status) ? " (Paid ✓)" : " (Due on admission)";

        String installment2Text = String.format("2nd Installment: ₹%d", installmentAmount);
        installment2Text += "paid".equalsIgnoreCase(installment2Status) ? " (Paid ✓)" : " (Due after 3 months)";

        installment1TextView.setText(installment1Text);
        installment2TextView.setText(installment2Text);

        // Check if both installments are paid
        boolean bothPaid = "paid".equalsIgnoreCase(installment1Status) &&
                "paid".equalsIgnoreCase(installment2Status);

        payButton.setVisibility(bothPaid ? View.GONE : View.VISIBLE);
        completionText.setVisibility(bothPaid ? View.VISIBLE : View.GONE);
    }

    private void showInstallmentDialog() {
        // Check which installments are already paid
        db.collection("feeDetails").document(userEmail)
                .get()
                .addOnSuccessListener(document -> {
                    boolean firstPaid = "paid".equalsIgnoreCase(document.getString("installment1Status"));
                    boolean secondPaid = "paid".equalsIgnoreCase(document.getString("installment2Status"));

                    if (firstPaid && secondPaid) {
                        payButton.setVisibility(View.GONE);
                        completionText.setVisibility(View.VISIBLE);
                        return;
                    }

                    // Create options for unpaid installments only
                    String[] options;
                    if (!firstPaid && !secondPaid) {
                        options = new String[]{"1st Installment", "2nd Installment"};
                    } else if (!firstPaid) {
                        options = new String[]{"1st Installment"};
                    } else {
                        options = new String[]{"2nd Installment"};
                    }

                    new android.app.AlertDialog.Builder(this)
                            .setTitle("Select Installment")
                            .setItems(options, (dialog, which) -> {
                                currentInstallment = which + 1;
                                if (firstPaid) currentInstallment++; // Adjust if first is already paid
                                initiateRazorpayPayment(installmentAmount);
                            })
                            .show();
                });
    }

    private void initiateRazorpayPayment(int amount) {
        try {
            showProgress("Processing payment...");

            Checkout checkout = new Checkout();
            checkout.setKeyID("rzp_test_YANTxHDnZldgrr"); // Replace with your key

            JSONObject options = new JSONObject();
            options.put("name", "VPS College Fee");
            options.put("description", "Installment " + currentInstallment + " for " + userCourse);
            options.put("currency", "INR");
            options.put("amount", amount * 100);
            options.put("prefill.email", userEmail);
            options.put("theme.color", "#3399cc");

            checkout.open(this, options);
        } catch (Exception e) {
            Log.e(TAG, "Error in payment processing", e);
            Toast.makeText(this, "Payment initialization failed", Toast.LENGTH_SHORT).show();
            dismissProgress();
        }
    }

    @Override
    public void onPaymentSuccess(String razorpayPaymentId) {
        dismissProgress();
        updatePaymentStatus(razorpayPaymentId);
        Toast.makeText(this, "Payment Successful", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onPaymentError(int code, String response) {
        dismissProgress();
        Toast.makeText(this, "Payment Failed: " + response, Toast.LENGTH_LONG).show();
    }

    private void updatePaymentStatus(String paymentId) {
        String fieldToUpdate = "installment" + currentInstallment + "Status";

        Map<String, Object> updates = new HashMap<>();
        updates.put(fieldToUpdate, "paid");
        updates.put("lastPaymentDate", FieldValue.serverTimestamp());
        updates.put("paidAmount", FieldValue.increment(installmentAmount));
        updates.put("dueAmount", FieldValue.increment(-installmentAmount));

        db.collection("feeDetails").document(userEmail)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    // Refresh the view after successful payment
                    fetchFeeDetails();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating payment status", e);
                    Toast.makeText(this, "Error updating records", Toast.LENGTH_SHORT).show();
                });
    }

    private void showProgress(String message) {
        if (progressDialog == null) {
            progressDialog = new ProgressDialog(this);
            progressDialog.setCancelable(false);
        }
        progressDialog.setMessage(message);
        progressDialog.show();
    }

    private void dismissProgress() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }
}