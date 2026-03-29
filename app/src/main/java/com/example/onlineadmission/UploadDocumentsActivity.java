package com.example.onlineadmission;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import java.util.HashMap;
import java.util.Map;

public class UploadDocumentsActivity extends AppCompatActivity {

    // Request codes
    private static final int PICK_PHOTO_REQUEST = 1;
    private static final int PICK_SIGNATURE_REQUEST = 2;
    private static final int PICK_AADHAR_FRONT_REQUEST = 3;
    private static final int PICK_AADHAR_BACK_REQUEST = 4;
    private static final int PICK_RESULT_REQUEST = 5;

    // UI Elements
    private ScrollView uploadFormContainer, documentViewerContainer;
    private ProgressBar progressBar;
    private Button viewDocumentsBtn;

    // Upload views
    private ImageView photoPreview, signaturePreview, aadharFrontPreview, aadharBackPreview, resultPreview;

    // View document views
    private ImageView photoView, signatureView, aadharFrontView, aadharBackView, resultView;

    // Firebase
    private FirebaseFirestore db;
    private StorageReference storageRef;
    private String userEmail;

    // URIs
    private Uri photoUri, signatureUri, aadharFrontUri, aadharBackUri, resultUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_documents);

        // Initialize Firebase
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        userEmail = user.getEmail();
        db = FirebaseFirestore.getInstance();
        storageRef = FirebaseStorage.getInstance().getReference("student_documents");

        initializeViews();
        setupClickListeners();
        checkExistingDocuments();
    }

    private void initializeViews() {
        // Containers
        uploadFormContainer = findViewById(R.id.uploadFormContainer);
        documentViewerContainer = findViewById(R.id.documentViewerContainer);
        progressBar = findViewById(R.id.progressBar);
        viewDocumentsBtn = findViewById(R.id.viewDocumentsBtn);

        // Upload previews
        photoPreview = findViewById(R.id.photoPreview);
        signaturePreview = findViewById(R.id.signaturePreview);
        aadharFrontPreview = findViewById(R.id.aadharFrontPreview);
        aadharBackPreview = findViewById(R.id.aadharBackPreview);
        resultPreview = findViewById(R.id.resultPreview);

        // Document views
        photoView = findViewById(R.id.photoView);
        signatureView = findViewById(R.id.signatureView);
        aadharFrontView = findViewById(R.id.aadharFrontView);
        aadharBackView = findViewById(R.id.aadharBackView);
        resultView = findViewById(R.id.resultView);
    }

    private void setupClickListeners() {
        // View documents button
        viewDocumentsBtn.setOnClickListener(v -> showDocumentViewer());

        // Upload buttons
        findViewById(R.id.uploadPhotoBtn).setOnClickListener(v -> openFilePicker(PICK_PHOTO_REQUEST));
        findViewById(R.id.uploadSignatureBtn).setOnClickListener(v -> openFilePicker(PICK_SIGNATURE_REQUEST));
        findViewById(R.id.uploadAadharFrontBtn).setOnClickListener(v -> openFilePicker(PICK_AADHAR_FRONT_REQUEST));
        findViewById(R.id.uploadAadharBackBtn).setOnClickListener(v -> openFilePicker(PICK_AADHAR_BACK_REQUEST));
        findViewById(R.id.uploadResultBtn).setOnClickListener(v -> openFilePicker(PICK_RESULT_REQUEST));

        // Submit button
        findViewById(R.id.submitDocumentsBtn).setOnClickListener(v -> {
            if (validateDocuments()) {
                uploadAllDocuments();
            }
        });
    }

    private void openFilePicker(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(intent, requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri fileUri = data.getData();
            switch (requestCode) {
                case PICK_PHOTO_REQUEST:
                    photoUri = fileUri;
                    photoPreview.setImageURI(photoUri);
                    break;
                case PICK_SIGNATURE_REQUEST:
                    signatureUri = fileUri;
                    signaturePreview.setImageURI(signatureUri);
                    break;
                case PICK_AADHAR_FRONT_REQUEST:
                    aadharFrontUri = fileUri;
                    aadharFrontPreview.setImageURI(aadharFrontUri);
                    break;
                case PICK_AADHAR_BACK_REQUEST:
                    aadharBackUri = fileUri;
                    aadharBackPreview.setImageURI(aadharBackUri);
                    break;
                case PICK_RESULT_REQUEST:
                    resultUri = fileUri;
                    resultPreview.setImageURI(resultUri);
                    break;
            }
        }
    }

    private boolean validateDocuments() {
        if (photoUri == null) {
            showError("Please upload passport photo");
            return false;
        }
        if (signatureUri == null) {
            showError("Please upload signature");
            return false;
        }
        if (aadharFrontUri == null || aadharBackUri == null) {
            showError("Please upload both sides of Aadhar card");
            return false;
        }
        if (resultUri == null) {
            showError("Please upload your last exam result");
            return false;
        }
        return true;
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void uploadAllDocuments() {
        progressBar.setVisibility(View.VISIBLE);

        Map<String, Object> documents = new HashMap<>();

        uploadDocument(photoUri, "photo", url -> {
            documents.put("photoUrl", url);
            uploadDocument(signatureUri, "signature", url2 -> {
                documents.put("signatureUrl", url2);
                uploadDocument(aadharFrontUri, "aadhar_front", url3 -> {
                    documents.put("aadharFrontUrl", url3);
                    uploadDocument(aadharBackUri, "aadhar_back", url4 -> {
                        documents.put("aadharBackUrl", url4);
                        uploadDocument(resultUri, "result", url5 -> {
                            documents.put("resultUrl", url5);
                            saveDocumentReferences(documents);
                        });
                    });
                });
            });
        });
    }

    private void uploadDocument(Uri fileUri, String docType, UploadCallback callback) {
        if (fileUri == null) {
            Toast.makeText(this, "No file selected for " + docType, Toast.LENGTH_SHORT).show();
            return;
        }

        StorageReference fileRef = storageRef.child(userEmail + "/" + docType + ".jpg");
        fileRef.putFile(fileUri)
                .addOnSuccessListener(taskSnapshot ->
                        fileRef.getDownloadUrl().addOnSuccessListener(uri ->
                                callback.onComplete(uri.toString())
                        )
                )
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void saveDocumentReferences(Map<String, Object> documents) {
        documents.put("userId", userEmail);
        documents.put("uploadedAt", FieldValue.serverTimestamp());
        documents.put("status", "complete");

        db.collection("student_documents")
                .document(userEmail)
                .set(documents)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        uploadFormContainer.setVisibility(View.GONE);
                        viewDocumentsBtn.setVisibility(View.VISIBLE);
                        loadDocumentUrls(documents);
                        Toast.makeText(this, "Documents uploaded successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Failed to save documents", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void checkExistingDocuments() {
        progressBar.setVisibility(View.VISIBLE);
        db.collection("student_documents")
                .document(userEmail)
                .get()
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                        String status = task.getResult().getString("status");
                        if ("complete".equals(status)) {
                            uploadFormContainer.setVisibility(View.GONE);
                            viewDocumentsBtn.setVisibility(View.VISIBLE);
                            loadDocumentUrls(task.getResult().getData());
                        }
                    }
                });
    }

    private void loadDocumentUrls(Map<String, Object> documents) {
        Glide.with(this).load(documents.get("photoUrl")).into(photoView);
        Glide.with(this).load(documents.get("signatureUrl")).into(signatureView);
        Glide.with(this).load(documents.get("aadharFrontUrl")).into(aadharFrontView);
        Glide.with(this).load(documents.get("aadharBackUrl")).into(aadharBackView);
        Glide.with(this).load(documents.get("resultUrl")).into(resultView);
    }

    private void showDocumentViewer() {
        uploadFormContainer.setVisibility(View.GONE);
        documentViewerContainer.setVisibility(View.VISIBLE);
        viewDocumentsBtn.setVisibility(View.GONE);
    }

    @Override
    public void onBackPressed() {
        if (documentViewerContainer.getVisibility() == View.VISIBLE) {
            documentViewerContainer.setVisibility(View.GONE);
            viewDocumentsBtn.setVisibility(View.VISIBLE);
        } else {
            super.onBackPressed();
        }
    }

    interface UploadCallback {
        void onComplete(String url);
    }
}