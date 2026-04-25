package com.xuehai.app.util;

import android.text.TextUtils;

/** Maps package names to the study or entertainment groups. */
public final class AppCategoryHelper {
    public static final String[] STUDY_APPS = {
            "com.baidu.searchbox",
            "com.tencent.mm",
            "com.duolingo",
            "com.microsoft.teams",
            "com.tencent.wework",
            "com.alibaba.android.rimet",
            "us.zoom.videomeetings",
            "cn.wps.moffice_eng",
            "com.microsoft.office.word",
            "com.microsoft.office.excel",
            "com.microsoft.office.powerpoint",
            "com.youdao.dict",
            "com.zhihu.android",
            "tv.danmaku.bili"
    };

    public static final String[] ENTERTAINMENT_APPS = {
            "com.ss.android.ugc.aweme",
            "com.smile.gifmaker",
            "com.xingin.xhs",
            "com.tencent.mobileqq",
            "com.tencent.game.smoba",
            "com.tencent.tmgp.pubgmhd",
            "com.miHoYo.Yuanshen",
            "com.netease.my",
            "com.youku.phone",
            "com.qiyi.video",
            "com.tencent.qqlive"
    };

    private AppCategoryHelper() {
    }

    /** Returns whether the package belongs to the study list. */
    public static boolean isStudyApp(String packageName) {
        return contains(STUDY_APPS, packageName);
    }

    /** Returns whether the package belongs to the entertainment list. */
    public static boolean isEntertainmentApp(String packageName) {
        return contains(ENTERTAINMENT_APPS, packageName);
    }

    /** Returns the category label for the package name. */
    public static String getCategory(String packageName) {
        if (isStudyApp(packageName)) {
            return "学习类";
        }
        if (isEntertainmentApp(packageName)) {
            return "娱乐类";
        }
        return "其他";
    }

    /** Checks whether the array contains the package name. */
    private static boolean contains(String[] source, String target) {
        for (String value : source) {
            if (TextUtils.equals(value, target)) {
                return true;
            }
        }
        return false;
    }
}
