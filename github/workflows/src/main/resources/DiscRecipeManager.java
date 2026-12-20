package com.example.goddisc;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapelessRecipe;

public final class DiscRecipeManager {
    private final GodDiscPlugin plugin;
    private final DiscItemFactory factory;

    public DiscRecipeManager(GodDiscPlugin plugin, DiscItemFactory factory) {
        this.plugin = plugin;
        this.factory = factory;
    }

    public void registerGodDiscRecipe() {
        NamespacedKey key = new NamespacedKey(plugin, "god_disc_craft");
        Bukkit.removeRecipe(key);

        ShapelessRecipe recipe = new ShapelessRecipe(key, factory.create(DiscType.GOD));
        for (DiscType type : DiscType.values()) {
            if (type == DiscType.GOD) continue;
            recipe.addIngredient(new RecipeChoice.ExactChoice(factory.create(type)));
        }
        Bukkit.addRecipe(recipe);
    }
}
