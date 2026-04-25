package com.xuehai.app.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.TextPaint;
import android.util.LruCache;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.xuehai.app.model.Card;

/** Renders consistent themed card art for all card surfaces. */
public final class CardArtHelper {
    private static final LruCache<String, Drawable> CACHE = new LruCache<>(48);

    private CardArtHelper() {
    }

    /** Binds one generated themed illustration to the target image view. */
    public static void bindCardArt(@NonNull ImageView imageView, @NonNull Card card) {
        String cacheKey = card.getId() + "_" + card.getRarity();
        Drawable drawable = CACHE.get(cacheKey);
        if (drawable == null) {
            drawable = buildDrawable(imageView.getContext(), card);
            CACHE.put(cacheKey, drawable);
        }
        imageView.setImageDrawable(drawable);
    }

    private static Drawable buildDrawable(Context context, Card card) {
        int width = 720;
        int height = 960;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        int[] palette = resolvePalette(card.getRarity(), safeParse(card.getId()));
        RectF full = new RectF(0f, 0f, width, height);
        float radius = 52f;

        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setShader(new LinearGradient(0f, 0f, width, height, palette[0], palette[1], Shader.TileMode.CLAMP));
        canvas.drawRoundRect(full, radius, radius, fillPaint);

        Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint.setColor(adjustAlpha(Color.WHITE, 0.16f));
        canvas.drawCircle(width * 0.2f, height * 0.18f, width * 0.18f, glowPaint);
        canvas.drawCircle(width * 0.82f, height * 0.82f, width * 0.22f, glowPaint);

        Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setColor(adjustAlpha(Color.WHITE, 0.26f));
        linePaint.setStrokeWidth(8f);
        canvas.drawLine(width * 0.15f, height * 0.26f, width * 0.85f, height * 0.74f, linePaint);
        canvas.drawCircle(width * 0.5f, height * 0.5f, 12f, linePaint);

        Paint badgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        badgePaint.setColor(adjustAlpha(Color.WHITE, 0.18f));
        RectF badge = new RectF(width - 210f, 54f, width - 54f, 134f);
        canvas.drawRoundRect(badge, 30f, 30f, badgePaint);

        TextPaint rarityPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        rarityPaint.setColor(Color.WHITE);
        rarityPaint.setTextAlign(Paint.Align.CENTER);
        rarityPaint.setTextSize(46f);
        rarityPaint.setFakeBoldText(true);
        canvas.drawText(card.getRarity(), badge.centerX(), 108f, rarityPaint);

        drawMotif(canvas, width, height, safeParse(card.getId()), palette[2]);

        TextPaint titlePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTextAlign(Paint.Align.CENTER);
        titlePaint.setTextSize(108f);
        titlePaint.setFakeBoldText(true);
        canvas.drawText(shortTitle(card.getName()), width / 2f, height * 0.78f, titlePaint);

        TextPaint subPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        subPaint.setColor(adjustAlpha(Color.WHITE, 0.84f));
        subPaint.setTextAlign(Paint.Align.CENTER);
        subPaint.setTextSize(34f);
        canvas.drawText(resolveTagline(card), width / 2f, height * 0.85f, subPaint);

        Paint footerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        footerPaint.setColor(adjustAlpha(Color.BLACK, 0.12f));
        canvas.drawRoundRect(new RectF(42f, height - 150f, width - 42f, height - 56f), 30f, 30f, footerPaint);

        TextPaint footerTextPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        footerTextPaint.setColor(Color.WHITE);
        footerTextPaint.setTextSize(32f);
        footerTextPaint.setFakeBoldText(true);
        footerTextPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(card.getName(), width / 2f, height - 94f, footerTextPaint);

        return new BitmapDrawable(context.getResources(), bitmap);
    }

    private static void drawMotif(Canvas canvas, int width, int height, int id, int accentColor) {
        Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        accentPaint.setColor(accentColor);
        accentPaint.setStyle(Paint.Style.FILL);

        Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setColor(adjustAlpha(Color.WHITE, 0.92f));
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(14f);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);

        float centerX = width / 2f;
        float centerY = height * 0.38f;
        canvas.drawCircle(centerX, centerY, 170f, accentPaint);

