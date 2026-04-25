package com.xuehai.app.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.xuehai.app.model.Constants;
import com.xuehai.app.model.TreeHoleEntry;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** SharedPreferences wrapper for all user progress and tree hole data. */
public class SharedPreferencesHelper {
    private static final String PREFS_NAME = "xuehai_prefs";
    private static final String KEY_NICKNAME = "nickname";
    private static final String KEY_EXP = "exp";
    private static final String KEY_LEVEL = "level";
    private static final String KEY_STUDY_MINUTES_TODAY = "studyMinutesToday";
    private static final String KEY_TOTAL_PHONE_MINUTES_TODAY = "totalPhoneMinutesToday";
    private static final String KEY_STREAK_DAYS = "streakDays";
    private static final String KEY_LAST_SIGN_IN_DATE = "lastSignInDate";
    private static final String KEY_TOTAL_STUDY_COUNT = "totalStudyCount";
    private static final String KEY_TOTAL_STUDY_MINUTES = "totalStudyMinutes";
    private static final String KEY_TOTAL_GACHA_COUNT = "totalGachaCount";
    private static final String KEY_GACHA_TICKETS = "gachaTickets";
    private static final String KEY_COLLECTED_CARDS = "collectedCards";
    private static final String KEY_PHONE_REWARD_CLAIMED = "phoneRewardClaimed";
    private static final String KEY_STUDY_APP_MINUTES_TODAY = "studyAppMinutesToday";
    private static final String KEY_ENTERTAIN_APP_MINUTES_TODAY = "entertainAppMinutesToday";
    private static final String KEY_CONSECUTIVE_LOW_ENTERTAIN_DAYS = "consecutiveLowEntertainDays";
    private static final String KEY_TREE_HOLE_ENTRIES = "treeHoleEntries";
    private static final String KEY_TREE_HOLE_LAST_SUMMARY_MONTH = "treeHoleLastSummaryMonth";
    private static final String KEY_LAST_DAILY_RESET = "lastDailyReset";
    private static final String KEY_PROFILE_AVATAR = "profileAvatar";
    private final SharedPreferences preferences;
    private final Gson gson;

