package com.xuehai.app.model;

import java.io.Serializable;

/** Card model used by the gacha and bag screens. */
public class Card implements Serializable {
    private final String id;
    private final String name;
    private final String rarity;
    private final int focus;
    private final int will;
    private final int wisdom;
    private final String description;

    /** Creates one immutable card record. */
    public Card(String id, String name, String rarity, int focus, int will, int wisdom, String description) {
        this.id = id;
        this.name = name;
        this.rarity = rarity;
        this.focus = focus;
        this.will = will;
        this.wisdom = wisdom;
        this.description = description;
    }

    /** Returns the card id. */
    public String getId() {
        return id;
    }

    /** Returns the card name. */
    public String getName() {
        return name;
    }

    /** Returns the rarity string. */
    public String getRarity() {
        return rarity;
    }

    /** Returns the focus value. */
    public int getFocus() {
        return focus;
    }

    /** Returns the will value. */
    public int getWill() {
        return will;
    }

    /** Returns the wisdom value. */
    public int getWisdom() {
        return wisdom;
    }

    /** Returns the description text. */
    public String getDescription() {
        return description;
    }
}
