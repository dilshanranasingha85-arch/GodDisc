package com.example.goddisc;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public final class DiscItemFactory {
    private final NamespacedKey discKey;

    public DiscItemFactory(GodDiscPlugin plugin) {
        this.discKey = new NamespacedKey(plugin, "disc_type");
    }

    public ItemStack create(DiscType type) {
        ItemStack stack = new ItemStack(type.baseMaterial());
        ItemMeta meta = stack.getItemMeta();
        NamedTextColor color = type == DiscType.GOD ? NamedTextColor.RED : NamedTextColor.GOLD;

        meta.displayName(Component.text(type.displayName(), color)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("Right-click to throw • Ricochets & returns", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text(type == DiscType.GOD
                        ? "Chains 10 targets • Lightning • Death Ban"
                        : "Tier: " + type.name(), NamedTextColor.DARK_GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));
        meta.setUnbreakable(true);
        meta.setCustomModelData(type.customModelData());
        meta.getPersistentDataContainer().set(discKey, PersistentDataType.STRING, type.name());
        stack.setItemMeta(meta);
        return stack;
    }

    public DiscType readType(ItemStack stack) {
        if (stack == null || !stack.hasItemMeta()) return null;
        String raw = stack.getItemMeta().getPersistentDataContainer()
                .get(discKey, PersistentDataType.STRING);
        if (raw == null) return null;
        try {
            return DiscType.valueOf(raw);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}
