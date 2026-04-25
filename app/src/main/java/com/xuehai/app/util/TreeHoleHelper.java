package com.xuehai.app.util;

import android.content.Context;
import android.text.TextUtils;

import com.xuehai.app.model.Constants;
import com.xuehai.app.model.TreeHoleEntry;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/** Handles all tree hole persistence and monthly statistics. */
public final class TreeHoleHelper {
    /** Monthly statistics wrapper used by the summary page. */
    public static class MonthlyStats {
        public int count;
        public int longestLength;
        public String mostFrequentMood;
        public Map<String, Integer> distribution = new HashMap<>();
    }

    private TreeHoleHelper() {
    }

    /** Adds one new tree hole entry to storage. */
    public static void addEntry(Context context, String content, String mood) {
        SharedPreferencesHelper helper = new SharedPreferencesHelper(context);
        List<TreeHoleEntry> entries = helper.getTreeHoleEntries();
        long timestamp = System.currentTimeMillis();
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date(timestamp));
        entries.add(0, new TreeHoleEntry(UUID.randomUUID().toString(), content, mood, timestamp, date, true));
        helper.setTreeHoleEntries(entries);
    }

    /** Returns all tree hole entries sorted by date descending. */
    public static List<TreeHoleEntry> getAllEntries(Context context) {
        List<TreeHoleEntry> entries = new SharedPreferencesHelper(context).getTreeHoleEntries();
        Collections.sort(entries, new Comparator<TreeHoleEntry>() {
            @Override
            public int compare(TreeHoleEntry first, TreeHoleEntry second) {
                return Long.compare(second.getTimestamp(), first.getTimestamp());
            }
        });
        return entries;
    }

    /** Returns entries that belong to the given month. */
    public static List<TreeHoleEntry> getEntriesByMonth(Context context, int year, int month) {
        List<TreeHoleEntry> result = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        for (TreeHoleEntry entry : getAllEntries(context)) {
            calendar.setTimeInMillis(entry.getTimestamp());
            if (calendar.get(Calendar.YEAR) == year && calendar.get(Calendar.MONTH) + 1 == month) {
                result.add(entry);
            }
        }
        return result;
    }

    /** Deletes one entry by id. */
    public static void deleteEntry(Context context, String id) {
        List<TreeHoleEntry> entries = getAllEntries(context);
        for (int i = entries.size() - 1; i >= 0; i--) {
            if (TextUtils.equals(entries.get(i).getId(), id)) {
                entries.remove(i);
            }
        }
        new SharedPreferencesHelper(context).setTreeHoleEntries(entries);
    }

    /** Returns monthly statistics for the summary page. */
    public static MonthlyStats getMonthlyStats(Context context, int year, int month) {
        List<TreeHoleEntry> entries = getEntriesByMonth(context, year, month);
        MonthlyStats stats = new MonthlyStats();
        stats.count = entries.size();
        stats.distribution = getMoodDistribution(context, year, month);
        stats.mostFrequentMood = getMostFrequentMood(context, year, month);
        for (TreeHoleEntry entry : entries) {
            stats.longestLength = Math.max(stats.longestLength, entry.getContent().length());
        }
        return stats;
    }

    /** Returns the most frequent mood in the selected month. */
    public static String getMostFrequentMood(Context context, int year, int month) {
        Map<String, Integer> distribution = getMoodDistribution(context, year, month);
        String mood = "暂无";
        int max = 0;
        for (Map.Entry<String, Integer> entry : distribution.entrySet()) {
            if (entry.getValue() > max) {
                max = entry.getValue();
                mood = entry.getKey();
            }
        }
        return mood;
    }

    /** Returns the mood distribution map for the selected month. */
    public static Map<String, Integer> getMoodDistribution(Context context, int year, int month) {
        Map<String, Integer> distribution = new HashMap<>();
        for (String mood : Constants.MOODS) {
            distribution.put(mood, 0);
        }
        for (TreeHoleEntry entry : getEntriesByMonth(context, year, month)) {
            int count = distribution.containsKey(entry.getMood()) ? distribution.get(entry.getMood()) : 0;
            distribution.put(entry.getMood(), count + 1);
        }
        return distribution;
    }

    /** Returns whether the current month summary should be prompted on first launch. */
    public static boolean shouldPromptMonthlySummary(Context context) {
        Calendar now = Calendar.getInstance();
        if (now.get(Calendar.DAY_OF_MONTH) != 1) {
            return false;
        }
        now.add(Calendar.MONTH, -1);
        String monthKey = now.get(Calendar.YEAR) + "-" + (now.get(Calendar.MONTH) + 1);
        SharedPreferencesHelper helper = new SharedPreferencesHelper(context);
        return !TextUtils.equals(monthKey, helper.getTreeHoleLastSummaryMonth())
                && !getEntriesByMonth(context, now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1).isEmpty();
    }

    /** Marks a monthly summary as viewed. */
    public static void markSummaryViewed(Context context, int year, int month) {
        new SharedPreferencesHelper(context).setTreeHoleLastSummaryMonth(year + "-" + month);
    }

    /** Returns one random encouragement line for the summary footer. */
    public static String getRandomSummaryQuote() {
        return Constants.SUMMARY_QUOTES[new Random().nextInt(Constants.SUMMARY_QUOTES.length)];
    }
}
