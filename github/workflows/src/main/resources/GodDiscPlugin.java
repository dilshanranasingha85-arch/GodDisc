package com.example.goddisc;

import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class GodDiscPlugin extends JavaPlugin {

    private DiscItemFactory itemFactory;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.itemFactory = new DiscItemFactory(this);
        DiscRecipeManager recipeManager = new DiscRecipeManager(this, itemFactory);
        recipeManager.registerGodDiscRecipe();

        getServer().getPluginManager().registerEvents(new DiscCombatListener(this, itemFactory), this);
        Objects.requireNonNull(getCommand("gdisc")).setExecutor(new GodDiscCommand(itemFactory));

        getLogger().info("GodDisc plugin enabled successfully!");
    }

    @Override
    public void onDisable() {
        getLogger().info("GodDisc plugin disabled.");
    }

    public DiscItemFactory getItemFactory() {
        return itemFactory;
    }
}