    /** Creates a helper bound to the application preferences file. */
    public SharedPreferencesHelper(Context context) {
        preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    /** Returns the stored nickname. */
    public String getNickname() {
        return preferences.getString(KEY_NICKNAME, contextDefaultNickname());
    }

    /** Stores a new nickname. */
    public void setNickname(String nickname) {
        preferences.edit().putString(KEY_NICKNAME, nickname).apply();
    }

    /** Returns the selected avatar style index. */
    public int getProfileAvatar() {
        return preferences.getInt(KEY_PROFILE_AVATAR, 0);
    }

    /** Stores the selected avatar style index. */
    public void setProfileAvatar(int avatarIndex) {
        preferences.edit().putInt(KEY_PROFILE_AVATAR, Math.max(0, avatarIndex)).apply();
    }

    /** Returns the total experience points. */
    public int getExp() {
        return preferences.getInt(KEY_EXP, 0);
    }

    /** Stores the total experience points. */
    public void setExp(int exp) {
        preferences.edit().putInt(KEY_EXP, exp).apply();
    }

    /** Returns the saved level. */
    public int getLevel() {
        return preferences.getInt(KEY_LEVEL, 1);
    }

    /** Stores the saved level. */
    public void setLevel(int level) {
        preferences.edit().putInt(KEY_LEVEL, level).apply();
    }

    /** Adds experience and recalculates the level. */
    public void addExperience(int delta) {
        int exp = Math.max(0, getExp() + delta);
        int level = 1;
        for (int i = Constants.LEVEL_EXP.length - 1; i >= 0; i--) {
            if (exp >= Constants.LEVEL_EXP[i]) {
                level = i + 1;
                break;
            }
        }
        preferences.edit().putInt(KEY_EXP, exp).putInt(KEY_LEVEL, level).apply();
    }

    /** Returns today's study minutes. */
    public int getStudyMinutesToday() {
        return preferences.getInt(KEY_STUDY_MINUTES_TODAY, 0);
    }

    /** Stores today's study minutes. */
    public void setStudyMinutesToday(int minutes) {
        preferences.edit().putInt(KEY_STUDY_MINUTES_TODAY, minutes).apply();
    }

    /** Returns today's total phone minutes. */
    public int getTotalPhoneMinutesToday() {
        return preferences.getInt(KEY_TOTAL_PHONE_MINUTES_TODAY, 0);
    }

    /** Stores today's total phone minutes. */
    public void setTotalPhoneMinutesToday(int minutes) {
        preferences.edit().putInt(KEY_TOTAL_PHONE_MINUTES_TODAY, minutes).apply();
    }

    /** Returns current streak days. */
    public int getStreakDays() {
        return preferences.getInt(KEY_STREAK_DAYS, 0);
    }

    /** Stores current streak days. */
    public void setStreakDays(int days) {
        preferences.edit().putInt(KEY_STREAK_DAYS, days).apply();
    }

    /** Returns the last sign-in date string. */
    public String getLastSignInDate() {
        return preferences.getString(KEY_LAST_SIGN_IN_DATE, "");
    }

    /** Stores the last sign-in date string. */
    public void setLastSignInDate(String date) {
        preferences.edit().putString(KEY_LAST_SIGN_IN_DATE, date).apply();
    }

    /** Returns total study count. */
    public int getTotalStudyCount() {
        return preferences.getInt(KEY_TOTAL_STUDY_COUNT, 0);
    }

    /** Stores total study count. */
    public void setTotalStudyCount(int count) {
        preferences.edit().putInt(KEY_TOTAL_STUDY_COUNT, count).apply();
    }

    /** Returns total study minutes. */
    public int getTotalStudyMinutes() {
        return preferences.getInt(KEY_TOTAL_STUDY_MINUTES, 0);
    }

    /** Stores total study minutes. */
    public void setTotalStudyMinutes(int minutes) {
        preferences.edit().putInt(KEY_TOTAL_STUDY_MINUTES, minutes).apply();
    }

    /** Returns total gacha count. */
    public int getTotalGachaCount() {
        return preferences.getInt(KEY_TOTAL_GACHA_COUNT, 0);
    }

    /** Stores total gacha count. */
    public void setTotalGachaCount(int count) {
        preferences.edit().putInt(KEY_TOTAL_GACHA_COUNT, count).apply();
    }

    /** Returns current gacha tickets. */
    public int getGachaTickets() {
        return preferences.getInt(KEY_GACHA_TICKETS, 0);
    }

    /** Stores current gacha tickets. */
    public void setGachaTickets(int tickets) {
        preferences.edit().putInt(KEY_GACHA_TICKETS, Math.max(0, tickets)).apply();
    }

    /** Adds or removes tickets and keeps the result non-negative. */
    public void addGachaTickets(int delta) {
        setGachaTickets(getGachaTickets() + delta);
    }

    /** Returns collected card ids. */
    public List<String> getCollectedCards() {
        String json = preferences.getString(KEY_COLLECTED_CARDS, "[]");
        Type type = new TypeToken<List<String>>() { }.getType();
        List<String> ids = gson.fromJson(json, type);
        return ids == null ? new ArrayList<String>() : ids;
    }

    /** Stores collected card ids. */
    public void setCollectedCards(List<String> ids) {
        preferences.edit().putString(KEY_COLLECTED_CARDS, gson.toJson(ids)).apply();
    }

    /** Returns whether the phone reward was claimed today. */
    public boolean isPhoneRewardClaimed() {
        return preferences.getBoolean(KEY_PHONE_REWARD_CLAIMED, false);
    }

    /** Stores whether the phone reward was claimed today. */
    public void setPhoneRewardClaimed(boolean claimed) {
        preferences.edit().putBoolean(KEY_PHONE_REWARD_CLAIMED, claimed).apply();
    }

    /** Returns today study app minutes. */
    public int getStudyAppMinutesToday() {
        return preferences.getInt(KEY_STUDY_APP_MINUTES_TODAY, 0);
    }

    /** Stores today study app minutes. */
    public void setStudyAppMinutesToday(int minutes) {
        preferences.edit().putInt(KEY_STUDY_APP_MINUTES_TODAY, minutes).apply();
    }

    /** Returns today entertainment app minutes. */
    public int getEntertainAppMinutesToday() {
        return preferences.getInt(KEY_ENTERTAIN_APP_MINUTES_TODAY, 0);
    }

    /** Stores today entertainment app minutes. */
    public void setEntertainAppMinutesToday(int minutes) {
        preferences.edit().putInt(KEY_ENTERTAIN_APP_MINUTES_TODAY, minutes).apply();
    }

    /** Returns consecutive low entertainment days. */
    public int getConsecutiveLowEntertainDays() {
        return preferences.getInt(KEY_CONSECUTIVE_LOW_ENTERTAIN_DAYS, 0);
    }

    /** Stores consecutive low entertainment days. */
    public void setConsecutiveLowEntertainDays(int days) {
        preferences.edit().putInt(KEY_CONSECUTIVE_LOW_ENTERTAIN_DAYS, days).apply();
    }

    /** Returns the stored tree hole json string. */
    public String getTreeHoleEntriesJson() {
        return preferences.getString(KEY_TREE_HOLE_ENTRIES, "[]");
    }

    /** Stores the tree hole entries json string. */
    public void setTreeHoleEntriesJson(String json) {
        preferences.edit().putString(KEY_TREE_HOLE_ENTRIES, json).apply();
    }

    /** Returns the deserialized tree hole list. */
    public List<TreeHoleEntry> getTreeHoleEntries() {
        Type type = new TypeToken<List<TreeHoleEntry>>() { }.getType();
        List<TreeHoleEntry> entries = gson.fromJson(getTreeHoleEntriesJson(), type);
        return entries == null ? new ArrayList<TreeHoleEntry>() : entries;
    }

    /** Stores the deserialized tree hole list. */
    public void setTreeHoleEntries(List<TreeHoleEntry> entries) {
        setTreeHoleEntriesJson(gson.toJson(entries));
    }

    /** Returns the last viewed summary month key. */
    public String getTreeHoleLastSummaryMonth() {
        return preferences.getString(KEY_TREE_HOLE_LAST_SUMMARY_MONTH, "");
    }

    /** Stores the last viewed summary month key. */
    public void setTreeHoleLastSummaryMonth(String monthKey) {
        preferences.edit().putString(KEY_TREE_HOLE_LAST_SUMMARY_MONTH, monthKey).apply();
    }

    /** Resets daily fields when a new day is detected. */
    public void performDailyResetIfNeeded() {
        String today = getTodayString();
        String lastReset = preferences.getString(KEY_LAST_DAILY_RESET, "");
        if (TextUtils.equals(today, lastReset)) {
            return;
        }
        preferences.edit()
                .putString(KEY_LAST_DAILY_RESET, today)
                .putInt(KEY_STUDY_MINUTES_TODAY, 0)
                .putInt(KEY_TOTAL_PHONE_MINUTES_TODAY, 0)
                .putInt(KEY_STUDY_APP_MINUTES_TODAY, 0)
                .putInt(KEY_ENTERTAIN_APP_MINUTES_TODAY, 0)
                .putBoolean(KEY_PHONE_REWARD_CLAIMED, false)
                .apply();
    }

    /** Returns today's yyyy-MM-dd date string. */
    public String getTodayString() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    /** Clears all saved data and restores defaults. */
    public void resetAllData() {
        preferences.edit().clear().apply();
    }

    /** Returns the default nickname used on first launch. */
    private String contextDefaultNickname() {
        return "海边拾光者";
    }
}
