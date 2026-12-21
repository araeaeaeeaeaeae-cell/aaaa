package com.hostiletame.config;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.List;

public class MobTameRule {
    public boolean enabled = true;
    public List<String> tameItems = List.of();
    public float tameChance = 0.33f;
    public float healAmount = 6.0f;
    public float tamedMaxHealth = 30.0f;

    public MobTameRule() {
    }

    public MobTameRule(boolean enabled, List<String> tameItems, float tameChance, float healAmount, float tamedMaxHealth) {
        this.enabled = enabled;
        this.tameItems = tameItems;
        this.tameChance = tameChance;
        this.healAmount = healAmount;
        this.tamedMaxHealth = tamedMaxHealth;
    }

    public boolean matchesItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item held = stack.getItem();
        for (String id : tameItems) {
            Identifier identifier = Identifier.tryParse(id.contains(":") ? id : "minecraft:" + id);
            if (identifier != null && Registries.ITEM.containsId(identifier)) {
                if (Registries.ITEM.get(identifier) == held) {
                    return true;
                }
            }
        }
        return false;
    }
}
