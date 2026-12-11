package com.prasthaan.dusterai;

import android.app.Activity;
import android.os.Build;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * In-app reporting of offensive AI-generated content (Google Play AI-Generated Content policy).
 * Reports are stored in the Firestore "reports" collection; users never leave the app.
 */
public final class ReportHelper {

    private static final String COLLECTION = "reports";

    private static final String[] REASONS = {
            "Offensive or hateful",
            "Sexual or explicit",
            "Violent or graphic",
            "Misleading or impersonation",
            "Other"
    };

    private ReportHelper() {
    }

    /**
     * Shows the report dialog for a generated result.
     *
     * @param feature   feature that produced the result, e.g. "Enhance 2X" or "Restore image"
     * @param imageUrls URLs of the generated image(s) being reported; null entries are ignored
     */
    public static void showReportDialog(Activity activity, String feature, List<String> imageUrls) {
        final int[] selected = {-1};

        EditText comment = new EditText(activity);
        comment.setHint("Tell us more (optional)");
        comment.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        comment.setMaxLines(4);
        FrameLayout container = new FrameLayout(activity);
        int pad = (int) (20 * activity.getResources().getDisplayMetrics().density);
        container.setPadding(pad, 0, pad, 0);
        container.addView(comment, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Report this result")
                .setSingleChoiceItems(REASONS, -1, (d, which) -> selected[0] = which)
                .setView(container)
                .setPositiveButton("Submit", null) // set below so the dialog stays open without a reason
                .setNegativeButton("Cancel", (d, which) -> d.dismiss())
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (selected[0] < 0) {
                Toast.makeText(activity, "Please choose a reason", Toast.LENGTH_SHORT).show();
                return;
            }
            submit(activity, feature, imageUrls, REASONS[selected[0]], comment.getText().toString().trim());
            dialog.dismiss();
        }));

        dialog.show();
    }

    private static void submit(Activity activity, String feature, List<String> imageUrls,
                               String reason, String comment) {
        List<String> urls = new ArrayList<>();
        if (imageUrls != null) {
            for (String url : imageUrls) {
                if (url != null && !url.isEmpty()) urls.add(url);
            }
        }

        Map<String, Object> report = new HashMap<>();
        report.put("feature", feature != null ? feature : "unknown");
        report.put("reason", reason);
        report.put("comment", comment);
        report.put("imageUrls", urls);
        report.put("appVersion", appVersion(activity));
        report.put("androidSdk", Build.VERSION.SDK_INT);
        report.put("status", "open");
        report.put("createdAt", FieldValue.serverTimestamp());

        // Firestore queues the write offline and syncs later, so confirm right away.
        FirebaseFirestore.getInstance().collection(COLLECTION).add(report)
                .addOnSuccessListener(ref -> android.util.Log.d("ReportHelper", "Report saved: " + ref.getId()))
                .addOnFailureListener(e -> android.util.Log.e("ReportHelper", "Report failed to save", e));
        Toast.makeText(activity, "Thanks for reporting. We'll review this content.", Toast.LENGTH_LONG).show();
    }

    private static String appVersion(Activity activity) {
        try {
            android.content.pm.PackageInfo info =
                    activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            return info.versionName;
        } catch (Exception e) {
            return "unknown";
        }
    }
}
