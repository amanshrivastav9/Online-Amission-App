package com.example.onlineadmission;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class RegistrationActivity extends AppCompatActivity implements PaymentResultListener {

    private EditText fullNameInput, emailInput, phoneInput, passwordInput;
    private Button payAndRegisterButton;
    private String fullName, email, phone, password;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String paymentAmount = "50000"; // Payment amount in paise (₹500)
    private String razorpayPaymentID = ""; // Razorpay Payment ID

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        // Initialize Razorpay
        Checkout.preload(getApplicationContext());

        // Initialize Firebase Auth and Firestore
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize UI components
        fullNameInput = findViewById(R.id.fullNameInput);
        emailInput = findViewById(R.id.emailInput);
        phoneInput = findViewById(R.id.phoneInput);
        passwordInput = findViewById(R.id.passwordInput);
        payAndRegisterButton = findViewById(R.id.payAndRegisterButton);

        // Pay and Register Button Click Listener
        payAndRegisterButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get user inputs
                fullName = fullNameInput.getText().toString().trim();
                email = emailInput.getText().toString().trim();
                phone = phoneInput.getText().toString().trim();
                password = passwordInput.getText().toString().trim();

                // Validate inputs
                if (validateInputs()) {
                    // Check if email already exists
                    checkIfEmailExists();
                }
            }
        });
    }

    // Validate user inputs
    private boolean validateInputs() {
        if (TextUtils.isEmpty(fullName)) {
            fullNameInput.setError("Full Name is required");
            return false;
        }
        if (TextUtils.isEmpty(email)) {
            emailInput.setError("Email is required");
            return false;
        }
        if (TextUtils.isEmpty(phone)) {
            phoneInput.setError("Phone Number is required");
            return false;
        }
        if (TextUtils.isEmpty(password)) {
            passwordInput.setError("Password is required");
            return false;
        }
        if (!isValidPassword(password)) {
            passwordInput.setError("Password must be at least 8 characters long and contain at least one alphabet, one number, and one special character.");
            return false;
        }
        return true;
    }

    // Check if email already exists in Firestore
    private void checkIfEmailExists() {
        db.collection("users").document(email)
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful()) {
                            DocumentSnapshot document = task.getResult();
                            if (document.exists()) {
                                // Email already exists
                                Toast.makeText(RegistrationActivity.this, "Email already registered. Please login.", Toast.LENGTH_SHORT).show();
                            } else {
                                // Email does not exist, proceed with payment
                                startPayment();
                            }
                        } else {
                            // Handle errors
                            if (task.getException() != null) {
                                String errorMessage = task.getException().getMessage();
                                Toast.makeText(RegistrationActivity.this, "Error checking email: " + errorMessage, Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                });
    }

    // Start Razorpay payment process
    private void startPayment() {
        Checkout checkout = new Checkout();
        checkout.setKeyID("rzp_test_YANTxHDnZldgrr"); // Replace with your Razorpay API Key

        try {
            JSONObject options = new JSONObject();
            options.put("name", "College Admission");
            options.put("description", "Admission Fee");
            options.put("currency", "INR");
            options.put("amount", paymentAmount); // Amount in paise (e.g., 50000 paise = ₹500)
            options.put("prefill.email", email);
            options.put("prefill.contact", phone);

            checkout.open(this, options);
        } catch (Exception e) {
            Log.e("Razorpay", "Error in starting Razorpay Checkout", e);
        }
    }

    // Handle payment success
    @Override
    public void onPaymentSuccess(String razorpayPaymentID) {
        this.razorpayPaymentID = razorpayPaymentID; // Store Razorpay Payment ID
        // Payment successful, submit form data
        submitFormData();
    }

    // Handle payment failure
    @Override
    public void onPaymentError(int code, String response) {
        Toast.makeText(this, "Payment Failed: " + response, Toast.LENGTH_SHORT).show();
    }

    // Submit form data after successful payment
    private void submitFormData() {
        // Create user with email and password in Firebase Authentication
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // User created successfully, save additional data to Firestore
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                // Save user data to Firestore (excluding password for security)
                                Map<String, Object> userData = new HashMap<>();
                                userData.put("fullName", fullName);
                                userData.put("email", email);
                                userData.put("phone", phone);
                                userData.put("paymentAmount", "500");
                                userData.put("razorpayPaymentID", razorpayPaymentID);



                                db.collection("users").document(email)
                                        .set(userData)
                                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override
                                            public void onComplete(@NonNull Task<Void> task) {
                                                if (task.isSuccessful()) {
                                                    Toast.makeText(RegistrationActivity.this, "Registration Successful! Please login.", Toast.LENGTH_SHORT).show();
                                                    // Redirect to Login Page
                                                    Intent intent = new Intent(RegistrationActivity.this, LoginActivity.class);
                                                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                                    startActivity(intent);
                                                    finish();
                                                } else {
                                                    Toast.makeText(RegistrationActivity.this, "Error saving data: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                                }
                                            }
                                        });
                            }
                        } else {
                            // Handle registration errors
                            Toast.makeText(RegistrationActivity.this, "Registration Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    // Validate password format
    private boolean isValidPassword(String password) {
        // Password must be at least 8 characters long and contain at least one alphabet, one number, and one special character.
        String passwordPattern = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,}$";
        return Pattern.compile(passwordPattern).matcher(password).matches();
    }
}