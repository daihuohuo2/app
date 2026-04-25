package com.xuehai.app.fragment;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Pair;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.xuehai.app.R;
import com.xuehai.app.TreeHoleActivity;
import com.xuehai.app.TreeHoleSummaryActivity;
import com.xuehai.app.adapter.AchievementAdapter;
import com.xuehai.app.model.Constants;
import com.xuehai.app.util.GachaHelper;
import com.xuehai.app.util.SharedPreferencesHelper;

import java.util.ArrayList;
import java.util.List;

/** Profile fragment showing progress statistics, shortcuts and achievements. */
public class ProfileFragment extends Fragment {
    private SharedPreferencesHelper preferencesHelper;
    private AchievementAdapter achievementAdapter;
    private TextView tvProfileNickname;
    private TextView tvProfileLevel;
    private TextView tvProfileStudyCount;
    private TextView tvProfileStudyMinutes;
    private TextView tvProfileGachaCount;
    private TextView tvProfileCollectRate;
        private TextView tvProfileAvatar;

    private boolean isAchievementsExpanded = false;
        private static final String[] AVATAR_LABELS = {"晨光学者", "星轨旅人", "深海藏书", "月下灯塔", "浮岛来客", "白羽使者"};
        private static final String[] AVATAR_SYMBOLS = {"学", "星", "书", "月", "舟", "羽"};
        private static final int[][] AVATAR_COLORS = {
            {0xFFFFB36B, 0xFF4A90D9},
            {0xFF7F7BFF, 0xFF4FC3F7},
            {0xFF34C7A1, 0xFF4A90D9},
            {0xFF8E6CFF, 0xFFE77CC3},
            {0xFF4A90D9, 0xFF89C8FF},
            {0xFFFF8A8A, 0xFFFFC36E}
        };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        preferencesHelper = new SharedPreferencesHelper(requireContext());
        bindViews(view);
        RecyclerView recyclerView = view.findViewById(R.id.rv_achievements);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        achievementAdapter = new AchievementAdapter();
        recyclerView.setAdapter(achievementAdapter);
        view.findViewById(R.id.item_tree_hole).setOnClickListener(v -> startActivity(new Intent(requireContext(), TreeHoleActivity.class)));
        view.findViewById(R.id.item_tree_summary).setOnClickListener(v -> startActivity(new Intent(requireContext(), TreeHoleSummaryActivity.class)));
        view.findViewById(R.id.btn_reset_data).setOnClickListener(v -> confirmReset());
        view.findViewById(R.id.btn_change_nickname).setOnClickListener(v -> editNickname());
        view.findViewById(R.id.btn_change_avatar).setOnClickListener(v -> editAvatar());
        
        View headerAchievements = view.findViewById(R.id.header_achievements);
        ImageView ivExpand = view.findViewById(R.id.iv_achievements_expand);
        
        headerAchievements.setOnClickListener(v -> {
            isAchievementsExpanded = !isAchievementsExpanded;
            recyclerView.setVisibility(isAchievementsExpanded ? View.VISIBLE : View.GONE);
            ivExpand.setRotation(isAchievementsExpanded ? 180f : 0f);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        renderProfile();
    }

    /** Finds fragment views. */
    private void bindViews(View view) {
        tvProfileNickname = view.findViewById(R.id.tv_profile_nickname);
        tvProfileLevel = view.findViewById(R.id.tv_profile_level);
        tvProfileStudyCount = view.findViewById(R.id.tv_profile_study_count);
        tvProfileStudyMinutes = view.findViewById(R.id.tv_profile_study_minutes);
        tvProfileGachaCount = view.findViewById(R.id.tv_profile_gacha_count);
        tvProfileCollectRate = view.findViewById(R.id.tv_profile_collect_rate);
        tvProfileAvatar = view.findViewById(R.id.tv_profile_avatar);
    }

    /** Updates the whole profile screen from preferences. */
    private void renderProfile() {
        int totalCards = GachaHelper.getAllCards().size();
        int collectedCount = preferencesHelper.getCollectedCards().size();
        tvProfileNickname.setText(preferencesHelper.getNickname());
        tvProfileLevel.setText("Lv." + preferencesHelper.getLevel() + " · 总经验 " + preferencesHelper.getExp());
        tvProfileStudyCount.setText(String.valueOf(preferencesHelper.getTotalStudyCount()));
        tvProfileStudyMinutes.setText(preferencesHelper.getTotalStudyMinutes() + " 分钟");
        tvProfileGachaCount.setText(String.valueOf(preferencesHelper.getTotalGachaCount()));
        tvProfileCollectRate.setText(collectedCount + "/" + totalCards);
        applyAvatarStyle(tvProfileAvatar, preferencesHelper.getProfileAvatar(), true);
        achievementAdapter.submitList(buildAchievements(totalCards, collectedCount));
    }

    /** Renders the selected avatar style into the target badge view. */
    private void applyAvatarStyle(TextView target, int avatarIndex, boolean large) {
        int safeIndex = Math.max(0, Math.min(AVATAR_SYMBOLS.length - 1, avatarIndex));
        int[] palette = AVATAR_COLORS[safeIndex];
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{palette[0], palette[1]}
        );
        drawable.setCornerRadius(large ? 28f : 24f);
        target.setBackground(drawable);
        target.setText(AVATAR_SYMBOLS[safeIndex]);
    }

