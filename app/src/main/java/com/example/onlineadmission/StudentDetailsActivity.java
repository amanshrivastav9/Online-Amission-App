package com.example.onlineadmission;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

public class StudentDetailsActivity extends AppCompatActivity {

    private static final String TAG = "StudentDetailsActivity";
    private FirebaseFirestore db;
    private String userEmail;
    private ProgressBar imageProgressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_details);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        userEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();

        if (userEmail == null) {
            showToast("User not authenticated");
            finish();
            return;
        }

        initializeViews();
        fetchStudentData();
        fetchFeeDetails();
        fetchProfilePhoto(); // Add this line to fetch profile photo
    }

    private void initializeViews() {
        imageProgressBar = findViewById(R.id.imageProgressBar);
        findViewById(R.id.viewFeeDetailsButton).setOnClickListener(v -> {
            // Navigate to FeeDetailsActivity
            Toast.makeText(this, "Opening fee details...", Toast.LENGTH_SHORT).show();
        });
    }

    private void fetchStudentData() {
        db.collection("admissionForms").document(userEmail)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document != null && document.exists()) {
                            updateStudentUI(document);
                        } else {
                            showToast("Student data not found");
                        }
                    } else {
                        showToast("Error loading student data");
                        Log.e(TAG, "Error fetching student data", task.getException());
                    }
                });
    }

    private void updateStudentUI(DocumentSnapshot document) {
        // Set text fields
        setText(R.id.nameText, document.getString("fullName"));
        setText(R.id.courseText, "Course: " + document.getString("course"));
        setText(R.id.academicYearText, "Academic Year: " + document.getString("academicYear"));
        setText(R.id.fatherNameText, "Father: " + document.getString("fatherName"));
        setText(R.id.motherNameText, "Mother: " + document.getString("motherName"));
        setText(R.id.dobText, "DOB: " + document.getString("dob"));
        setText(R.id.genderText, "Gender: " + document.getString("gender"));
        setText(R.id.emailText, "Email: " + document.getString("email"));
        setText(R.id.phoneText, "Phone: " + document.getString("phone"));

        // Set address fields
        setText(R.id.addressLine1Text, document.getString("addressLine1"));
        setText(R.id.addressLine2Text, document.getString("addressLine2"));
        setText(R.id.stateText, "State: " + document.getString("state"));
        setText(R.id.districtText, "District: " + document.getString("district"));
        setText(R.id.talukaText, "Taluka: " + document.getString("taluka"));
        setText(R.id.pincodeText, "Pincode: " + document.getString("pincode"));
    }

    // New method to fetch profile photo from student_documents collection
    private void fetchProfilePhoto() {
        db.collection("student_documents").document(userEmail)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document != null && document.exists()) {
                            String photoUrl = document.getString("photoUrl");
                            if (photoUrl != null && !photoUrl.isEmpty()) {
                                loadProfileImage(photoUrl);
                            } else {
                                setDefaultProfileImage();
                            }
                        } else {
                            setDefaultProfileImage();
                        }
                    } else {
                        Log.e(TAG, "Error fetching profile photo", task.getException());
                        setDefaultProfileImage();
                    }
                });
    }

    private void loadProfileImage(String imageUrl) {
        ImageView profileImage = findViewById(R.id.profileImage);
        imageProgressBar.setVisibility(View.VISIBLE);

        Picasso.get()
                .load(imageUrl)
                .placeholder(R.drawable.profile) // Default placeholder
                .error(R.drawable.profile) // Default image on error
                .fit()
                .centerCrop()
                .into(profileImage, new Callback() {
                    @Override
                    public void onSuccess() {
                        imageProgressBar.setVisibility(View.GONE);
                        Log.d(TAG, "Profile image loaded successfully");
                    }

                    @Override
                    public void onError(Exception e) {
                        imageProgressBar.setVisibility(View.GONE);
                        profileImage.setImageResource(R.drawable.profile);
                        Log.e(TAG, "Error loading profile image: " + e.getMessage());
                    }
                });
    }

    private void setDefaultProfileImage() {
        ImageView profileImage = findViewById(R.id.profileImage);
        imageProgressBar.setVisibility(View.GONE);
        profileImage.setImageResource(R.drawable.profile);
    }

    private void fetchFeeDetails() {
        db.collection("feeDetails").document(userEmail)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            updateFeeUI(document);
                        }
                    } else {
                        Log.e(TAG, "Error fetching fee details", task.getException());
                    }
                });
    }

    private void updateFeeUI(DocumentSnapshot document) {
        long totalFee = document.getLong("totalAmount") != null ?
                document.getLong("totalAmount") : 0;
        String installment1Status = document.getString("installment1Status");
        String installment2Status = document.getString("installment2Status");

        setText(R.id.totalFeeText, String.format("Total Fee: ₹%d", totalFee));
        setText(R.id.installment1StatusText, getInstallmentStatus(1, installment1Status));
        setText(R.id.installment2StatusText, getInstallmentStatus(2, installment2Status));
    }

    private String getInstallmentStatus(int number, String status) {
        return String.format("Installment %d: %s",
                number,
                "paid".equalsIgnoreCase(status) ? "Paid ✓" : "Pending");
    }

    private void setText(int viewId, String text) {
        TextView textView = findViewById(viewId);
        if (textView != null) {
            textView.setText(text != null ? text : "");
        }
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}