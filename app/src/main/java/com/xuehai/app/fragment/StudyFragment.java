package com.xuehai.app.fragment;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.xuehai.app.MainActivity;
import com.xuehai.app.R;
import com.xuehai.app.model.Constants;
import com.xuehai.app.util.SharedPreferencesHelper;

import java.util.Locale;

/** Study room fragment with preset durations and a countdown flow. */
public class StudyFragment extends Fragment {
    private SharedPreferencesHelper preferencesHelper;
    private LinearLayout layoutSetup;
    private LinearLayout layoutActive;
    private LinearLayout layoutComplete;
    private TextView tvStudyRewardLabel;
    private TextView tvTimer;
    private TextView tvStudyCompleteReward;
    private CircularProgressIndicator progressIndicator;
    private int selectedIndex;
    private CountDownTimer timer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_study, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        preferencesHelper = new SharedPreferencesHelper(requireContext());
        bindViews(view);
        setupSelection(view);
        bindActions(view);
        renderSelection();
        showSetupState();
    }

    @Override
    public void onDestroyView() {
        if (timer != null) {
            timer.cancel();
        }
        super.onDestroyView();
    }

    /** Finds all widgets. */
    private void bindViews(View view) {
        layoutSetup = view.findViewById(R.id.layout_setup);
        layoutActive = view.findViewById(R.id.layout_active);
        layoutComplete = view.findViewById(R.id.layout_complete);
        tvStudyRewardLabel = view.findViewById(R.id.tv_study_reward_label);
        tvTimer = view.findViewById(R.id.tv_timer);
        tvStudyCompleteReward = view.findViewById(R.id.tv_study_complete_reward);
        progressIndicator = view.findViewById(R.id.progress_study_circle);
    }

    /** Connects the toggle group to the configured duration presets. */
    private void setupSelection(View view) {
        MaterialButtonToggleGroup toggleGroup = view.findViewById(R.id.study_toggle_group);
        toggleGroup.check(R.id.btn_duration_25);
        selectedIndex = 0;
        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            if (checkedId == R.id.btn_duration_45) {
                selectedIndex = 1;
            } else if (checkedId == R.id.btn_duration_60) {
                selectedIndex = 2;
            } else if (checkedId == R.id.btn_duration_90) {
                selectedIndex = 3;
            } else {
                selectedIndex = 0;
            }
            renderSelection();
        });
    }

    /** Hooks up study flow actions. */
    private void bindActions(View view) {
        MaterialButton btnStartStudy = view.findViewById(R.id.btn_start_study);
        MaterialButton btnCancelStudy = view.findViewById(R.id.btn_cancel_study);
        MaterialButton btnGoGacha = view.findViewById(R.id.btn_go_gacha);
        MaterialButton btnBackStudy = view.findViewById(R.id.btn_back_study);
        btnStartStudy.setOnClickListener(v -> startStudy());
        btnCancelStudy.setOnClickListener(v -> cancelStudy());
        btnGoGacha.setOnClickListener(v -> {
            if (requireActivity() instanceof MainActivity) {
                ((MainActivity) requireActivity()).switchTab(R.id.nav_gacha);
                BottomNavigationView bottomNavigationView = requireActivity().findViewById(R.id.bottom_navigation);
                bottomNavigationView.setSelectedItemId(R.id.nav_gacha);
            }
        });
        btnBackStudy.setOnClickListener(v -> showSetupState());
    }

    /** Updates the setup description for the selected duration. */
    private void renderSelection() {
        String label = Constants.STUDY_LABELS[selectedIndex];
        String pool = Constants.STUDY_POOLS[selectedIndex];
        int exp = Constants.STUDY_EXP[selectedIndex];
        tvStudyRewardLabel.setText(label + " · 奖励卡池 " + pool + " · 完成获得 " + exp + " EXP + 1 抽");
    }

    /** Starts the countdown for the selected duration. */
    private void startStudy() {
        final int durationMinutes = Constants.STUDY_DURATIONS[selectedIndex];
        final long totalMillis = durationMinutes * 60L * 1000L;
        showActiveState();
        tvTimer.setText(formatDuration(totalMillis));
        progressIndicator.setMax((int) totalMillis);
        progressIndicator.setProgressCompat((int) totalMillis, false);
        timer = new CountDownTimer(totalMillis, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                progressIndicator.setProgressCompat((int) millisUntilFinished, true);
                tvTimer.setText(formatDuration(millisUntilFinished));
            }

            @Override
            public void onFinish() {
                completeStudy(durationMinutes);
            }
        }.start();
    }

    /** Stops the active countdown and returns to setup. */
    private void cancelStudy() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        showSetupState();
    }

    /** Applies rewards after a finished study session. */
    private void completeStudy(int durationMinutes) {
        timer = null;
        preferencesHelper.setStudyMinutesToday(preferencesHelper.getStudyMinutesToday() + durationMinutes);
        preferencesHelper.setTotalStudyCount(preferencesHelper.getTotalStudyCount() + 1);
        preferencesHelper.setTotalStudyMinutes(preferencesHelper.getTotalStudyMinutes() + durationMinutes);
        preferencesHelper.addExperience(Constants.STUDY_EXP[selectedIndex]);
        preferencesHelper.addGachaTickets(1);
        tvStudyCompleteReward.setText("已完成 " + durationMinutes + " 分钟专注，获得 " + Constants.STUDY_EXP[selectedIndex] + " EXP 和 1 次抽卡");
        showCompleteState();
    }

    /** Shows the initial selection screen. */
    private void showSetupState() {
        layoutSetup.setVisibility(View.VISIBLE);
        layoutActive.setVisibility(View.GONE);
        layoutComplete.setVisibility(View.GONE);
        tvTimer.setText(formatDuration(Constants.STUDY_DURATIONS[selectedIndex] * 60L * 1000L));
    }

    /** Shows the active countdown screen. */
    private void showActiveState() {
        layoutSetup.setVisibility(View.GONE);
        layoutActive.setVisibility(View.VISIBLE);
        layoutComplete.setVisibility(View.GONE);
    }

    /** Shows the completion screen. */
    private void showCompleteState() {
        layoutSetup.setVisibility(View.GONE);
        layoutActive.setVisibility(View.GONE);
        layoutComplete.setVisibility(View.VISIBLE);
    }

    /** Formats milliseconds as mm:ss. */
    private String formatDuration(long millis) {
        long totalSeconds = millis / 1000L;
        long minutes = totalSeconds / 60L;
        long seconds = totalSeconds % 60L;
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }
}
