package com.example.goddisc;

import org.bukkit.plugin.java.JavaPlugin;

public final class GodDiscPlugin extends JavaPlugin {
    @Override
    public void onEnable() {
        saveDefaultConfig();

        DiscItemFactory factory = new DiscItemFactory(this);
        DiscRecipeManager recipeManager = new DiscRecipeManager(this, factory);
        recipeManager.registerAll();

        getServer().getPluginManager().registerEvents(new DiscCombatListener(this, factory), this);

        if (getCommand("gdisc") != null) {
            getCommand("gdisc").setExecutor(new GodDiscCommand(factory));
        }
    }
}