    /** Builds the achievement list according to current user state. */
    private List<Pair<String, Boolean>> buildAchievements(int totalCards, int collectedCount) {
        List<Pair<String, Boolean>> list = new ArrayList<>();
        list.add(new Pair<>(Constants.ACHIEVEMENTS[0], preferencesHelper.getTotalStudyCount() >= 1));
        list.add(new Pair<>(Constants.ACHIEVEMENTS[1], preferencesHelper.getTotalStudyCount() >= 10));
        list.add(new Pair<>(Constants.ACHIEVEMENTS[2], preferencesHelper.getTotalStudyMinutes() >= 600));
        list.add(new Pair<>(Constants.ACHIEVEMENTS[3], preferencesHelper.getTotalGachaCount() >= 1));
        list.add(new Pair<>(Constants.ACHIEVEMENTS[4], collectedCount >= totalCards));
        list.add(new Pair<>(Constants.ACHIEVEMENTS[5], preferencesHelper.getConsecutiveLowEntertainDays() >= 7));
        list.add(new Pair<>(Constants.ACHIEVEMENTS[6], preferencesHelper.getStudyAppMinutesToday() >= 180));
        list.add(new Pair<>(Constants.ACHIEVEMENTS[7], preferencesHelper.getTreeHoleEntries().size() >= 10));
        list.add(new Pair<>(Constants.ACHIEVEMENTS[8], !preferencesHelper.getTreeHoleLastSummaryMonth().isEmpty()));
        return list;
    }

    /** Shows a reset confirmation dialog and clears all state on approval. */
    private void confirmReset() {
        new AlertDialog.Builder(requireContext())
                .setTitle("重置数据")
                .setMessage("这会清空你的学习记录、树洞和卡牌收集，是否继续？")
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton("确认", (dialog, which) -> {
                    preferencesHelper.resetAllData();
                    renderProfile();
                    Toast.makeText(requireContext(), "已清空本地数据", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void editNickname() {
        EditText input = new EditText(requireContext());
        input.setText(preferencesHelper.getNickname());
        new AlertDialog.Builder(requireContext())
                .setTitle("修改昵称")
                .setView(input)
                .setPositiveButton("保存", (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        preferencesHelper.setNickname(newName);
                        renderProfile();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void editAvatar() {
        int selected = preferencesHelper.getProfileAvatar();
        new AlertDialog.Builder(requireContext())
                .setTitle("选择头像主题")
                .setSingleChoiceItems(AVATAR_LABELS, selected, (dialog, which) -> selectedAvatar(which, dialog))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void selectedAvatar(int avatarIndex, android.content.DialogInterface dialog) {
        preferencesHelper.setProfileAvatar(avatarIndex);
        renderProfile();
        Toast.makeText(requireContext(), "头像主题已更新", Toast.LENGTH_SHORT).show();
        dialog.dismiss();
    }
}
