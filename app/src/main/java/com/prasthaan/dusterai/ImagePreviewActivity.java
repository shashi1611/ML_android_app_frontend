package com.prasthaan.dusterai;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;

import java.io.File;

public class ImagePreviewActivity extends AppCompatActivity {
    ImageView fullImageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_image_preview);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        fullImageView = findViewById(R.id.fullImageView);

        // Get image path from intent
        String imagePath = getIntent().getStringExtra("imagePath");

        if (imagePath != null) {
            Glide.with(this)
                    .load(new File(imagePath))
                    .into(fullImageView);
        }

        findViewById(R.id.preview_close).setOnClickListener(v -> finish());

        // In-app reporting of offensive AI-generated content (Play AI-Generated Content policy)
        findViewById(R.id.preview_report).setOnClickListener(v ->
                ReportHelper.showReportDialog(this, "History",
                        java.util.Collections.singletonList(
                                "local:" + (imagePath != null ? new File(imagePath).getName() : "unknown"))));
    }
}