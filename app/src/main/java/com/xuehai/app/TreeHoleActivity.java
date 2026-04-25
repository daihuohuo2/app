package com.xuehai.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.xuehai.app.adapter.TreeHoleAdapter;
import com.xuehai.app.dialog.TreeHoleWriteDialog;
import com.xuehai.app.model.TreeHoleEntry;
import com.xuehai.app.util.TreeHoleHelper;

import java.util.List;

/** Activity that displays the full tree hole journal list. */
public class TreeHoleActivity extends AppCompatActivity {
    private TreeHoleAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tree_hole);
        RecyclerView recyclerView = findViewById(R.id.rv_tree_hole);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TreeHoleAdapter(this::confirmDeleteEntry);
        recyclerView.setAdapter(adapter);
        findViewById(R.id.btn_back_tree_hole).setOnClickListener(v -> finish());
        findViewById(R.id.btn_month_summary).setOnClickListener(v -> startActivity(new Intent(this, TreeHoleSummaryActivity.class)));
        findViewById(R.id.fab_tree_write).setOnClickListener(v -> TreeHoleWriteDialog.newInstance().show(getSupportFragmentManager(), "tree_hole_write"));
        getSupportFragmentManager().setFragmentResultListener("tree_hole_added", this, (requestKey, result) -> loadEntries());
        loadEntries();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEntries();
    }

    /** Loads entries and updates the empty state. */
    private void loadEntries() {
        List<TreeHoleEntry> entries = TreeHoleHelper.getAllEntries(this);
        adapter.submitList(entries);
        findViewById(R.id.tv_tree_empty).setVisibility(entries.isEmpty() ? android.view.View.VISIBLE : android.view.View.GONE);
    }

    /** Asks the user to confirm entry deletion. */
    private void confirmDeleteEntry(TreeHoleEntry entry) {
        new AlertDialog.Builder(this)
                .setTitle("删除记录")
                .setMessage("确定删除这一条树洞记录吗？")
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton("删除", (dialog, which) -> {
                    TreeHoleHelper.deleteEntry(this, entry.getId());
                    loadEntries();
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}
