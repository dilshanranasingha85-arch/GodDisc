package com.example.goddisc;

import org.bukkit.Material;

public enum DiscType {
    WOOD("Wood Throwing Disc", Material.MUSIC_DISC_13, 1001),
    STONE("Stone Throwing Disc", Material.MUSIC_DISC_CAT, 1002),
    COPPER("Copper Throwing Disc", Material.MUSIC_DISC_BLOCKS, 1003),
    GOLD("Gold Throwing Disc", Material.MUSIC_DISC_CHIRP, 1004),
    IRON("Iron Throwing Disc", Material.MUSIC_DISC_FAR, 1005),
    EMERALD("Emerald Throwing Disc", Material.MUSIC_DISC_MALL, 1006),
    DIAMOND("Diamond Throwing Disc", Material.MUSIC_DISC_MELLOHI, 1007),
    AMETHYST("Amethyst Throwing Disc", Material.MUSIC_DISC_STAL, 1008),
    NETHERITE("Netherite Throwing Disc", Material.MUSIC_DISC_STRAD, 1009),
    GOD("God Disc", Material.MUSIC_DISC_5, 1010);

    private final String displayName;
    private final Material baseMaterial;
    private final int customModelData;

    DiscType(String displayName, Material baseMaterial, int customModelData) {
        this.displayName = displayName;
        this.baseMaterial = baseMaterial;
        this.customModelData = customModelData;
    }

    public String displayName() { return displayName; }
    public Material baseMaterial() { return baseMaterial; }
    public int customModelData() { return customModelData; }
}
