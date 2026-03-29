package com.example.onlineadmission;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.util.*;

public class FillAdmissionFormActivity extends AppCompatActivity {

    // Views
    private EditText academicYearInput, fullNameInput, fatherNameInput, motherNameInput,
            dobInput, phoneInput, emailInput, castInput, motherTongueInput,
            addressLine1Input, addressLine2Input, stateInput, districtInput,
            talukaInput, pincodeInput;
    private RadioGroup admitYearRadioGroup, classRadioGroup, genderRadioGroup, scholarshipRadioGroup;
    private Spinner categorySpinner;
    private TextView courseFeeText, installment1Text, installment2Text;
    private Button submitButton;

    private FirebaseFirestore db;
    private String userEmail;
    private final Map<String, Integer> courseFees = new HashMap<String, Integer>() {{
        put("BCA", 50000);
        put("BCS", 45000);
        put("B.COM", 40000);
        put("BTECH", 60000);
    }};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fill_admission_form);

        db = FirebaseFirestore.getInstance();
        userEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();

        initializeViews();
        setupSpinner();
        setupDatePickers();
        setupCourseFeeListener();
        autoFillUserData();

        submitButton.setOnClickListener(v -> {
            if (validateInputs()) {
                submitFormData();
            }
        });
    }

    private void initializeViews() {
        // Initialize all views
        academicYearInput = findViewById(R.id.academicYearInput);
        fullNameInput = findViewById(R.id.fullNameInput);
        fatherNameInput = findViewById(R.id.fatherNameInput);
        motherNameInput = findViewById(R.id.motherNameInput);
        dobInput = findViewById(R.id.dobInput);
        phoneInput = findViewById(R.id.phoneInput);
        emailInput = findViewById(R.id.emailInput);
        castInput = findViewById(R.id.castInput);
        motherTongueInput = findViewById(R.id.motherTongueInput);
        addressLine1Input = findViewById(R.id.addressLine1Input);
        addressLine2Input = findViewById(R.id.addressLine2Input);
        stateInput = findViewById(R.id.stateInput);
        districtInput = findViewById(R.id.districtInput);
        talukaInput = findViewById(R.id.talukaInput);
        pincodeInput = findViewById(R.id.pincodeInput);
        admitYearRadioGroup = findViewById(R.id.admitYearRadioGroup);
        classRadioGroup = findViewById(R.id.classRadioGroup);
        genderRadioGroup = findViewById(R.id.genderRadioGroup);
        scholarshipRadioGroup = findViewById(R.id.scholarshipRadioGroup);
        categorySpinner = findViewById(R.id.categorySpinner);
        courseFeeText = findViewById(R.id.courseFeeText);
        installment1Text = findViewById(R.id.installment1Text);
        installment2Text = findViewById(R.id.installment2Text);
        submitButton = findViewById(R.id.submitButton);
    }

    private void setupCourseFeeListener() {
        classRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton selectedRadio = findViewById(checkedId);
            String selectedCourse = selectedRadio.getText().toString();
            updateFeeDetails(selectedCourse);
        });
    }

    private void updateFeeDetails(String course) {
        int totalFee = courseFees.get(course);
        int installment = totalFee / 2;

        courseFeeText.setText("Total Fee: ₹" + totalFee);
        installment1Text.setText("1st Installment: ₹" + installment + " (Due on admission)");
        installment2Text.setText("2nd Installment: ₹" + installment + " (Due after 3 months)");
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.categories_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);
    }

    private void setupDatePickers() {
        dobInput.setOnClickListener(v -> showDatePicker(dobInput));
        academicYearInput.setOnClickListener(v -> showYearPicker());
    }

    private void showDatePicker(final EditText editText) {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            String date = day + "/" + (month + 1) + "/" + year;
            editText.setText(date);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showYearPicker() {
        final String[] years = {"2023-24", "2024-25", "2025-26"};
        new AlertDialog.Builder(this)
                .setTitle("Select Academic Year")
                .setItems(years, (dialog, which) -> {
                    academicYearInput.setText(years[which]);
                })
                .show();
    }

    private void autoFillUserData() {
        emailInput.setText(userEmail);
    }

    private boolean validateInputs() {
        if (academicYearInput.getText().toString().trim().isEmpty()) {
            showError("Academic Year is required");
            return false;
        }
        if (fullNameInput.getText().toString().trim().isEmpty()) {
            showError("Full Name is required");
            return false;
        }
        if (classRadioGroup.getCheckedRadioButtonId() == -1) {
            showError("Please select a course");
            return false;
        }
        return true;
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void submitFormData() {
        // Get selected values
        String admitYear = getSelectedRadioText(admitYearRadioGroup);
        String selectedCourse = getSelectedRadioText(classRadioGroup);
        String gender = getSelectedRadioText(genderRadioGroup);
        String scholarship = getSelectedRadioText(scholarshipRadioGroup);
        String category = categorySpinner.getSelectedItem().toString();
        int totalFee = courseFees.get(selectedCourse);
        int installmentAmount = totalFee / 2;

        // Prepare form data
        Map<String, Object> admissionData = new HashMap<>();
        admissionData.put("academicYear", academicYearInput.getText().toString().trim());
        admissionData.put("admitYear", admitYear);
        admissionData.put("fullName", fullNameInput.getText().toString().trim());
        admissionData.put("fatherName", fatherNameInput.getText().toString().trim());
        admissionData.put("motherName", motherNameInput.getText().toString().trim());
        admissionData.put("dob", dobInput.getText().toString().trim());
        admissionData.put("phone", phoneInput.getText().toString().trim());
        admissionData.put("email", emailInput.getText().toString().trim());
        admissionData.put("gender", gender);
        admissionData.put("cast", castInput.getText().toString().trim());
        admissionData.put("category", category);
        admissionData.put("motherTongue", motherTongueInput.getText().toString().trim());
        admissionData.put("addressLine1", addressLine1Input.getText().toString().trim());
        admissionData.put("addressLine2", addressLine2Input.getText().toString().trim());
        admissionData.put("state", stateInput.getText().toString().trim());
        admissionData.put("district", districtInput.getText().toString().trim());
        admissionData.put("taluka", talukaInput.getText().toString().trim());
        admissionData.put("pincode", pincodeInput.getText().toString().trim());
        admissionData.put("course", selectedCourse);
        admissionData.put("totalFee", totalFee);
        admissionData.put("installmentAmount", installmentAmount);
        admissionData.put("scholarship", scholarship);
        admissionData.put("status", "complete");
        admissionData.put("timestamp", FieldValue.serverTimestamp());

        // Create batch operation
        WriteBatch batch = db.batch();

        // 1. Save admission form
        batch.set(db.collection("admissionForms").document(userEmail), admissionData);

        // 2. Update user status
        Map<String, Object> userUpdate = new HashMap<>();
        userUpdate.put("status", "complete");
        userUpdate.put("lastUpdate", FieldValue.serverTimestamp());
        batch.update(db.collection("users").document(userEmail), userUpdate);

        // 3. Create fee record
        Map<String, Object> feeData = new HashMap<>();
        feeData.put("course", selectedCourse);
        feeData.put("totalAmount", totalFee);
        feeData.put("paidAmount", 0);
        feeData.put("dueAmount", totalFee);
        feeData.put("installment1Amount", installmentAmount);
        feeData.put("installment2Amount", installmentAmount);
        feeData.put("installment1DueDate", "On admission");
        feeData.put("installment2DueDate", "After 3 months");
        feeData.put("status", "pending");
        feeData.put("createdAt", FieldValue.serverTimestamp());
        batch.set(db.collection("feeDetails").document(userEmail), feeData);

        // Commit batch
        batch.commit()
                .addOnSuccessListener(aVoid -> {
                    // Update local preference
                    getSharedPreferences("APP_PREFS", MODE_PRIVATE)
                            .edit()
                            .putBoolean("ADMISSION_COMPLETE", true)
                            .apply();

                    redirectToDashboard();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Submission failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private String getSelectedRadioText(RadioGroup radioGroup) {
        int selectedId = radioGroup.getCheckedRadioButtonId();
        RadioButton radioButton = findViewById(selectedId);
        return radioButton.getText().toString();
    }

    private void redirectToDashboard() {
        Intent intent = new Intent(this, StudentDashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
