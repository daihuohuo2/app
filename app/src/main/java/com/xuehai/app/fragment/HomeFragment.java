package com.xuehai.app.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.xuehai.app.R;
import com.xuehai.app.adapter.AppUsageAdapter;
import com.xuehai.app.model.Card;
import com.xuehai.app.model.Constants;
import com.xuehai.app.util.AppUsageHelper;
import com.xuehai.app.util.GachaHelper;
import com.xuehai.app.util.SharedPreferencesHelper;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Home dashboard fragment for sign-in, knowledge power and usage reward tracking. */
public class HomeFragment extends Fragment {
    private SharedPreferencesHelper preferencesHelper;
    private AppUsageAdapter studyAdapter;
    private AppUsageAdapter entertainmentAdapter;
    private AppUsageHelper.UsageResult currentUsageResult;
    private TextView tvNickname;
    private TextView tvLevel;
    private TextView tvExpValue;
    private TextView tvTodayStudy;
    private TextView tvTodayPhone;
    private TextView tvStreakDays;
    private TextView tvKnowledge;
    private TextView tvStudyUsageTotal;
    private TextView tvEntUsageTotal;
    private TextView tvStudyRewardHint;
    private TextView tvEntPenaltyHint;
    private TextView tvUsageResult;
    private ProgressBar progressExp;
    private CircularProgressIndicator progressKnowledge;
    private MaterialButton btnSignIn;
    private MaterialButton btnClaimUsageReward;
    private final ActivityResultLauncher<Intent> usagePermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> refreshUsageData()
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        preferencesHelper = new SharedPreferencesHelper(requireContext());
        bindViews(view);
        setupRecyclerViews(view);
        bindActions(view);
        renderStaticData();
        refreshUsageData();
    }

    @Override
    public void onResume() {
        super.onResume();
        renderStaticData();
        refreshUsageData();
    }

    /** Finds all fragment widgets. */
    private void bindViews(View view) {
        tvNickname = view.findViewById(R.id.tv_nickname);
        tvLevel = view.findViewById(R.id.tv_level);
        tvExpValue = view.findViewById(R.id.tv_exp_value);
        tvTodayStudy = view.findViewById(R.id.tv_today_study);
        tvTodayPhone = view.findViewById(R.id.tv_today_phone);
        tvStreakDays = view.findViewById(R.id.tv_streak_days);
        tvKnowledge = view.findViewById(R.id.tv_knowledge);
        tvStudyUsageTotal = view.findViewById(R.id.tv_study_usage_total);
        tvEntUsageTotal = view.findViewById(R.id.tv_ent_usage_total);
        tvStudyRewardHint = view.findViewById(R.id.tv_study_reward_hint);
        tvEntPenaltyHint = view.findViewById(R.id.tv_ent_penalty_hint);
        tvUsageResult = view.findViewById(R.id.tv_usage_result);
        progressExp = view.findViewById(R.id.progress_exp);
        progressKnowledge = view.findViewById(R.id.progress_knowledge);
        btnSignIn = view.findViewById(R.id.btn_sign_in);
        btnClaimUsageReward = view.findViewById(R.id.btn_claim_usage_reward);
    }

    /** Initializes both usage lists. */
    private void setupRecyclerViews(View view) {
        RecyclerView studyRecycler = view.findViewById(R.id.rv_study_apps);
        RecyclerView entertainmentRecycler = view.findViewById(R.id.rv_entertain_apps);
        studyAdapter = new AppUsageAdapter();
        entertainmentAdapter = new AppUsageAdapter();
        studyRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        entertainmentRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        studyRecycler.setAdapter(studyAdapter);
        entertainmentRecycler.setAdapter(entertainmentAdapter);
    }

    /** Hooks up sign-in and usage buttons. */
    private void bindActions(View view) {
        btnSignIn.setOnClickListener(v -> signIn());
        btnClaimUsageReward.setOnClickListener(v -> claimUsageReward());
        view.findViewById(R.id.btn_refresh_usage).setOnClickListener(v -> refreshUsageData());
    }

    /** Renders progress information that comes from persisted local state. */
    private void renderStaticData() {
        int exp = preferencesHelper.getExp();
        int level = preferencesHelper.getLevel();
        int currentLevelIndex = Math.max(0, Math.min(Constants.LEVEL_EXP.length - 1, level - 1));
        int startExp = Constants.LEVEL_EXP[currentLevelIndex];
        int nextExp = currentLevelIndex + 1 < Constants.LEVEL_EXP.length ? Constants.LEVEL_EXP[currentLevelIndex + 1] : startExp + 1000;
        int progress = exp - startExp;
        int max = Math.max(1, nextExp - startExp);
        progressExp.setMax(max);
        progressExp.setProgress(Math.max(0, progress));
        tvNickname.setText(preferencesHelper.getNickname());
        tvLevel.setText("Lv." + level + " 学海行者");
        tvExpValue.setText(exp + " / " + nextExp + " EXP");
        tvTodayStudy.setText(preferencesHelper.getStudyMinutesToday() + " 分钟");
        tvTodayPhone.setText(preferencesHelper.getTotalPhoneMinutesToday() + " 分钟");
        tvStreakDays.setText(preferencesHelper.getStreakDays() + " 天");

        List<String> collectedIds = preferencesHelper.getCollectedCards();
        int knowledge = GachaHelper.calculateKnowledgePower(collectedIds);
        int knowledgeMax = 0;
        for (Card card : GachaHelper.getAllCards()) {
            knowledgeMax += card.getFocus() + card.getWill() + card.getWisdom();
        }
        progressKnowledge.setMax(Math.max(1, knowledgeMax));
        progressKnowledge.setProgressCompat(knowledge, true);
        tvKnowledge.setText(String.valueOf(knowledge));
        btnSignIn.setEnabled(!preferencesHelper.getTodayString().equals(preferencesHelper.getLastSignInDate()));
        btnClaimUsageReward.setEnabled(!preferencesHelper.isPhoneRewardClaimed());
    }

    /** Runs daily sign-in, updates streak and grants a base reward. */
    private void signIn() {
        String today = preferencesHelper.getTodayString();
        if (today.equals(preferencesHelper.getLastSignInDate())) {
            Toast.makeText(requireContext(), "今天已经签到过了", Toast.LENGTH_SHORT).show();
            return;
        }
        String yesterday = getOffsetDate(-1);
        int streak = yesterday.equals(preferencesHelper.getLastSignInDate()) ? preferencesHelper.getStreakDays() + 1 : 1;
        preferencesHelper.setLastSignInDate(today);
        preferencesHelper.setStreakDays(streak);
        preferencesHelper.addExperience(20);
        preferencesHelper.addGachaTickets(1);
        renderStaticData();
        Toast.makeText(requireContext(), "签到成功，获得 20 EXP 和 1 次抽卡", Toast.LENGTH_SHORT).show();
    }

    /** Loads current usage stats and updates the UI. */
    private void refreshUsageData() {
        currentUsageResult = AppUsageHelper.loadTodayUsage(requireContext());
        if (!currentUsageResult.permissionGranted) {
            studyAdapter.submitList(currentUsageResult.studyApps);
            entertainmentAdapter.submitList(currentUsageResult.entertainmentApps);
            tvStudyUsageTotal.setText("学习类应用统计未开启");
            tvEntUsageTotal.setText("娱乐类应用统计未开启");
            tvStudyRewardHint.setText(currentUsageResult.studyHint);
            tvEntPenaltyHint.setText(currentUsageResult.entertainmentHint);
            tvUsageResult.setText(currentUsageResult.resultHint);
            usagePermissionLauncher.launch(AppUsageHelper.createUsagePermissionIntent());
            return;
        }
        preferencesHelper.setStudyAppMinutesToday(currentUsageResult.studyMinutes);
        preferencesHelper.setEntertainAppMinutesToday(currentUsageResult.entertainmentMinutes);
        preferencesHelper.setTotalPhoneMinutesToday(currentUsageResult.studyMinutes + currentUsageResult.entertainmentMinutes);
        studyAdapter.submitList(currentUsageResult.studyApps);
        entertainmentAdapter.submitList(currentUsageResult.entertainmentApps);
        tvStudyUsageTotal.setText("今日学习应用：" + currentUsageResult.studyMinutes + " 分钟");
        tvEntUsageTotal.setText("今日娱乐应用：" + currentUsageResult.entertainmentMinutes + " 分钟");
        tvStudyRewardHint.setText(currentUsageResult.studyHint);
        tvEntPenaltyHint.setText(currentUsageResult.entertainmentHint);
        tvUsageResult.setText(currentUsageResult.resultHint);
        renderStaticData();
    }

    /** Claims the computed usage reward once per day. */
    private void claimUsageReward() {
        if (preferencesHelper.isPhoneRewardClaimed()) {
            Toast.makeText(requireContext(), "今天已经领取过奖励", Toast.LENGTH_SHORT).show();
            return;
        }
        if (currentUsageResult == null || !currentUsageResult.permissionGranted) {
            refreshUsageData();
            return;
        }
        preferencesHelper.addGachaTickets(currentUsageResult.ticketDelta);
        preferencesHelper.setPhoneRewardClaimed(true);
        if (currentUsageResult.entertainmentMinutes < 60) {
            preferencesHelper.setConsecutiveLowEntertainDays(preferencesHelper.getConsecutiveLowEntertainDays() + 1);
        } else {
            preferencesHelper.setConsecutiveLowEntertainDays(0);
        }
        renderStaticData();
        Toast.makeText(requireContext(), "已领取今日奖励：" + currentUsageResult.ticketDelta + " 次抽卡", Toast.LENGTH_SHORT).show();
    }

    /** Returns a yyyy-MM-dd date string with an offset from today. */
    private String getOffsetDate(int offsetDays) {
        Calendar calendar = Calendar.getInstance(Locale.getDefault());
        calendar.add(Calendar.DAY_OF_YEAR, offsetDays);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.getTime());
    }
}
