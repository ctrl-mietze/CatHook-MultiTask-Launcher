package com.catcore.ctrlmietze.multitask;

import android.app.ActivityManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MainActivity extends AppCompatActivity {
    private TextView frameworkStatus;
    private TextView taskManagerSummary;
    private final ExecutorService dashboardExec = Executors.newSingleThreadExecutor();
    private volatile boolean rootReady;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        if (!SettingsStore.onboardingComplete(this)) {
            startActivity(new Intent(this, FirstStartActivity.class));
            finish();
            return;
        }

        if (SettingsStore.legacyEasyMode(this)) {
            startActivity(new Intent(this, LegacyHomeActivity.class));
            finish();
            return;
        }

        CatUi.applyWindow(this);
        if (SettingsStore.frameworkEnabled(this)) {
            try { CatCoreFrameworkService.start(this); } catch (Throwable ignored) {}
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(CatUi.BG);
        scroll.setClipToPadding(false);
        CatUi.applyInsets(scroll, false);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(24));
        scroll.addView(root, new ScrollView.LayoutParams(-1, -2));

        root.addView(CatUi.section(this, "CatHook"));
        TextView title = CatUi.text(this, "MultiTask", 34, CatUi.TEXT, true);
        title.setAccessibilityHeading(true);
        addBelow(root, title, 4);
        addBelow(root, CatUi.text(this, "Open an app in a separate task.", 15,
                CatUi.MUTED, false), 4);

        Button openApps = CatUi.primaryButton(this, "Choose an app");
        addBelow(root, openApps, 24);
        openApps.setOnClickListener(v ->
                startActivity(new Intent(this, AppStarterActivity.class)));

        boolean mine = SettingsStore.startMode(this) == SettingsStore.MODE_MY_TASK;
        LinearLayout modeCard = CatUi.card(this);
        modeCard.addView(CatUi.section(this, "Launch mode"));
        addBelow(modeCard, CatUi.text(this,
                mine ? "Start as my task" : "Start as app's own task", 17, CatUi.TEXT, true), 5);
        addBelow(modeCard, CatUi.text(this,
                mine ? "Open in the MultiTask workspace." : "Open as a separate Android task.",
                14, CatUi.MUTED, false), 4);
        Button changeMode = CatUi.secondaryButton(this, "Change launch mode");
        addBelow(modeCard, changeMode, 12);
        changeMode.setOnClickListener(v -> showModeSelector());
        addBelow(root, modeCard, 14);

        LinearLayout tasks = CatUi.card(this);
        tasks.addView(CatUi.text(this, "Task Manager", 17, CatUi.TEXT, true));
        taskManagerSummary = CatUi.text(this, "Reading running tasks…", 14, CatUi.MUTED, false);
        addBelow(tasks, taskManagerSummary, 5);
        Button openTasks = CatUi.secondaryButton(this, "View running tasks");
        addBelow(tasks, openTasks, 12);
        openTasks.setOnClickListener(v ->
                startActivity(new Intent(this, TaskManagerActivity.class)));
        addBelow(root, tasks, 12);

        Button settings = CatUi.secondaryButton(this, "Settings");
        addBelow(root, settings, 12);
        settings.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        rootReady = EnvironmentProbe.hasRoot();
        boolean xposedReady = isXposedActive();
        boolean systemHookReady = EnvironmentProbe.isSystemHookActive(this);
        LinearLayout status = CatUi.card(this);
        status.addView(CatUi.section(this, "System status"));
        addBelow(status, statusText("Root", rootReady, CatUi.BAD), 6);
        addBelow(status, statusText("LSPosed", xposedReady, CatUi.WARN), 2);
        addBelow(status, statusText("System hook", systemHookReady, CatUi.WARN), 2);
        frameworkStatus = statusText("Framework", isFrameworkRunning(), CatUi.WARN);
        addBelow(status, frameworkStatus, 2);
        addBelow(root, status, 16);

        setContentView(scroll);
        refreshTaskManagerSummary();

        if (SettingsStore.restoreRuntime(this)) {
            RuntimeTuning.applyAsync(this, null);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (frameworkStatus != null) {
            boolean running = isFrameworkRunning();
            updateStatus(frameworkStatus, "Framework", running, CatUi.WARN);
        }

        if (!dashboardExec.isShutdown()) {
            dashboardExec.execute(() -> rootReady = EnvironmentProbe.hasRoot());
        }
        refreshTaskManagerSummary();
    }

    @Override
    protected void onDestroy() {
        dashboardExec.shutdownNow();
        super.onDestroy();
    }

    public boolean isXposedActive() {
        return EnvironmentProbe.isXposedActive();
    }

    private void refreshTaskManagerSummary() {
        if (taskManagerSummary == null || dashboardExec.isShutdown()) return;

        dashboardExec.execute(() -> {
            List<TaskInspector.TaskInfo> tasks;
            try {
                tasks = TaskInspector.readUserTasks(this);
            } catch (Throwable t) {
                tasks = new ArrayList<>();
            }

            Map<String, Integer> counts = new LinkedHashMap<>();
            long ram = 0L;
            Map<String, Long> ramByPackage = new LinkedHashMap<>();

            for (TaskInspector.TaskInfo task : tasks) {
                counts.put(task.packageName,
                        counts.getOrDefault(task.packageName, 0) + 1);
                Long known = ramByPackage.get(task.packageName);
                if (known == null || task.rssBytes > known) {
                    ramByPackage.put(task.packageName, task.rssBytes);
                }
            }

            for (Long value : ramByPackage.values()) {
                if (value != null) ram += value;
            }

            int multi = 0;
            for (Integer count : counts.values()) {
                if (count != null && count > 1) multi++;
            }

            final int appCount = counts.size();
            final int taskCount = tasks.size();
            final int multiCount = multi;
            final long ramBytes = ram;

            runOnUiThread(() -> {
                if (taskManagerSummary == null) return;
                taskManagerSummary.setText(
                        appCount + " apps · "
                                + taskCount + " tasks · "
                                + multiCount + " MultiTask · "
                                + formatRamShort(ramBytes));
            });
        });
    }

    private static String formatRamShort(long bytes) {
        if (bytes <= 0L) return "RAM --";
        double mib = bytes / 1048576d;
        if (mib >= 1024d) {
            return String.format(java.util.Locale.US, "%.1f GB RAM", mib / 1024d);
        }
        return String.format(java.util.Locale.US, "%.0f MB RAM", mib);
    }

    private void addBelow(LinearLayout layout, View view, int margin) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(margin);
        layout.addView(view, params);
    }

    private TextView statusText(String label, boolean active, int offColor) {
        TextView status = CatUi.text(this, "", 13, CatUi.MUTED, false);
        updateStatus(status, label, active, offColor);
        return status;
    }

    private static void updateStatus(TextView status, String label, boolean active, int offColor) {
        status.setText(label + (active ? ": active" : ": not active"));
        status.setTextColor(active ? CatUi.GOOD : offColor);
    }

    private void showModeSelector() {
        final String[] modes = {"Start as my task", "Start as app's own task"};
        int current = SettingsStore.startMode(this) == SettingsStore.MODE_APP_OWN_TASK ? 1 : 0;
        CatDialog.selector(this, "Main start method", modes, current, which -> {
            SettingsStore.setStartMode(this,
                    which == 1 ? SettingsStore.MODE_APP_OWN_TASK : SettingsStore.MODE_MY_TASK);
            recreate();
        });
    }

    private boolean isFrameworkRunning() {
        try {
            ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
            if (am == null) return false;
            String wanted = getPackageName() + ":framework";
            for (ActivityManager.RunningAppProcessInfo info : am.getRunningAppProcesses()) {
                if (wanted.equals(info.processName)) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private int dp(int value) {
        return CatUi.dp(this, value);
    }
}
