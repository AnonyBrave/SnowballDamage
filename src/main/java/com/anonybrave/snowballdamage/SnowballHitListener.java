package com.anonybrave.snowballdamage;

import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

/**
 * Applies damage, knockback and slowness when a snowball hits a living entity.
 */
public final class SnowballHitListener implements Listener {

    private final SnowballDamagePlugin plugin;

    public SnowballHitListener(SnowballDamagePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onSnowballHit(ProjectileHitEvent event) {
        if (event.isCancelled()) {
            return;
        }
        if (!(event.getEntity() instanceof Snowball snowball)) {
            return;
        }
        if (!(event.getHitEntity() instanceof LivingEntity target)) {
            return;
        }

        ProjectileSource shooterSource = snowball.getShooter();
        Entity shooter = (shooterSource instanceof Entity entity) ? entity : null;
        if (shooter != null && shooter.equals(target)) {
            // Never damage the thrower with their own snowball.
            return;
        }

        if (plugin.isExempt(target.getType())) {
            // Entity types on the exempt list are a complete no-op.
            return;
        }

        if (plugin.getDamage() > 0.0) {
            // minecraft:thrown - same attribution vanilla uses for snowballs
            // ("X was snowballed by Y", kill credit goes to the thrower).
            DamageSource.Builder source = DamageSource.builder(DamageType.THROWN)
                    .withDirectEntity(snowball)
                    .withDamageLocation(snowball.getLocation());
            if (shooter instanceof LivingEntity) {
                source.withCausingEntity(shooter);
            }
            target.damage(plugin.getDamage(), source.build());
        }

        double knockback = plugin.getKnockback();
        if (knockback > 0.0) {
            Vector velocity = snowball.getVelocity();
            if (velocity.lengthSquared() > 1.0E-6) {
                // Keep the flight direction but never push straight down: clamp the
                // vertical component, then re-normalize so the push length is always
                // exactly `knockback`, whatever the snowball's angle was.
                Vector direction = velocity.clone().normalize();
                direction.setY(Math.max(direction.getY(), 0.1));
                target.setVelocity(direction.normalize().multiply(knockback));
            }
        }

        if (plugin.isSlownessEnabled()) {
            target.addPotionEffect(new PotionEffect(
                    PotionEffectType.SLOWNESS,
                    plugin.getSlownessDurationSeconds() * 20,
                    plugin.getSlownessAmplifier(),
                    false, // ambient: one-shot effect applied directly, not maintained by a source
                    false, // particles
                    true)); // show icon
        }
    }
}
