package com.xuehai.app.adapter;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.xuehai.app.R;
import com.xuehai.app.model.Card;
import com.xuehai.app.util.CardArtHelper;

import java.util.ArrayList;
import java.util.List;

/** RecyclerView adapter for the collected card bag grid. */
public class CardAdapter extends RecyclerView.Adapter<CardAdapter.CardViewHolder> {
    /** Click callback for unlocked cards. */
    public interface OnCardClickListener {
        void onCardClick(Card card);
    }

    private final Context context;
    private final List<Card> allCards;
    private final List<Card> visibleCards = new ArrayList<>();
    private final List<String> collectedIds = new ArrayList<>();
    private final OnCardClickListener listener;
    private String rarityFilter = "全部";

    /** Creates the card adapter. */
    public CardAdapter(Context context, List<Card> cards, OnCardClickListener listener) {
        this.context = context;
        this.allCards = cards;
        this.listener = listener;
        this.visibleCards.addAll(cards);
    }

    /** Updates the rarity filter. */
    public void setFilter(String rarity) {
        rarityFilter = rarity;
        visibleCards.clear();
        for (Card card : allCards) {
            if (TextUtils.equals("全部", rarity) || TextUtils.equals(card.getRarity(), rarity)) {
                visibleCards.add(card);
            }
        }
        notifyDataSetChanged();
    }

    /** Replaces the collected card id list. */
    public void setCollectedIds(List<String> ids) {
        collectedIds.clear();
        if (ids != null) {
            collectedIds.addAll(ids);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_card, parent, false);
        return new CardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CardViewHolder holder, int position) {
        Card card = visibleCards.get(position);
        boolean collected = collectedIds.contains(card.getId());
        holder.rarity.setText(card.getRarity());
        holder.name.setText(collected ? card.getName() : "???");
        holder.stats.setText(collected ? "专注 " + card.getFocus() + " / 意志 " + card.getWill() + " / 智识 " + card.getWisdom() : "未获得");
        holder.locked.setVisibility(collected ? View.GONE : View.VISIBLE);
        holder.cardView.setStrokeColor(resolveStrokeColor(card.getRarity()));
        holder.cardView.setCardBackgroundColor(collected ? ContextCompat.getColor(context, R.color.card_bg) : Color.parseColor("#F5F6F8"));

        CardArtHelper.bindCardArt(holder.ivImage, card);
        
        if (!collected) {
            holder.ivImage.setAlpha(0.3f);
            holder.vLockedOverlay.setVisibility(View.VISIBLE);
        } else {
            holder.ivImage.setAlpha(1.0f);
            holder.vLockedOverlay.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (collected && listener != null) {
                listener.onCardClick(card);
            }
        });
    }

    @Override
    public int getItemCount() {
        return visibleCards.size();
    }

    /** Maps a rarity string to the configured stroke color. */
    private int resolveStrokeColor(String rarity) {
        if (TextUtils.equals("R", rarity)) {
            return ContextCompat.getColor(context, R.color.r_color);
        }
        if (TextUtils.equals("SR", rarity)) {
            return ContextCompat.getColor(context, R.color.sr_color);
        }
        if (TextUtils.equals("SSR", rarity)) {
            return ContextCompat.getColor(context, R.color.ssr_color);
        }
        if (TextUtils.equals("SSS", rarity)) {
            return ContextCompat.getColor(context, R.color.sss_start);
        }
        return ContextCompat.getColor(context, R.color.n_color);
    }

    /** ViewHolder for one card tile. */
    static class CardViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView cardView;
        private final TextView rarity;
        private final TextView name;
        private final TextView stats;
        private final TextView locked;
        private final android.widget.ImageView ivImage;
        private final View vLockedOverlay;

        /** Finds tile widgets. */
        CardViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.card_root);
            rarity = itemView.findViewById(R.id.tv_card_rarity);
            name = itemView.findViewById(R.id.tv_card_name);
            stats = itemView.findViewById(R.id.tv_card_stats);
            locked = itemView.findViewById(R.id.tv_card_locked);
            ivImage = itemView.findViewById(R.id.iv_card_image);
            vLockedOverlay = itemView.findViewById(R.id.v_card_locked_overlay);
        }
    }
}
