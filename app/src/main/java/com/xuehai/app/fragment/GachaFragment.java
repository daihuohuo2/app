package com.xuehai.app.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.xuehai.app.R;
import com.xuehai.app.dialog.GachaResultDialog;
import com.xuehai.app.model.Card;
import com.xuehai.app.util.GachaHelper;
import com.xuehai.app.util.SharedPreferencesHelper;

import java.util.List;

/** Gacha fragment where users spend tickets to draw cards. */
public class GachaFragment extends Fragment {
    private SharedPreferencesHelper preferencesHelper;
    private TextView tvGachaTickets;
    private TextView tvPreviewRarity;
    private TextView tvPreviewName;
    private TextView tvPreviewDesc;
    private MaterialButton btnGachaOnce;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_gacha, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        preferencesHelper = new SharedPreferencesHelper(requireContext());
        tvGachaTickets = view.findViewById(R.id.tv_gacha_tickets);
        tvPreviewRarity = view.findViewById(R.id.tv_preview_rarity);
        tvPreviewName = view.findViewById(R.id.tv_preview_name);
        tvPreviewDesc = view.findViewById(R.id.tv_preview_desc);
        btnGachaOnce = view.findViewById(R.id.btn_gacha_once);
        btnGachaOnce.setOnClickListener(v -> drawOnce());
        renderTickets();
        renderPreview(null);
    }

    @Override
    public void onResume() {
        super.onResume();
        renderTickets();
    }

    /** Executes one gacha draw if the user has tickets. */
    private void drawOnce() {
        if (preferencesHelper.getGachaTickets() <= 0) {
            Toast.makeText(requireContext(), "抽卡次数不足", Toast.LENGTH_SHORT).show();
            return;
        }
        Card card = GachaHelper.drawCard();
        preferencesHelper.addGachaTickets(-1);
        preferencesHelper.setTotalGachaCount(preferencesHelper.getTotalGachaCount() + 1);
        List<String> collected = preferencesHelper.getCollectedCards();
        if (!collected.contains(card.getId())) {
            collected.add(card.getId());
            preferencesHelper.setCollectedCards(collected);
        }
        renderTickets();
        renderPreview(card);
        GachaResultDialog.newInstance(card).show(getParentFragmentManager(), "gacha_result");
    }

    /** Updates the ticket counter. */
    private void renderTickets() {
        tvGachaTickets.setText(String.valueOf(preferencesHelper.getGachaTickets()));
    }

    /** Updates the preview card panel. */
    private void renderPreview(@Nullable Card card) {
        if (card == null) {
            tvPreviewRarity.setText("点击中央按钮，开始你的知识召唤");
            tvPreviewName.setText("今日卡池开放中");
            tvPreviewDesc.setText("完成自习、签到和使用时长奖励都可以获得抽卡次数。N 到 SSS 全卡池均已开放。 ");
            return;
        }
        tvPreviewRarity.setText(card.getRarity());
        tvPreviewName.setText(card.getName());
        tvPreviewDesc.setText(card.getDescription());
    }
}
