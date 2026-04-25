package com.xuehai.app.dialog;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.xuehai.app.R;
import com.xuehai.app.model.Card;
import com.xuehai.app.util.CardArtHelper;

/** Dialog that shows the full information for one collected card. */
public class CardDetailDialog extends DialogFragment {
    private static final String KEY_CARD = "key_card";

    /** Creates a dialog instance for the selected card. */
    public static CardDetailDialog newInstance(Card card) {
        CardDetailDialog dialog = new CardDetailDialog();
        Bundle bundle = new Bundle();
        bundle.putSerializable(KEY_CARD, card);
        dialog.setArguments(bundle);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_card_detail, null, false);
        Card card = (Card) requireArguments().getSerializable(KEY_CARD);
        ((TextView) view.findViewById(R.id.tv_dialog_card_name)).setText(card.getName());
        ((TextView) view.findViewById(R.id.tv_dialog_card_rarity)).setText(card.getRarity());
        ((TextView) view.findViewById(R.id.tv_dialog_card_stats)).setText("专注 " + card.getFocus() + " / 意志 " + card.getWill() + " / 智识 " + card.getWisdom());
        ((TextView) view.findViewById(R.id.tv_dialog_card_desc)).setText(card.getDescription());
        
        android.widget.ImageView ivImage = view.findViewById(R.id.iv_dialog_card_image);
        CardArtHelper.bindCardArt(ivImage, card);

        return new AlertDialog.Builder(requireContext()).setView(view).setPositiveButton(R.string.dialog_close, null).create();
    }
}
