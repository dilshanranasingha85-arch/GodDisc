package com.example.goddisc;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public final class DiscItemFactory {
    private final GodDiscPlugin plugin;
    private final NamespacedKey discTypeKey;

    public DiscItemFactory(GodDiscPlugin plugin) {
        this.plugin = plugin;
        this.discTypeKey = new NamespacedKey(plugin, "disc_type");
    }

    public ItemStack createDisc(DiscType type, int amount) {
        ItemStack item = new ItemStack(type.getIcon(), Math.max(1, amount));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            NamedTextColor color = type == DiscType.GOD ? NamedTextColor.GOLD : NamedTextColor.AQUA;
            meta.displayName(Component.text(type.getDisplayName(), color).decoration(TextDecoration.ITALIC, false));
            meta.lore(List.of(
                    Component.text("Right-click to throw", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                    Component.text("Tier: " + type.name(), NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false)
            ));
            meta.getPersistentDataContainer().set(discTypeKey, PersistentDataType.STRING, type.name());
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            if (type == DiscType.GOD) {
                meta.setEnchantmentGlintOverride(true);
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    public DiscType getDiscType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        String raw = item.getItemMeta().getPersistentDataContainer().get(discTypeKey, PersistentDataType.STRING);
        return DiscType.fromInput(raw);
    }

    public NamespacedKey getDiscTypeKey() {
        return discTypeKey;
    }

    public double getDamage(DiscType type) {
        return plugin.getConfig().getDouble("disc-damage." + type.name(), type.getDefaultDamage());
    }
}
