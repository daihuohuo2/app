package com.xuehai.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.xuehai.app.R;
import com.xuehai.app.model.AppUsageInfo;

import java.util.ArrayList;
import java.util.List;

/** RecyclerView adapter for study and entertainment app usage lists. */
public class AppUsageAdapter extends RecyclerView.Adapter<AppUsageAdapter.UsageViewHolder> {
    private final List<AppUsageInfo> data = new ArrayList<>();

    /** Replaces the adapter data. */
    public void submitList(List<AppUsageInfo> items) {
        data.clear();
        if (items != null) {
            data.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UsageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_app_usage, parent, false);
        return new UsageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UsageViewHolder holder, int position) {
        AppUsageInfo info = data.get(position);
        holder.name.setText(info.getAppName());
        holder.category.setText(info.getCategory());
        holder.minutes.setText(info.getMinutes() + " 分钟");
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    /** ViewHolder for one usage item row. */
    static class UsageViewHolder extends RecyclerView.ViewHolder {
        private final TextView name;
        private final TextView category;
        private final TextView minutes;

        /** Binds row views. */
        UsageViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tv_app_name);
            category = itemView.findViewById(R.id.tv_app_category);
            minutes = itemView.findViewById(R.id.tv_app_minutes);
        }
    }
}
