package com.xuehai.app.dialog;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.chip.ChipGroup;
import com.xuehai.app.R;
import com.xuehai.app.util.TreeHoleHelper;

/** Dialog used to add one new private tree hole entry. */
public class TreeHoleWriteDialog extends DialogFragment {
    /** Creates a new instance of the write dialog. */
    public static TreeHoleWriteDialog newInstance() {
        return new TreeHoleWriteDialog();
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_tree_hole_write, null, false);
        ChipGroup chipGroup = view.findViewById(R.id.chip_group_mood);
        EditText editText = view.findViewById(R.id.et_tree_content);
        return new AlertDialog.Builder(requireContext())
                .setTitle(R.string.tree_hole_write_title)
                .setView(view)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.write_down, (dialog, which) -> {
                    String mood = resolveMood(chipGroup.getCheckedChipId());
                    String content = editText.getText() == null ? "" : editText.getText().toString().trim();
                    if (content.isEmpty()) {
                        Toast.makeText(requireContext(), "先写点什么吧", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    TreeHoleHelper.addEntry(requireContext(), content, mood);
                    Toast.makeText(requireContext(), R.string.tree_hole_write_success, Toast.LENGTH_SHORT).show();
                    getParentFragmentManager().setFragmentResult("tree_hole_added", new Bundle());
                })
                .create();
    }

    /** Maps the selected chip id to a mood string. */
    private String resolveMood(int checkedChipId) {
        if (checkedChipId == R.id.chip_sad) {
            return "难过";
        }
        if (checkedChipId == R.id.chip_anxious) {
            return "焦虑";
        }
        if (checkedChipId == R.id.chip_calm) {
            return "平静";
        }
        if (checkedChipId == R.id.chip_angry) {
            return "愤怒";
        }
        if (checkedChipId == R.id.chip_confused) {
            return "迷茫";
        }
        if (checkedChipId == R.id.chip_touched) {
            return "感动";
        }
        if (checkedChipId == R.id.chip_lonely) {
            return "孤独";
        }
        return "开心";
    }
}
