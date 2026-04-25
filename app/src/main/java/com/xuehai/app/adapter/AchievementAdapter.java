package com.xuehai.app.adapter;

import android.util.Pair;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.xuehai.app.R;

import java.util.ArrayList;
import java.util.List;

/** RecyclerView adapter for the profile achievements list. */
public class AchievementAdapter extends RecyclerView.Adapter<AchievementAdapter.AchievementViewHolder> {
    private final List<Pair<String, Boolean>> achievements = new ArrayList<>();

    /** Replaces the achievements list. */
    public void submitList(List<Pair<String, Boolean>> items) {
        achievements.clear();
        if (items != null) {
            achievements.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AchievementViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_achievement, parent, false);
        return new AchievementViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AchievementViewHolder holder, int position) {
        Pair<String, Boolean> item = achievements.get(position);
        holder.name.setText(item.first);
        holder.status.setText(Boolean.TRUE.equals(item.second) ? "已完成" : "未解锁");
    }

    @Override
    public int getItemCount() {
        return achievements.size();
    }

    /** ViewHolder for one achievement row. */
    static class AchievementViewHolder extends RecyclerView.ViewHolder {
        private final TextView name;
        private final TextView status;

        /** Finds the row widgets. */
        AchievementViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tv_achievement_name);
            status = itemView.findViewById(R.id.tv_achievement_status);
        }
    }
}
