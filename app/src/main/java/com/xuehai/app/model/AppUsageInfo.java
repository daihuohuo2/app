package com.xuehai.app.model;

/** App usage model used on the home screen lists. */
public class AppUsageInfo {
    private final String packageName;
    private final String appName;
    private final int minutes;
    private final String category;

    /** Creates one usage entry. */
    public AppUsageInfo(String packageName, String appName, int minutes, String category) {
        this.packageName = packageName;
        this.appName = appName;
        this.minutes = minutes;
        this.category = category;
    }

    /** Returns the package name. */
    public String getPackageName() {
        return packageName;
    }

    /** Returns the app label. */
    public String getAppName() {
        return appName;
    }

    /** Returns total minutes for the current period. */
    public int getMinutes() {
        return minutes;
    }

    /** Returns the usage category. */
    public String getCategory() {
        return category;
    }
}
