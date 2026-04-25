package com.xuehai.app.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.xuehai.app.R;
import com.xuehai.app.adapter.CardAdapter;
import com.xuehai.app.dialog.CardDetailDialog;
import com.xuehai.app.model.Card;
import com.xuehai.app.util.GachaHelper;
import com.xuehai.app.util.SharedPreferencesHelper;

import java.util.List;

/** Card bag fragment that shows collection progress and rarity filters. */
public class BagFragment extends Fragment {
    private SharedPreferencesHelper preferencesHelper;
    private CardAdapter cardAdapter;
    private TextView tvCollectionProgress;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_bag, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        preferencesHelper = new SharedPreferencesHelper(requireContext());
        tvCollectionProgress = view.findViewById(R.id.tv_collection_progress);
        RecyclerView recyclerView = view.findViewById(R.id.rv_cards);
        recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        cardAdapter = new CardAdapter(requireContext(), GachaHelper.getAllCards(), this::showCardDetail);
        recyclerView.setAdapter(cardAdapter);
        bindFilter(view.findViewById(R.id.btn_filter_all), "全部");
        bindFilter(view.findViewById(R.id.btn_filter_n), "N");
        bindFilter(view.findViewById(R.id.btn_filter_r), "R");
        bindFilter(view.findViewById(R.id.btn_filter_sr), "SR");
        bindFilter(view.findViewById(R.id.btn_filter_ssr), "SSR");
        bindFilter(view.findViewById(R.id.btn_filter_sss), "SSS");
    }

    @Override
    public void onResume() {
        super.onResume();
        List<String> collected = preferencesHelper.getCollectedCards();
        cardAdapter.setCollectedIds(collected);
        tvCollectionProgress.setText("已收集 " + collected.size() + " / " + GachaHelper.getAllCards().size() + " 张卡牌");
    }

    /** Connects one filter button to the adapter. */
    private void bindFilter(MaterialButton button, String rarity) {
        button.setOnClickListener(v -> cardAdapter.setFilter(rarity));
    }

    /** Opens the selected card in a detail dialog. */
    private void showCardDetail(Card card) {
        CardDetailDialog.newInstance(card).show(getParentFragmentManager(), "card_detail");
    }
}
