package com.example.goddisc;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;

public final class DiscRecipeManager {
    private final GodDiscPlugin plugin;
    private final DiscItemFactory factory;

    public DiscRecipeManager(GodDiscPlugin plugin, DiscItemFactory factory) {
        this.plugin = plugin;
        this.factory = factory;
    }

    public void registerAll() {
        DiscType[] order = {
                DiscType.WOOD,
                DiscType.STONE,
                DiscType.COPPER,
                DiscType.GOLD,
                DiscType.IRON,
                DiscType.EMERALD,
                DiscType.DIAMOND,
                DiscType.AMETHYST,
                DiscType.NETHERITE
        };

        for (int i = 0; i < order.length; i++) {
            DiscType current = order[i];
            NamespacedKey key = new NamespacedKey(plugin, "disc_" + current.name().toLowerCase());
            ItemStack result = factory.createDisc(current, 1);
            ShapedRecipe recipe = new ShapedRecipe(key, result);

            if (i == 0) {
                recipe.shape(" M ", "M M", " M ");
                recipe.setIngredient('M', current.getIngredient());
            } else {
                DiscType previous = order[i - 1];
                recipe.shape(" M ", "MDM", " M ");
                recipe.setIngredient('M', current.getIngredient());
                recipe.setIngredient('D', new RecipeChoice.ExactChoice(factory.createDisc(previous, 1)));
            }
            plugin.getServer().addRecipe(recipe);
        }

        NamespacedKey godKey = new NamespacedKey(plugin, "god_disc");
        ItemStack godResult = factory.createDisc(DiscType.GOD, 1);
        ShapedRecipe godRecipe = new ShapedRecipe(godKey, godResult);
        godRecipe.shape("SNS", "NDN", "SNS");
        godRecipe.setIngredient('S', DiscType.GOD.getIngredient());
        godRecipe.setIngredient('N', DiscType.NETHERITE.getIngredient());
        godRecipe.setIngredient('D', new RecipeChoice.ExactChoice(factory.createDisc(DiscType.NETHERITE, 1)));
        plugin.getServer().addRecipe(godRecipe);
    }
}
