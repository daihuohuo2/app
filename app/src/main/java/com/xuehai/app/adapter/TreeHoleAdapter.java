package com.xuehai.app.adapter;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.xuehai.app.R;
import com.xuehai.app.model.Constants;
import com.xuehai.app.model.TreeHoleEntry;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** RecyclerView adapter for the tree hole entry list. */
public class TreeHoleAdapter extends RecyclerView.Adapter<TreeHoleAdapter.TreeHoleViewHolder> {
    /** Long-click callback for deletion. */
    public interface OnEntryLongClickListener {
        void onEntryLongClick(TreeHoleEntry entry);
    }

    private final List<TreeHoleEntry> data = new ArrayList<>();
    private final Set<String> expandedIds = new HashSet<>();
    private final OnEntryLongClickListener listener;

    /** Creates the adapter with a long click callback. */
    public TreeHoleAdapter(OnEntryLongClickListener listener) {
        this.listener = listener;
    }

    /** Replaces all tree hole rows. */
    public void submitList(List<TreeHoleEntry> items) {
        data.clear();
        if (items != null) {
            data.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TreeHoleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tree_hole, parent, false);
        return new TreeHoleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TreeHoleViewHolder holder, int position) {
        TreeHoleEntry entry = data.get(position);
        holder.emoji.setText(resolveEmoji(entry.getMood()));
        holder.date.setText(entry.getDate());
        holder.content.setText(entry.getContent());
        boolean expanded = expandedIds.contains(entry.getId());
        holder.content.setMaxLines(expanded ? Integer.MAX_VALUE : 2);
        holder.expandHint.setText(expanded ? "点击收起" : "点击展开");
        holder.itemView.setOnClickListener(v -> {
            if (expandedIds.contains(entry.getId())) {
                expandedIds.remove(entry.getId());
            } else {
                expandedIds.add(entry.getId());
            }
            notifyItemChanged(holder.getBindingAdapterPosition());
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onEntryLongClick(entry);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    /** Returns the configured emoji for a mood label. */
    private String resolveEmoji(String mood) {
        for (int i = 0; i < Constants.MOODS.length; i++) {
            if (TextUtils.equals(Constants.MOODS[i], mood)) {
                return Constants.MOOD_EMOJIS[i];
            }
        }
        return "🌙";
    }

    /** ViewHolder for one tree hole row. */
    static class TreeHoleViewHolder extends RecyclerView.ViewHolder {
        private final TextView emoji;
        private final TextView date;
        private final TextView content;
        private final TextView expandHint;

        /** Finds row widgets. */
        TreeHoleViewHolder(@NonNull View itemView) {
            super(itemView);
            emoji = itemView.findViewById(R.id.tv_mood_emoji);
            date = itemView.findViewById(R.id.tv_tree_date);
            content = itemView.findViewById(R.id.tv_tree_content);
            expandHint = itemView.findViewById(R.id.tv_expand_hint);
        }
    }
}
