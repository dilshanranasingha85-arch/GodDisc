package com.example.goddisc;

import org.bukkit.BanList;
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

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class DiscCombatListener implements Listener {
    private final GodDiscPlugin plugin;
    private final DiscItemFactory factory;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public DiscCombatListener(GodDiscPlugin plugin, DiscItemFactory factory) {
        this.plugin = plugin;
        this.factory = factory;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack hand = player.getInventory().getItemInMainHand();
        DiscType type = factory.getDiscType(hand);
        if (type == null) {
            return;
        }

        event.setCancelled(true);

        long cooldownTicks = plugin.getConfig().getLong("projectiles.cooldown-ticks", 6);
        long now = player.getWorld().getFullTime();
        long last = cooldowns.getOrDefault(player.getUniqueId(), -999L);
        if (now - last < cooldownTicks) {
            return;
        }
        cooldowns.put(player.getUniqueId(), now);

        ItemStack thrown = hand.clone();
        thrown.setAmount(1);
        hand.setAmount(hand.getAmount() - 1);

        launchDisc(player, thrown, type);
    }

    private void launchDisc(Player thrower, ItemStack discItem, DiscType type) {
        double speed = plugin.getConfig().getDouble("projectiles.speed", 1.65);
        int maxBounces = plugin.getConfig().getInt("projectiles.max-bounces", 4);
        double returnDistance = plugin.getConfig().getDouble("projectiles.return-distance", 28.0);

        Location start = thrower.getEyeLocation().clone().add(thrower.getLocation().getDirection().normalize().multiply(0.6));
        ArmorStand stand = thrower.getWorld().spawn(start, ArmorStand.class, entity -> {
            entity.setInvisible(true);
            entity.setMarker(true);
            entity.setGravity(false);
            entity.setSmall(true);
            entity.setSilent(true);
            entity.getEquipment().setHelmet(discItem);
        });

        thrower.getWorld().playSound(start, Sound.ITEM_TRIDENT_THROW, 1.0f, type == DiscType.GOD ? 0.7f : 1.2f);

        new BukkitRunnable() {
            private Vector velocity = thrower.getLocation().getDirection().normalize().multiply(speed);
            private final Set<UUID> hitEntities = new HashSet<>();
            private int bounces = 0;
            private boolean returning = false;
            private int ticks = 0;

            @Override
            public void run() {
                if (!stand.isValid() || !thrower.isOnline()) {
                    cleanupAndReturn();
                    cancel();
                    return;
                }

                ticks++;
                Location current = stand.getLocation();

                if (!returning && current.distance(thrower.getEyeLocation()) >= returnDistance) {
                    returning = true;
                }

                if (returning) {
                    Vector toPlayer = thrower.getEyeLocation().toVector().subtract(current.toVector());
                    if (toPlayer.lengthSquared() <= 2.25) {
                        giveOrDrop(thrower, discItem);
                        thrower.getWorld().playSound(thrower.getLocation(), Sound.ITEM_TRIDENT_RETURN, 0.9f, 1.3f);
                        stand.remove();
                        cancel();
                        return;
                    }
                    velocity = toPlayer.normalize().multiply(speed * 1.15);
                }

                Location next = current.clone().add(velocity);
                if (next.getBlock().getType().isSolid()) {
                    bounces++;
                    if (bounces >= maxBounces) {
                        returning = true;
                    } else {
                        velocity.multiply(-0.85);
                        next = current.clone().add(velocity);
                    }
                }

                stand.teleport(next);
                stand.setHeadPose(stand.getHeadPose().add(0.0, 0.65, 0.0));

                Particle particle = type == DiscType.GOD ? Particle.END_ROD : Particle.CRIT;
                current.getWorld().spawnParticle(particle, next, type == DiscType.GOD ? 4 : 2, 0.05, 0.05, 0.05, 0.01);

                for (Entity entity : next.getWorld().getNearbyEntities(next, 1.15, 1.15, 1.15)) {
                    if (!(entity instanceof LivingEntity living) || entity.getUniqueId().equals(thrower.getUniqueId())) {
                        continue;
                    }
                    if (hitEntities.contains(entity.getUniqueId())) {
                        continue;
                    }
                    hitEntities.add(entity.getUniqueId());
                    applyHit(thrower, living, type);

                    if (type == DiscType.GOD) {
                        triggerGodChain(thrower, living);
                    }
                    returning = true;
                    break;
                }

                if (ticks > 160) {
                    cleanupAndReturn();
                    cancel();
                }
            }

            private void cleanupAndReturn() {
                if (stand.isValid()) {
                    stand.remove();
                }
                if (thrower.isOnline()) {
                    giveOrDrop(thrower, discItem);
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    private void applyHit(Player thrower, LivingEntity target, DiscType type) {
        double damage = factory.getDamage(type);
        target.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.0f, 1.0f);

        if (type == DiscType.GOD) {
            if (plugin.getConfig().getBoolean("god-disc.strike-lightning", true)) {
                target.getWorld().strikeLightningEffect(target.getLocation());
            }
            if (target instanceof Player victim && plugin.getConfig().getBoolean("god-disc.death-ban", true)) {
                String reason = plugin.getConfig().getString("god-disc.ban-reason", "Eliminated by the God Disc.");
                plugin.getServer().getBanList(BanList.Type.NAME).addBan(victim.getName(), reason, null, thrower.getName());
                victim.kickPlayer(reason);
                return;
            }
            if (plugin.getConfig().getBoolean("god-disc.one-tap-kill", true)) {
                target.damage(9999.0, thrower);
                return;
            }
        }

        target.damage(damage, thrower);
    }

    private void triggerGodChain(Player thrower, LivingEntity primaryTarget) {
        int maxTargets = plugin.getConfig().getInt("god-disc.chain-targets", 10);
        double radius = plugin.getConfig().getDouble("god-disc.chain-radius", 10.0);

        List<Entity> nearby = primaryTarget.getNearbyEntities(radius, radius, radius);
        int chained = 0;
        for (Entity entity : nearby) {
            if (!(entity instanceof LivingEntity living) || entity.getUniqueId().equals(thrower.getUniqueId())) {
                continue;
            }
            if (entity.getUniqueId().equals(primaryTarget.getUniqueId())) {
                continue;
            }
            applyHit(thrower, living, DiscType.GOD);
            chained++;
            if (chained >= maxTargets) {
                break;
            }
        }
    }

    private void giveOrDrop(Player player, ItemStack item) {
        HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(item);
        for (ItemStack drop : leftover.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), drop);
        }
    }
}
