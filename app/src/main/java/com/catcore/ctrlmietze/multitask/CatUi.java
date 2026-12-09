package com.catcore.ctrlmietze.multitask;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class CatUi {
    public static final int BG = 0xFF000000;
    public static final int SURFACE = 0xFF131117;
    public static final int SURFACE_2 = 0xFF1D1924;
    public static final int SURFACE_3 = 0xFF282230;
    public static final int TEXT = 0xFFF6F2FA;
    public static final int MUTED = 0xFFBFB5C9;
    public static final int ACCENT = 0xFFCDB5FF;
    public static final int ACCENT_2 = 0xFFB398EF;
    public static final int GOOD = 0xFFA3E1BF;
    public static final int WARN = 0xFFF0CA8A;
    public static final int BAD = 0xFFFFABB9;

    public static final int LINE = 0xFF302938;
    public static final int ON_ACCENT = 0xFF221434;

    private CatUi() {}

    public static void applyWindow(Activity activity) {
        Window w = activity.getWindow();
        w.setStatusBarColor(BG);
        w.setNavigationBarColor(BG);
    }

    public static GradientDrawable background() {
        GradientDrawable d = new GradientDrawable();
        d.setColor(BG);
        return d;
    }

    public static GradientDrawable hero(Activity a) {
        return stroke(a, SURFACE_2, 20, LINE);
    }

    public static GradientDrawable dashboard(Activity a) {
        return hero(a);
    }

    /** Apply system-bar and keyboard padding to edge-to-edge screens without accumulating it. */
    public static void applyInsets(View view, boolean includeKeyboard) {
        final int left = view.getPaddingLeft(), top = view.getPaddingTop();
        final int right = view.getPaddingRight(), bottom = view.getPaddingBottom();
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            int types = androidx.core.view.WindowInsetsCompat.Type.systemBars()
                    | androidx.core.view.WindowInsetsCompat.Type.displayCutout();
            if (includeKeyboard) types |= androidx.core.view.WindowInsetsCompat.Type.ime();
            androidx.core.graphics.Insets spacing = insets.getInsets(types);
            v.setPadding(left + spacing.left, top + spacing.top,
                    right + spacing.right, bottom + spacing.bottom);
            return insets;
        });
        androidx.core.view.ViewCompat.requestApplyInsets(view);
    }

    public static GradientDrawable shape(Activity a, int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(a, radius));
        return d;
    }

    public static GradientDrawable stroke(Activity a, int color, int radius, int stroke) {
        GradientDrawable d = shape(a, color, radius);
        d.setStroke(dp(a, 1), stroke);
        return d;
    }

    public static TextView text(Activity a, String value, int sp, int color, boolean bold) {
        TextView t = new TextView(a);
        t.setText(value);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        else t.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        return t;
    }

    public static TextView pill(Activity a, String value, int color) {
        TextView t = text(a, value, 11, TEXT, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(a, 10), 0, dp(a, 10), 0);
        t.setBackground(shape(a, color, 999));
        t.setMinHeight(dp(a, 30));
        return t;
    }

    public static Button primaryButton(Activity a, String label) {
        Button b = new Button(a);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(android.content.res.ColorStateList.valueOf(ON_ACCENT));
        b.setTextSize(15);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(a, 52));
        b.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x33221434),
                shape(a, ACCENT, 16), null));
        b.setStateListAnimator(null);
        return b;
    }

    public static Button secondaryButton(Activity a, String label) {
        Button b = new Button(a);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(TEXT);
        b.setTextSize(14);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(a, 48));
        b.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x33CDB5FF),
                stroke(a, SURFACE, 16, LINE), null));
        b.setStateListAnimator(null);
        return b;
    }

    public static LinearLayout card(Activity a) {
        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(a, 16), dp(a, 15), dp(a, 16), dp(a, 15));
        card.setBackground(stroke(a, SURFACE, 16, LINE));
        return card;
    }

    public static TextView section(Activity a, String value) {
        TextView t = text(a, value, 12, ACCENT, true);
        t.setLetterSpacing(0.025f);
        return t;
    }

    public static LinearLayout.LayoutParams cardParams(Activity a) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(a, 10);
        return p;
    }

    public static int dp(Activity a, int value) {
        return Math.round(value * a.getResources().getDisplayMetrics().density);
    }

    public static void pressScale(View v) {
        v.setOnTouchListener((view, event) -> {
            switch (event.getActionMasked()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    view.animate().scaleX(0.985f).scaleY(0.985f).setDuration(80).start();
                    break;
                case android.view.MotionEvent.ACTION_CANCEL:
                case android.view.MotionEvent.ACTION_UP:
                    view.animate().scaleX(1f).scaleY(1f).setDuration(110).start();
                    break;
            }
            return false;
        });
    }
}