        switch (id % 6) {
            case 0:
                drawBook(canvas, centerX, centerY, strokePaint);
                break;
            case 1:
                drawTower(canvas, centerX, centerY, strokePaint);
                break;
            case 2:
                drawStar(canvas, centerX, centerY, strokePaint);
                break;
            case 3:
                drawFlask(canvas, centerX, centerY, strokePaint);
                break;
            case 4:
                drawMoon(canvas, centerX, centerY, strokePaint);
                break;
            default:
                drawCrown(canvas, centerX, centerY, strokePaint);
                break;
        }
    }

    private static void drawBook(Canvas canvas, float centerX, float centerY, Paint paint) {
        RectF left = new RectF(centerX - 100f, centerY - 82f, centerX - 8f, centerY + 82f);
        RectF right = new RectF(centerX + 8f, centerY - 82f, centerX + 100f, centerY + 82f);
        canvas.drawRoundRect(left, 18f, 18f, paint);
        canvas.drawRoundRect(right, 18f, 18f, paint);
        canvas.drawLine(centerX, centerY - 88f, centerX, centerY + 88f, paint);
    }

    private static void drawTower(Canvas canvas, float centerX, float centerY, Paint paint) {
        RectF body = new RectF(centerX - 56f, centerY - 98f, centerX + 56f, centerY + 92f);
        canvas.drawRoundRect(body, 18f, 18f, paint);
        canvas.drawLine(centerX - 80f, centerY + 92f, centerX + 80f, centerY + 92f, paint);
        canvas.drawLine(centerX - 56f, centerY - 98f, centerX, centerY - 140f, paint);
        canvas.drawLine(centerX + 56f, centerY - 98f, centerX, centerY - 140f, paint);
    }

    private static void drawStar(Canvas canvas, float centerX, float centerY, Paint paint) {
        Path path = new Path();
        for (int index = 0; index < 10; index++) {
            double angle = Math.toRadians(-90 + index * 36);
            float radius = index % 2 == 0 ? 110f : 46f;
            float x = centerX + (float) (Math.cos(angle) * radius);
            float y = centerY + (float) (Math.sin(angle) * radius);
            if (index == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        path.close();
        canvas.drawPath(path, paint);
    }

    private static void drawFlask(Canvas canvas, float centerX, float centerY, Paint paint) {
        Path path = new Path();
        path.moveTo(centerX - 36f, centerY - 122f);
        path.lineTo(centerX + 36f, centerY - 122f);
        path.lineTo(centerX + 16f, centerY - 28f);
        path.lineTo(centerX + 88f, centerY + 98f);
        path.lineTo(centerX - 88f, centerY + 98f);
        path.lineTo(centerX - 16f, centerY - 28f);
        path.close();
        canvas.drawPath(path, paint);
        canvas.drawLine(centerX - 56f, centerY + 18f, centerX + 56f, centerY + 18f, paint);
    }

    private static void drawMoon(Canvas canvas, float centerX, float centerY, Paint paint) {
        canvas.drawCircle(centerX - 20f, centerY - 6f, 86f, paint);
        Paint erasePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        erasePaint.setColor(Color.WHITE);
        erasePaint.setAlpha(0);
        erasePaint.setStyle(Paint.Style.STROKE);
        erasePaint.setStrokeWidth(96f);
        canvas.drawCircle(centerX + 36f, centerY - 26f, 60f, erasePaint);
        canvas.drawArc(new RectF(centerX - 108f, centerY - 94f, centerX + 68f, centerY + 94f), 110f, 245f, false, paint);
    }

    private static void drawCrown(Canvas canvas, float centerX, float centerY, Paint paint) {
        Path path = new Path();
        path.moveTo(centerX - 112f, centerY + 72f);
        path.lineTo(centerX - 82f, centerY - 28f);
        path.lineTo(centerX - 24f, centerY + 14f);
        path.lineTo(centerX, centerY - 92f);
        path.lineTo(centerX + 24f, centerY + 14f);
        path.lineTo(centerX + 82f, centerY - 28f);
        path.lineTo(centerX + 112f, centerY + 72f);
        path.close();
        canvas.drawPath(path, paint);
        canvas.drawLine(centerX - 118f, centerY + 72f, centerX + 118f, centerY + 72f, paint);
    }

    private static int[] resolvePalette(String rarity, int id) {
        switch (rarity) {
            case "R":
                return new int[]{shade(id, 0xFF70B7FF, 0), shade(id, 0xFF3D7FE4, 1), 0x3378D7FF};
            case "SR":
                return new int[]{shade(id, 0xFFC987FF, 0), shade(id, 0xFF8A56DD, 1), 0x33D4A8FF};
            case "SSR":
                return new int[]{shade(id, 0xFFFFC76B, 0), shade(id, 0xFFF08A24, 1), 0x33FFF3C4};
            case "SSS":
                return new int[]{shade(id, 0xFFFF8EA1, 0), shade(id, 0xFFD64475, 1), 0x33FFE3A5};
            default:
                return new int[]{shade(id, 0xFF9CC2FF, 0), shade(id, 0xFF5E8FE3, 1), 0x33FFFFFF};
        }
    }

    private static int shade(int id, int color, int offset) {
        int delta = ((id + 1) * (offset + 3) * 7) % 28 - 14;
        int red = clamp(Color.red(color) + delta);
        int green = clamp(Color.green(color) + delta);
        int blue = clamp(Color.blue(color) + delta);
        return Color.argb(255, red, green, blue);
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private static int safeParse(String rawId) {
        try {
            return Integer.parseInt(rawId);
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    private static String shortTitle(String name) {
        if (name == null || name.isEmpty()) {
            return "学海";
        }
        return name.length() <= 2 ? name : name.substring(0, 2);
    }

    private static String resolveTagline(Card card) {
        if (card.getFocus() >= card.getWill() && card.getFocus() >= card.getWisdom()) {
            return "专注系角色卡";
        }
        if (card.getWill() >= card.getWisdom()) {
            return "意志系角色卡";
        }
        return "智识系角色卡";
    }

    private static int adjustAlpha(int color, float factor) {
        return Color.argb(Math.round(Color.alpha(color) * factor), Color.red(color), Color.green(color), Color.blue(color));
    }
}