package com.example.onlineadmission;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FormReceiptActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private TextView fullNameView, emailView, phoneView, amountView, paymentIdView, dateView;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_receipt);

        // Initialize Firebase instances
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize views
        fullNameView = findViewById(R.id.receiptFullName);
        emailView = findViewById(R.id.receiptEmail);
        phoneView = findViewById(R.id.receiptPhone);
        amountView = findViewById(R.id.receiptAmount);
        paymentIdView = findViewById(R.id.receiptPaymentId);
        dateView = findViewById(R.id.receiptDate);

        // Get current date
        String currentDate = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
        dateView.setText("Date: " + currentDate);

        // Fetch user details from Firestore using email
        fetchUserDetails();
    }

    private void fetchUserDetails() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null && currentUser.getEmail() != null) {
            String userEmail = currentUser.getEmail();

            db.collection("users").document(userEmail)
                    .get()
                    .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                            if (task.isSuccessful()) {
                                DocumentSnapshot document = task.getResult();
                                if (document.exists()) {
                                    // Set all user and payment details
                                    fullNameView.setText("Name: " + document.getString("fullName"));
                                    emailView.setText("Email: " + userEmail);
                                    phoneView.setText("Phone: " + document.getString("phone"));
                                    amountView.setText("Amount: ₹" + document.getString("paymentAmount"));
                                    paymentIdView.setText("Payment ID: " + document.getString("razorpayPaymentID"));
                                } else {
                                    Toast.makeText(FormReceiptActivity.this,
                                            "User details not found", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Toast.makeText(FormReceiptActivity.this,
                                        "Error fetching user details: " + task.getException().getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        } else {
            Toast.makeText(this,
                    "User not authenticated or email not available",
                    Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}