package com.xuehai.app.util;

import android.text.TextUtils;

import com.xuehai.app.model.Card;
import com.xuehai.app.model.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Helper methods for cards, rarities and knowledge power calculations. */
public final class GachaHelper {
    private static final Random RANDOM = new Random();

    private GachaHelper() {
    }

    /** Returns all configured cards as model objects. */
    public static List<Card> getAllCards() {
        List<Card> cards = new ArrayList<>();
        for (String[] raw : Constants.CARDS) {
            cards.add(new Card(raw[0], raw[1], raw[2], Integer.parseInt(raw[3]), Integer.parseInt(raw[4]), Integer.parseInt(raw[5]), raw[6]));
        }
        return cards;
    }

    /** Draws one card based on the configured rarity rates. */
    public static Card drawCard() {
        String rarity = pickRarity();
        List<Card> pool = new ArrayList<>();
        for (Card card : getAllCards()) {
            if (TextUtils.equals(card.getRarity(), rarity)) {
                pool.add(card);
            }
        }
        return pool.get(RANDOM.nextInt(pool.size()));
    }

    /** Returns one card by id. */
    public static Card getCardById(String id) {
        for (Card card : getAllCards()) {
            if (TextUtils.equals(card.getId(), id)) {
                return card;
            }
        }
        return null;
    }

    /** Calculates the total knowledge power from collected cards. */
    public static int calculateKnowledgePower(List<String> collectedIds) {
        int total = 0;
        for (String id : collectedIds) {
            Card card = getCardById(id);
            if (card != null) {
                total += card.getFocus() + card.getWill() + card.getWisdom();
            }
        }
        return total;
    }

    /** Maps a rarity to the configured color resource name. */
    public static int getRarityColor(String rarity) {
        switch (rarity) {
            case "R":
                return android.R.color.holo_blue_light;
            case "SR":
                return android.R.color.holo_purple;
            case "SSR":
                return android.R.color.holo_orange_light;
            case "SSS":
                return android.R.color.holo_red_light;
            default:
                return android.R.color.darker_gray;
        }
    }

    /** Picks a rarity from the configured weighted distribution. */
    private static String pickRarity() {
        float value = RANDOM.nextFloat();
        if (value < Constants.GACHA_SSS) {
            return "SSS";
        }
        if (value < Constants.GACHA_SSS + Constants.GACHA_SSR) {
            return "SSR";
        }
        if (value < Constants.GACHA_SSS + Constants.GACHA_SSR + Constants.GACHA_SR) {
            return "SR";
        }
        if (value < Constants.GACHA_SSS + Constants.GACHA_SSR + Constants.GACHA_SR + Constants.GACHA_R) {
            return "R";
        }
        return "N";
    }
}
