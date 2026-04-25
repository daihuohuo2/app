package com.xuehai.app.util;

import android.app.AppOpsManager;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Process;
import android.provider.Settings;

import com.xuehai.app.model.AppUsageInfo;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/** Reads and evaluates daily app usage data. */
public final class AppUsageHelper {
    private AppUsageHelper() {
    }

    /** Result wrapper for home screen usage evaluation. */
    public static class UsageResult {
        public final List<AppUsageInfo> studyApps = new ArrayList<>();
        public final List<AppUsageInfo> entertainmentApps = new ArrayList<>();
        public int studyMinutes;
        public int entertainmentMinutes;
        public int ticketDelta;
        public String studyHint;
        public String entertainmentHint;
        public String resultHint;
        public boolean permissionGranted;
    }

    /** Returns whether PACKAGE_USAGE_STATS is granted. */
    public static boolean hasUsagePermission(Context context) {
        AppOpsManager appOpsManager = (AppOpsManager) context.getSystemService(Context.APP_OPS_SERVICE);
        int mode = appOpsManager.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.getPackageName());
        return mode == AppOpsManager.MODE_ALLOWED;
    }

    /** Creates an intent that opens the usage access settings page. */
    public static Intent createUsagePermissionIntent() {
        return new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS);
    }

    /** Loads today's usage stats and evaluates reward or penalty tickets. */
    public static UsageResult loadTodayUsage(Context context) {
        UsageResult result = new UsageResult();
        result.permissionGranted = hasUsagePermission(context);
        if (!result.permissionGranted) {
            result.studyHint = "请先开启使用情况访问权限";
            result.entertainmentHint = "授权后可自动统计学习和娱乐时长";
            result.resultHint = "当前未获得今日奖励";
            return result;
        }

        UsageStatsManager usageStatsManager = (UsageStatsManager) context.getSystemService(Context.USAGE_STATS_SERVICE);
        Calendar calendar = Calendar.getInstance(Locale.getDefault());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long start = calendar.getTimeInMillis();
        long end = System.currentTimeMillis();
        List<UsageStats> usageStats = usageStatsManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end);
        Map<String, Long> merged = new TreeMap<>();
        for (UsageStats stat : usageStats) {
            long total = merged.containsKey(stat.getPackageName()) ? merged.get(stat.getPackageName()) : 0L;
            merged.put(stat.getPackageName(), total + stat.getTotalTimeInForeground());
        }

        PackageManager packageManager = context.getPackageManager();
        for (Map.Entry<String, Long> entry : merged.entrySet()) {
            int minutes = (int) (entry.getValue() / 1000L / 60L);
            if (minutes <= 0) {
                continue;
            }
            String packageName = entry.getKey();
            String appName = resolveAppName(packageManager, packageName);
            if (AppCategoryHelper.isStudyApp(packageName)) {
                result.studyMinutes += minutes;
                result.studyApps.add(new AppUsageInfo(packageName, appName, minutes, "学习类"));
            } else if (AppCategoryHelper.isEntertainmentApp(packageName)) {
                result.entertainmentMinutes += minutes;
                result.entertainmentApps.add(new AppUsageInfo(packageName, appName, minutes, "娱乐类"));
            }
        }

        int studyReward = result.studyMinutes >= 120 ? 3 : result.studyMinutes >= 60 ? 2 : result.studyMinutes >= 30 ? 1 : 0;
        int entertainmentPenalty = result.entertainmentMinutes > 180 ? -2 : result.entertainmentMinutes >= 120 ? -1 : 0;
        result.ticketDelta = Math.max(0, studyReward + entertainmentPenalty);
        result.studyHint = studyReward > 0 ? "学习奖励：+" + studyReward + " 次抽卡" : "学习时长未达到奖励门槛";
        result.entertainmentHint = entertainmentPenalty < 0 ? "娱乐惩罚：" + entertainmentPenalty + " 次抽卡" : "娱乐时长无惩罚";
        result.resultHint = "综合结果：可领取 " + result.ticketDelta + " 次抽卡奖励";
        return result;
    }

    /** Resolves an application label from its package name. */
    private static String resolveAppName(PackageManager packageManager, String packageName) {
        try {
            ApplicationInfo info = packageManager.getApplicationInfo(packageName, 0);
            return String.valueOf(packageManager.getApplicationLabel(info));
        } catch (PackageManager.NameNotFoundException e) {
            return packageName;
        }
    }
}
