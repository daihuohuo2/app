package com.xuehai.app;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.xuehai.app.model.Constants;
import com.xuehai.app.model.TreeHoleEntry;
import com.xuehai.app.util.TreeHoleHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Activity that renders a monthly tree hole summary and exports it as an image. */
public class TreeHoleSummaryActivity extends AppCompatActivity {
    private final Calendar calendar = Calendar.getInstance();
    private TextView tvSummaryTitle;
    private TextView tvSummaryCountValue;
    private TextView tvSummaryMoodValue;
    private TextView tvSummaryLongestValue;
    private TextView tvSummaryFooter;
    private ImageView imgSummaryChart;
    private LinearLayout layoutSummaryTimeline;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tree_hole_summary);
        bindViews();
        findViewById(R.id.btn_back_summary).setOnClickListener(v -> finish());
        findViewById(R.id.btn_prev_month).setOnClickListener(v -> {
            calendar.add(Calendar.MONTH, -1);
            renderMonth();
        });
        findViewById(R.id.btn_next_month).setOnClickListener(v -> {
            calendar.add(Calendar.MONTH, 1);
            renderMonth();
        });
        ((MaterialButton) findViewById(R.id.btn_save_summary_image)).setOnClickListener(v -> saveSummaryImage());
        calendar.add(Calendar.MONTH, -1);
        renderMonth();
    }

    /** Finds all view references. */
    private void bindViews() {
        tvSummaryTitle = findViewById(R.id.tv_summary_title);
        tvSummaryCountValue = findViewById(R.id.tv_summary_count_value);
        tvSummaryMoodValue = findViewById(R.id.tv_summary_mood_value);
        tvSummaryLongestValue = findViewById(R.id.tv_summary_longest_value);
        tvSummaryFooter = findViewById(R.id.tv_summary_footer);
        imgSummaryChart = findViewById(R.id.img_summary_chart);
        layoutSummaryTimeline = findViewById(R.id.layout_summary_timeline);
    }

    /** Renders the selected month statistics, chart and timeline. */
    private void renderMonth() {
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        List<TreeHoleEntry> entries = TreeHoleHelper.getEntriesByMonth(this, year, month);
        TreeHoleHelper.MonthlyStats stats = TreeHoleHelper.getMonthlyStats(this, year, month);
        tvSummaryTitle.setText(year + " 年 " + month + " 月树洞总结");
        tvSummaryCountValue.setText(String.valueOf(stats.count));
        tvSummaryMoodValue.setText(stats.mostFrequentMood);
        tvSummaryLongestValue.setText(stats.longestLength + " 字");
        tvSummaryFooter.setText(TreeHoleHelper.getRandomSummaryQuote());
        imgSummaryChart.setImageBitmap(createChart(stats.distribution));
        renderTimeline(entries);
        TreeHoleHelper.markSummaryViewed(this, year, month);
    }

    /** Builds a simple mood bar chart bitmap. */
    private Bitmap createChart(Map<String, Integer> distribution) {
        int width = 1000;
        int height = 520;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(ContextCompat.getColor(this, R.color.card_bg));
        Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(ContextCompat.getColor(this, R.color.text_primary));
        textPaint.setTextSize(28f);
        Paint guidePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        guidePaint.setColor(ContextCompat.getColor(this, R.color.border));
        guidePaint.setStrokeWidth(2f);
        int max = 1;
        for (Integer value : distribution.values()) {
            max = Math.max(max, value);
        }
        int chartBottom = 400;
        int barWidth = 80;
        int gap = 30;
        int startX = 70;
        canvas.drawText("本月心情分布", 70, 60, textPaint);
        for (int i = 0; i < 4; i++) {
            float y = chartBottom - i * 80;
            canvas.drawLine(60, y, width - 40, y, guidePaint);
        }
        for (int i = 0; i < Constants.MOODS.length; i++) {
            int count = distribution.containsKey(Constants.MOODS[i]) ? distribution.get(Constants.MOODS[i]) : 0;
            int barHeight = (int) ((count / (float) max) * 240f);
            int left = startX + i * (barWidth + gap);
            RectF rect = new RectF(left, chartBottom - barHeight, left + barWidth, chartBottom);
            barPaint.setColor(resolveMoodColor(i));
            canvas.drawRoundRect(rect, 18f, 18f, barPaint);
            canvas.drawText(Constants.MOOD_EMOJIS[i], left + 12, 450, textPaint);
            canvas.drawText(String.valueOf(count), left + 20, chartBottom - barHeight - 12, textPaint);
        }
        return bitmap;
    }

    /** Rebuilds the text timeline section. */
    private void renderTimeline(List<TreeHoleEntry> entries) {
        layoutSummaryTimeline.removeAllViews();
        if (entries.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("这个月还没有树洞记录");
            empty.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            layoutSummaryTimeline.addView(empty);
            return;
        }
        int count = Math.min(entries.size(), 5);
        for (int i = 0; i < count; i++) {
            TreeHoleEntry entry = entries.get(i);
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.topMargin = i == 0 ? 0 : 12;
            card.setLayoutParams(params);
            card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.card_bg));
            LinearLayout content = new LinearLayout(this);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(24, 20, 24, 20);
            TextView title = new TextView(this);
            title.setText(entry.getDate() + " · " + entry.getMood());
            title.setTextColor(ContextCompat.getColor(this, R.color.primary));
            title.setTextSize(15f);
            TextView body = new TextView(this);
            body.setText(entry.getContent());
            body.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            body.setTextSize(14f);
            body.setPadding(0, 10, 0, 0);
            content.addView(title);
            content.addView(body);
            card.addView(content);
            layoutSummaryTimeline.addView(card);
        }
    }

    /** Saves the current summary root as a PNG file in app-specific pictures. */
    private void saveSummaryImage() {
        View root = findViewById(R.id.layout_summary_root);
        Bitmap bitmap = Bitmap.createBitmap(root.getWidth(), root.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        root.draw(canvas);
        File directory = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "summary");
        if (!directory.exists() && !directory.mkdirs()) {
            Toast.makeText(this, "无法创建保存目录", Toast.LENGTH_SHORT).show();
            return;
        }
        File file = new File(directory, "xuehai-summary-" + new SimpleDateFormat("yyyyMM", Locale.getDefault()).format(calendar.getTime()) + ".png");
        try (FileOutputStream outputStream = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
            Toast.makeText(this, "已保存到 " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Toast.makeText(this, "保存失败", Toast.LENGTH_SHORT).show();
        }
    }

    /** Returns the configured mood color by index. */
    private int resolveMoodColor(int index) {
        switch (index) {
            case 1:
                return ContextCompat.getColor(this, R.color.mood_sad);
            case 2:
                return ContextCompat.getColor(this, R.color.mood_anxious);
            case 3:
                return ContextCompat.getColor(this, R.color.mood_calm);
            case 4:
                return ContextCompat.getColor(this, R.color.mood_angry);
            case 5:
                return ContextCompat.getColor(this, R.color.mood_confused);
            case 6:
                return ContextCompat.getColor(this, R.color.mood_touched);
            case 7:
                return ContextCompat.getColor(this, R.color.mood_lonely);
            default:
                return ContextCompat.getColor(this, R.color.mood_happy);
        }
    }
}
