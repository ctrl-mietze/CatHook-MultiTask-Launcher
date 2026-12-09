package com.catcore.ctrlmietze.multitask;

import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.catcore.ctrlmietze.multitask.window.WindowFramework;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class AppAdapter extends RecyclerView.Adapter<AppAdapter.Holder> {
    private final AppStarterActivity activity;
    private final List<AppEntry> all;
    private final List<AppEntry> shown = new ArrayList<>();

    AppAdapter(AppStarterActivity activity, List<AppEntry> apps) {
        this.activity = activity;
        this.all = apps;
        shown.addAll(apps);
    }

    void replaceAll(List<AppEntry> apps) {
        all.clear();
        all.addAll(apps);
        shown.clear();
        shown.addAll(apps);
        notifyDataSetChanged();
    }

    void filter(String query) {
        shown.clear();
        String text = query.trim().toLowerCase(Locale.ROOT);
        for (AppEntry app : all) {
            if (text.isEmpty()
                    || app.label.toLowerCase(Locale.ROOT).contains(text)
                    || app.packageName.toLowerCase(Locale.ROOT).contains(text)) {
                shown.add(app);
            }
        }
        notifyDataSetChanged();
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup parent, int viewType) {
        LinearLayout row = CatUi.card(activity);
        android.content.res.Configuration config = activity.getResources().getConfiguration();
        boolean stackControls = config.screenWidthDp < 360 || config.fontScale >= 1.3f;
        row.setOrientation(stackControls ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        row.setGravity(stackControls ? Gravity.NO_GRAVITY : Gravity.CENTER_VERTICAL);
        row.setPadding(dp(13), dp(11), dp(10), dp(11));

        RecyclerView.LayoutParams params = new RecyclerView.LayoutParams(-1, -2);
        params.topMargin = dp(5);
        params.bottomMargin = dp(5);
        row.setLayoutParams(params);

        LinearLayout identity = new LinearLayout(activity);
        identity.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(identity, stackControls
                ? new LinearLayout.LayoutParams(-1, -2)
                : new LinearLayout.LayoutParams(0, -2, 1));

        ImageView icon = new ImageView(activity);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        identity.addView(icon, new LinearLayout.LayoutParams(dp(40), dp(40)));

        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, -2, 1);
        labelParams.leftMargin = dp(12);
        labelParams.rightMargin = dp(8);
        identity.addView(labels, labelParams);

        TextView name = CatUi.text(activity, "", 15, CatUi.TEXT, true);
        name.setMaxLines(stackControls ? 2 : 1);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        labels.addView(name);

        TextView packageName = CatUi.text(activity, "", 12, CatUi.MUTED, false);
        packageName.setSingleLine(true);
        packageName.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams packageParams = new LinearLayout.LayoutParams(-1, -2);
        packageParams.topMargin = dp(3);
        labels.addView(packageName, packageParams);

        LinearLayout controls = new LinearLayout(activity);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams controlsParams = new LinearLayout.LayoutParams(-2, -2);
        if (stackControls) {
            controlsParams.topMargin = dp(8);
            controlsParams.gravity = Gravity.END;
        }
        row.addView(controls, controlsParams);

        TextView count = CatUi.pill(activity, "×1", CatUi.SURFACE_3);
        controls.addView(count, new LinearLayout.LayoutParams(-2, -2));

        TextView play = CatUi.pill(activity, "Open", CatUi.ACCENT);
        play.setTextSize(12);
        play.setTextColor(CatUi.ON_ACCENT);
        play.setMinHeight(dp(48));
        count.setMinHeight(dp(48));
        count.setMinWidth(dp(48));
        play.setContentDescription("Start app");
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-2, -2);
        pp.leftMargin = dp(7);
        controls.addView(play, pp);

        CatUi.pressScale(play);
        CatUi.pressScale(count);
        return new Holder(row, icon, name, packageName, count, play);
    }

    @Override
    public void onBindViewHolder(Holder holder, int position) {
        AppEntry app = shown.get(position);
        holder.icon.setTag(app.packageName);
        if (app.icon != null) {
            holder.icon.setImageDrawable(app.icon);
        } else {
            holder.icon.setImageResource(android.R.drawable.sym_def_app_icon);
            AppCatalog.loadIconAsync(activity, app.packageName, drawable -> {
                Object tag = holder.icon.getTag();
                if (!app.packageName.equals(tag) || drawable == null) return;
                holder.icon.setImageDrawable(drawable);
            });
        }
        holder.name.setText(app.label);
        holder.packageName.setText(app.packageName);

        int rule = AppTaskRules.get(activity, app.packageName);
        holder.count.setText("×" + rule);
        holder.count.setContentDescription("Task count for " + app.label + ": " + rule);
        holder.play.setContentDescription("Open " + app.label);
        holder.count.setBackground(CatUi.shape(activity,
                rule > 1 ? 0xFF44345D : CatUi.SURFACE_3, 999));

        holder.count.setOnClickListener(v ->
                activity.askTaskRule(app, () -> {
                    int adapterPosition = holder.getBindingAdapterPosition();
                    if (adapterPosition != RecyclerView.NO_POSITION) notifyItemChanged(adapterPosition);
                }));

        View.OnClickListener launch = view -> {
            if (!activity.isLaunchFrameworkReady()) {
                activity.showFrameworkRequired();
                return;
            }

            // Cross-process marker used only by the framework Stability Guard.
            // It never edits system files and expires automatically.
            ManagedSessionRegistry.touch(activity, app.packageName);

            if (SettingsStore.startMode(activity) == SettingsStore.MODE_MY_TASK) {
                WindowFramework.open(activity, app.packageName, app.activityName, app.label);
                return;
            }

            int desired = Math.max(1, Math.min(
                    8, AppTaskRules.get(activity, app.packageName)));

            activity.showCompatibilityProgress(
                    "LSPosed is preparing " + desired
                            + (desired == 1 ? " task" : " tasks")
                            + " for " + app.label + "…");

            SystemTaskBridge.ensureTaskCount(
                    activity,
                    app.packageName,
                    app.activityName,
                    desired,
                    (ok, before, after, target, message) -> {
                        activity.hideCompatibilityProgress();
                        if (ok) {
                            Toast.makeText(
                                    activity,
                                    target == 1
                                            ? "Opened " + app.label
                                            : "Ready · " + after + "/" + target + " tasks",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (SettingsStore.compatibilityMode(activity)) {
                            activity.showCompatibilityProgress(
                                    "Native LSPosed path failed · trying safe compatibility fallback…");
                            TaskLauncher.launchNewTask(
                                    activity,
                                    app.packageName,
                                    app.activityName,
                                    activity::showCompatibilityProgress,
                                    (fallbackOk, fallbackMessage) -> {
                                        activity.hideCompatibilityProgress();
                                        if (fallbackOk) {
                                            Toast.makeText(
                                                    activity,
                                                    "Opened with compatibility fallback",
                                                    Toast.LENGTH_SHORT).show();
                                        } else {
                                            activity.showLaunchFailure(
                                                    app.label,
                                                    message + "\n\nFallback: " + fallbackMessage);
                                        }
                                    });
                        } else {
                            activity.showLaunchFailure(
                                    app.label,
                                    message
                                            + "\n\nThe native LSPosed task bridge is the default V2 path. "
                                            + "Enable Compatibility mode only if this app needs a fallback.");
                        }
                    });
        };

        holder.play.setOnClickListener(launch);
        holder.itemView.setOnClickListener(launch);
    }

    @Override
    public int getItemCount() {
        return shown.size();
    }

    private int dp(int value) {
        return CatUi.dp(activity, value);
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView name;
        final TextView packageName;
        final TextView count;
        final TextView play;

        Holder(View itemView, ImageView icon, TextView name,
               TextView packageName, TextView count, TextView play) {
            super(itemView);
            this.icon = icon;
            this.name = name;
            this.packageName = packageName;
            this.count = count;
            this.play = play;
        }
    }
}
