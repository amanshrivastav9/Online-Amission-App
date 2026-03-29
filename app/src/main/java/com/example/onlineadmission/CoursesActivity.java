package com.example.onlineadmission;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class CoursesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_courses);

        // Initialize card views
        CardView bcaCard = findViewById(R.id.bcaCard);
        CardView bscCard = findViewById(R.id.bscCard);
        CardView bcomCard = findViewById(R.id.bcomCard);
        CardView bbaCard = findViewById(R.id.bbaCard);

        // Set click listeners for each course card
        bcaCard.setOnClickListener(v -> showCourseDialog(
                "BCA",
                "Bachelor of Computer Applications",
                "3 Years",
                "Programming, Database Management, Web Development, Software Engineering",
                "#BB86FC" // purple color
        ));

        bscCard.setOnClickListener(v -> showCourseDialog(
                "BSc",
                "Bachelor of Science",
                "3 Years",
                "Physics, Chemistry, Mathematics, Biology, Computer Science",
                "#03DAC5" // teal color
        ));

        bcomCard.setOnClickListener(v -> showCourseDialog(
                "BCom",
                "Bachelor of Commerce",
                "3 Years",
                "Accounting, Economics, Business Studies, Finance, Taxation",
                "#4CAF50" // green color
        ));

        bbaCard.setOnClickListener(v -> showCourseDialog(
                "BBA",
                "Bachelor of Business Administration",
                "3 Years",
                "Management, Marketing, HR, Business Communication, Entrepreneurship",
                "#FF9800" // orange color
        ));
    }

    private void showCourseDialog(String courseCode, String fullName,
                                  String duration, String subjects, String color) {
        // Create dialog
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);

        // Create main layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundResource(R.drawable.dialog_background);
        mainLayout.setPadding(0, 0, 0, 16);

        // Create header view
        View header = new View(this);
        header.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dpToPx(60)));
        header.setBackgroundColor(Color.parseColor(color));

        // Create course code TextView
        TextView tvCourseCode = new TextView(this);
        tvCourseCode.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        tvCourseCode.setText(courseCode);
        tvCourseCode.setTextSize(24);
        tvCourseCode.setTextColor(Color.WHITE);
        tvCourseCode.setTypeface(null, android.graphics.Typeface.BOLD);
        tvCourseCode.setGravity(Gravity.CENTER);

        // Position course code over header
        LinearLayout headerLayout = new LinearLayout(this);
        headerLayout.setOrientation(LinearLayout.VERTICAL);
        headerLayout.addView(header);
        headerLayout.addView(tvCourseCode);
        tvCourseCode.setTranslationY(-dpToPx(30)); // Move up to center in header

        // Create content layout
        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(16, dpToPx(40), 16, 16);

        // Create full name TextView
        TextView tvFullName = new TextView(this);
        tvFullName.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        tvFullName.setText(fullName);
        tvFullName.setTextSize(18);
        tvFullName.setPadding(0, 0, 0, 8);

        // Create duration TextView
        TextView tvDuration = new TextView(this);
        tvDuration.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        tvDuration.setText("Duration: " + duration);
        tvDuration.setTextSize(16);
        tvDuration.setPadding(0, 8, 0, 8);

        // Create subjects TextView
        TextView tvSubjects = new TextView(this);
        tvSubjects.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        tvSubjects.setText("Subjects: " + subjects);
        tvSubjects.setTextSize(16);
        tvSubjects.setPadding(0, 8, 0, 16);

        // Create close button
        Button btnClose = new Button(this);
        btnClose.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        btnClose.setText("Close");
        btnClose.setOnClickListener(v -> dialog.dismiss());

        // Add views to content layout
        contentLayout.addView(tvFullName);
        contentLayout.addView(tvDuration);
        contentLayout.addView(tvSubjects);
        contentLayout.addView(btnClose);

        // Add all views to main layout
        mainLayout.addView(headerLayout);
        mainLayout.addView(contentLayout);

        // Set dialog content
        dialog.setContentView(mainLayout);

        // Set dialog window properties
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setGravity(Gravity.CENTER);

        // Show dialog
        dialog.show();
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}