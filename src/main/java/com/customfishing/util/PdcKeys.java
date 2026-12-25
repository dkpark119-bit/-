package com.customfishing.util;

import com.customfishing.CustomFishingPlugin;
import org.bukkit.NamespacedKey;

public class PdcKeys {
    public final NamespacedKey zoneTool;

    // Fish item keys
    public final NamespacedKey fishId;
    public final NamespacedKey fishGrade;
    public final NamespacedKey fishLength;
    public final NamespacedKey fishPrice;

    // Rod item keys
    public final NamespacedKey rodId;
    public final NamespacedKey rodCurDurability;
    public final NamespacedKey rodEnhanceCount;
    public final NamespacedKey rodBonusSpeed;
    public final NamespacedKey rodBonusDouble;
    public final NamespacedKey rodBonusLuck;

    // Scroll item keys
    public final NamespacedKey scrollType;
    public final NamespacedKey scrollSuccess;
    public final NamespacedKey scrollFail;
    public final NamespacedKey scrollDestroy;
    public final NamespacedKey scrollAmount;

    public PdcKeys(CustomFishingPlugin plugin) {
        this.zoneTool = new NamespacedKey(plugin, "zone_tool");

        this.fishId = new NamespacedKey(plugin, "fish_id");
        this.fishGrade = new NamespacedKey(plugin, "fish_grade");
        this.fishLength = new NamespacedKey(plugin, "fish_length");
        this.fishPrice = new NamespacedKey(plugin, "fish_price");

        this.rodId = new NamespacedKey(plugin, "rod_id");
        this.rodCurDurability = new NamespacedKey(plugin, "rod_cur_durability");
        this.rodEnhanceCount = new NamespacedKey(plugin, "rod_enhance_count");
        this.rodBonusSpeed = new NamespacedKey(plugin, "rod_bonus_speed");
        this.rodBonusDouble = new NamespacedKey(plugin, "rod_bonus_double");
        this.rodBonusLuck = new NamespacedKey(plugin, "rod_bonus_luck");

        this.scrollType = new NamespacedKey(plugin, "scroll_type");
        this.scrollSuccess = new NamespacedKey(plugin, "scroll_success");
        this.scrollFail = new NamespacedKey(plugin, "scroll_fail");
        this.scrollDestroy = new NamespacedKey(plugin, "scroll_destroy");
        this.scrollAmount = new NamespacedKey(plugin, "scroll_amount");
    }
}
