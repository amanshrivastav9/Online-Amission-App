package com.example.onlineadmission;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.HashMap;

public class ReceiptActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receipt);

        // Get receipt data from intent
        HashMap<String, String> receiptData = (HashMap<String, String>) getIntent().getSerializableExtra("receiptData");

        // Initialize views
        TextView receiptId = findViewById(R.id.receiptId);
        TextView studentName = findViewById(R.id.studentName);
        TextView course = findViewById(R.id.course);
        TextView installment = findViewById(R.id.installment);
        TextView amount = findViewById(R.id.amount);
        TextView paymentDate = findViewById(R.id.paymentDate);
        TextView paymentMethod = findViewById(R.id.paymentMethod);
        Button doneButton = findViewById(R.id.doneButton);

        // Populate views
        receiptId.setText("Receipt #: " + receiptData.get("paymentId"));
        studentName.setText("Student: " + receiptData.get("studentName"));
        course.setText("Course: " + receiptData.get("course"));
        installment.setText("Installment: " + receiptData.get("installment"));
        amount.setText("Amount: " + receiptData.get("amount"));
        paymentDate.setText("Date: " + receiptData.get("paymentDate"));
        paymentMethod.setText("Method: " + receiptData.get("paymentMethod"));

        doneButton.setOnClickListener(v -> finish());
    }
}