package com.example.goddisc;

import org.bukkit.Material;

public enum DiscType {
    WOOD("Wood Disc", Material.OAK_BOAT, Material.OAK_PLANKS, 4.0),
    STONE("Stone Disc", Material.COBBLESTONE, Material.COBBLESTONE, 5.5),
    COPPER("Copper Disc", Material.COPPER_INGOT, Material.COPPER_INGOT, 6.5),
    GOLD("Gold Disc", Material.GOLD_INGOT, Material.GOLD_INGOT, 7.5),
    IRON("Iron Disc", Material.IRON_INGOT, Material.IRON_INGOT, 8.5),
    EMERALD("Emerald Disc", Material.EMERALD, Material.EMERALD, 10.0),
    DIAMOND("Diamond Disc", Material.DIAMOND, Material.DIAMOND, 11.5),
    AMETHYST("Amethyst Disc", Material.AMETHYST_SHARD, Material.AMETHYST_SHARD, 12.5),
    NETHERITE("Netherite Disc", Material.NETHERITE_INGOT, Material.NETHERITE_INGOT, 14.5),
    GOD("God Disc", Material.MUSIC_DISC_5, Material.NETHER_STAR, 999.0);

    private final String displayName;
    private final Material icon;
    private final Material ingredient;
    private final double defaultDamage;

    DiscType(String displayName, Material icon, Material ingredient, double defaultDamage) {
        this.displayName = displayName;
        this.icon = icon;
        this.ingredient = ingredient;
        this.defaultDamage = defaultDamage;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Material getIcon() {
        return icon;
    }

    public Material getIngredient() {
        return ingredient;
    }

    public double getDefaultDamage() {
        return defaultDamage;
    }

    public static DiscType fromInput(String input) {
        if (input == null) {
            return null;
        }
        try {
            return DiscType.valueOf(input.trim().toUpperCase());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}
