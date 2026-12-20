package com.example.goddisc;

import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class DiscCombatListener implements Listener {
    private final GodDiscPlugin plugin;
    private final DiscItemFactory factory;
    private final Set<UUID> activeCooldowns = new HashSet<>();

    public DiscCombatListener(GodDiscPlugin plugin, DiscItemFactory factory) {
        this.plugin = plugin;
        this.factory = factory;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack held = player.getInventory().getItemInMainHand();
        DiscType type = factory.readType(held);
        if (type == null) return;

        event.setCancelled(true);
        if (activeCooldowns.contains(player.getUniqueId())) return;

        int cooldown = plugin.getConfig().getInt("projectiles.cooldown-ticks", 6);
        activeCooldowns.add(player.getUniqueId());
        Bukkit.getScheduler().runTaskLater(plugin, () -> activeCooldowns.remove(player.getUniqueId()), cooldown);

        ItemStack thrownCopy = held.clone();
        player.getInventory().setItemInMainHand(null);
        launchDisc(player, thrownCopy, type);
    }

    private void launchDisc(Player thrower, ItemStack discItem, DiscType type) {
        Location start = thrower.getEyeLocation().add(thrower.getLocation().getDirection().normalize().multiply(0.6));
        ArmorStand spinner = thrower.getWorld().spawn(start, ArmorStand.class, stand -> {
            stand.setInvisible(true);
            stand.setMarker(true);
            stand.setGravity(false);
            stand.setSmall(true);
            stand.getEquipment().setHelmet(discItem);
        });

        double speed = plugin.getConfig().getDouble("projectiles.speed", 1.65);
        int maxBounces = plugin.getConfig().getInt("projectiles.max-bounces", 4);
        double maxDist = plugin.getConfig().getDouble("projectiles.return-distance", 28.0);
        Vector velocity = thrower.getLocation().getDirection().normalize().multiply(speed);

        new BukkitRunnable() {
            int bounces = 0;
            boolean returning = false;
            final Set<UUID> hitEntities = new HashSet<>();

            @Override
            public void run() {
                if (!spinner.isValid() || !thrower.isOnline()) {
                    returnItem(thrower, discItem);
                    spinner.remove();
                    cancel();
                    return;
                }

                spinner.setHeadPose(spinner.getHeadPose().add(0, 0.55, 0));
                spinner.getWorld().spawnParticle(
                        type == DiscType.GOD ? Particle.FLAME : Particle.CRIT,
                        spinner.getLocation().add(0, 1.2, 0), 3, 0.05, 0.05, 0.05, 0.01
                );

                if (type == DiscType.GOD && !returning) {
                    LivingEntity target = findNearestTarget(spinner.getLocation(), thrower, 14.0);
                    if (target != null) {
                        Vector toTarget = target.getEyeLocation().subtract(spinner.getLocation()).toVector().normalize();
                        velocity = velocity.normalize().multiply(0.55).add(toTarget.multiply(0.45)).normalize().multiply(speed);
                    }
                }

                Location next = spinner.getLocation().add(velocity);
                if (!next.getBlock().isPassable()) {
                    bounces++;
                    velocity.multiply(-0.85);
                    spinner.getWorld().playSound(spinner.getLocation(), Sound.BLOCK_ANVIL_LAND, 0.5f, 1.8f);
                    if (bounces >= maxBounces) returning = true;
                } else {
                    spinner.teleport(next);
                }

                for (Entity e : spinner.getWorld().getNearbyEntities(spinner.getLocation().add(0, 1.0, 0), 1.3, 1.3, 1.3)) {
                    if (!(e instanceof LivingEntity living) || e.getUniqueId().equals(thrower.getUniqueId())) continue;
                    if (hitEntities.contains(e.getUniqueId())) continue;
                    hitEntities.add(e.getUniqueId());
                    applyHit(thrower, living, type);
                    if (type == DiscType.GOD) {
                        chainLightning(thrower, living);
                    }
                }

                if (spinner.getLocation().distance(thrower.getEyeLocation()) > maxDist) {
                    returning = true;
                }
                if (returning) {
                    Vector toOwner = thrower.getEyeLocation().subtract(spinner.getLocation()).toVector().normalize().multiply(speed * 1.15);
                    spinner.teleport(spinner.getLocation().add(toOwner));
                    if (spinner.getLocation().distance(thrower.getEyeLocation()) < 1.8) {
                        returnItem(thrower, discItem);
                        spinner.remove();
                        cancel();
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private LivingEntity findNearestTarget(Location origin, Player thrower, double radius) {
        return origin.getWorld().getNearbyEntities(origin, radius, radius, radius).stream()
                .filter(e -> e instanceof LivingEntity && !e.getUniqueId().equals(thrower.getUniqueId()) && !(e instanceof ArmorStand))
                .map(e -> (LivingEntity) e)
                .min(Comparator.comparingDouble(e -> e.getLocation().distanceSquared(origin)))
                .orElse(null);
    }

    private void applyHit(Player thrower, LivingEntity target, DiscType type) {
        double damage = plugin.getConfig().getDouble("disc-damage." + type.name(), 6.0);
        if (type == DiscType.COPPER && target instanceof Player p && p.isBlocking()) {
            p.setCooldown(org.bukkit.Material.SHIELD, 100);
        }
        if (type == DiscType.GOD) {
            if (plugin.getConfig().getBoolean("god-disc.strike-lightning", true)) {
                target.getWorld().strikeLightningEffect(target.getLocation());
            }
            if (plugin.getConfig().getBoolean("god-disc.one-tap-kill", true)) {
                target.setHealth(0.0);
                if (target instanceof Player victim && plugin.getConfig().getBoolean("god-disc.death-ban", true)) {
                    String reason = plugin.getConfig().getString("god-disc.ban-reason", "Eliminated by the God Disc.");
                    Bukkit.getBanList(BanList.Type.NAME).addBan(victim.getName(), reason, null, thrower.getName());
                    victim.kick(net.kyori.adventure.text.Component.text(reason));
                }
                return;
            }
        }
        target.damage(damage, thrower);
    }

    private void chainLightning(Player thrower, LivingEntity origin) {
        int maxChains = plugin.getConfig().getInt("god-disc.chain-targets", 10);
        double radius = plugin.getConfig().getDouble("god-disc.chain-radius", 10.0);
        List<LivingEntity> nearby = origin.getWorld().getNearbyEntities(origin.getLocation(), radius, radius, radius).stream()
                .filter(e -> e instanceof LivingEntity && !e.getUniqueId().equals(thrower.getUniqueId()) && !e.getUniqueId().equals(origin.getUniqueId()) && !(e instanceof ArmorStand))
                .map(e -> (LivingEntity) e)
                .limit(maxChains)
                .toList();

        for (LivingEntity next : nearby) {
            applyHit(thrower, next, DiscType.GOD);
        }
    }

    private void returnItem(Player player, ItemStack item) {
        if (player.getInventory().firstEmpty() == -1) {
            player.getWorld().dropItemNaturally(player.getLocation(), item);
        } else {
            player.getInventory().addItem(item);
        }
    }
}
