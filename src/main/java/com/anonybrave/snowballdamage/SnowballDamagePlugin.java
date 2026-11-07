package com.anonybrave.snowballdamage;

import org.bukkit.command.PluginCommand;
import org.bukkit.entity.EntityType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.EnumSet;
import java.util.Set;

/**
 * SnowballDamage - makes snowballs deal damage (and optionally slowness)
 * to entities they hit.
 */
public final class SnowballDamagePlugin extends JavaPlugin {

    private double damage;
    private double knockback;
    private Set<EntityType> exemptTypes;
    private boolean slownessEnabled;
    private int slownessAmplifier;
    private int slownessDurationSeconds;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        reloadValues();

        SnowballHitListener listener = new SnowballHitListener(this);
        getServer().getPluginManager().registerEvents(listener, this);

        PluginCommand command = getCommand("snowball");
        if (command != null) {
            SnowballCommand executor = new SnowballCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }

        getLogger().info("SnowballDamage enabled. Damage per hit: " + damage);
    }

    /**
     * Re-reads all settings from the plugin's config.yml.
     */
    public void reloadValues() {
        reloadConfig();
        this.damage = getConfig().getDouble("damage", 2.0);
        this.knockback = getConfig().getDouble("knockback", 0.0);
        this.exemptTypes = loadExemptTypes();
        this.slownessEnabled = getConfig().getBoolean("slowness.enabled", true);
        this.slownessAmplifier = Math.max(0, getConfig().getInt("slowness.amplifier", 0));
        this.slownessDurationSeconds = Math.max(1, getConfig().getInt("slowness.duration", 3));
    }

    /**
     * Parses the exempt-entities config list into a set of entity types.
     * Unknown names are skipped with a warning.
     */
    private Set<EntityType> loadExemptTypes() {
        Set<EntityType> exempt = EnumSet.noneOf(EntityType.class);
        for (String name : getConfig().getStringList("exempt-entities")) {
            EntityType type = EntityType.fromName(name);
            if (type == null) {
                getLogger().warning("Unknown entity type in exempt-entities: \"" + name + "\" (ignored).");
            } else {
                exempt.add(type);
            }
        }
        return exempt;
    }

    public double getDamage() {
        return damage;
    }

    /**
     * Sets the damage value and persists it to config.yml.
     */
    public void setDamage(double damage) {
        this.damage = damage;
        getConfig().set("damage", damage);
        saveConfig();
    }

    public double getKnockback() {
        return knockback;
    }

    /**
     * Whether the given entity type is fully exempt from snowball hits.
     */
    public boolean isExempt(EntityType type) {
        return exemptTypes.contains(type);
    }

    /**
     * The set of entity types currently exempt from snowball hits.
     */
    public Set<EntityType> getExemptTypes() {
        return exemptTypes;
    }

    public boolean isSlownessEnabled() {
        return slownessEnabled;
    }

    public int getSlownessAmplifier() {
        return slownessAmplifier;
    }

    public int getSlownessDurationSeconds() {
        return slownessDurationSeconds;
    }
}
