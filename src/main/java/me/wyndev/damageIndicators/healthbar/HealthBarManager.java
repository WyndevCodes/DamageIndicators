package me.wyndev.damageIndicators.healthbar;

import io.lumine.mythic.api.mobs.MythicMob;
import me.wyndev.damageIndicators.DamageIndicators;
import me.wyndev.damageIndicators.NumberFormat;
import me.wyndev.damageIndicators.Utils;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class HealthBarManager {

    private final ConcurrentMap<LivingEntity, MobHealthIndicator> activeMobIndicators;

    private final List<String> barFormat = new ArrayList<>();
    private boolean areHealthBarsEnabled = true;
    private float displayBarScale = 1.0f;
    private int hologramVisibilityDistance = 32;
    private NumberFormat numberFormat = NumberFormat.COMMAS;
    private final List<String> whitelistedWorldNames = new ArrayList<>();
    private final List<String> whitelistedMythicMobs = new ArrayList<>();

    private boolean enableTickedBarFormat = false;
    private String barReplacement = "|";
    private int barLength = 0;
    private String fullHealthTick = "<red>|";
    private String emptyHealthTick = "<gray>|";

    public HealthBarManager(DamageIndicators damageIndicators) {
        activeMobIndicators = new ConcurrentHashMap<>();
        reload(damageIndicators);

        Bukkit.getScheduler().runTaskTimerAsynchronously(damageIndicators, () -> {
            activeMobIndicators.forEach((livingEntity, mobHealthIndicator) -> {
                mobHealthIndicator.updateHologram();
            });
        }, 1, 1);
    }

    public void addHealthBar(Entity mob) {
        if (!areHealthBarsEnabled) return;
        if (!(mob instanceof LivingEntity livingEntity) || activeMobIndicators.containsKey(livingEntity)) return;
        MobHealthIndicator mobHealthIndicator = new MobHealthIndicator(livingEntity);
        activeMobIndicators.put(livingEntity, mobHealthIndicator);
    }

    @Nullable
    public MobHealthIndicator getIndicatorFor(Entity mob) {
        if (!areHealthBarsEnabled || !(mob instanceof LivingEntity livingEntity)) return null;
        return activeMobIndicators.get(livingEntity);
    }

    public void removeHealthBar(Entity mob) {
        if (!(mob instanceof LivingEntity livingEntity)) return;
        MobHealthIndicator indicator = activeMobIndicators.remove(livingEntity);
        if (indicator != null) indicator.removeHologram();
    }

    public void reload(DamageIndicators damageIndicators) {
        barFormat.clear();
        whitelistedWorldNames.clear();

        //load
        ConfigurationSection mobHealthSection = damageIndicators.getConfig().getConfigurationSection("mob-health-indicator");
        if (mobHealthSection == null) {
            mobHealthSection = damageIndicators.getConfig().createSection("mob-health-indicator");
            damageIndicators.saveConfig();
        }
        areHealthBarsEnabled = mobHealthSection.getBoolean("enabled", true);
        displayBarScale = (float) mobHealthSection.getDouble("hologram-scale", 1.0);
        hologramVisibilityDistance = mobHealthSection.getInt("hologram-visibility-distance", 32);

        ConfigurationSection tickedBarSection = mobHealthSection.getConfigurationSection("bar-format");
        if (tickedBarSection == null) {
            tickedBarSection = mobHealthSection.createSection("bar-format");
            damageIndicators.saveConfig();
        }
        enableTickedBarFormat = tickedBarSection.getBoolean("enabled", false);
        barReplacement = tickedBarSection.getString("bar-replacement", "|");
        fullHealthTick = tickedBarSection.getString("full-health-bar", "<red>|");
        emptyHealthTick = tickedBarSection.getString("empty-health-bar", "<gray>|");

        for (String s : mobHealthSection.getStringList("format")) {
            barFormat.add(s);
            if (!s.contains(barReplacement) || barLength > 0) continue;
            int i = 0;
            while (s.contains(barReplacement)) {
                s = s.replaceFirst(barReplacement, "");
                i++;
            }
            barLength = i;
        }

        try {
            numberFormat = NumberFormat.valueOf(mobHealthSection.getString("number-format", "COMMAS"));
        } catch (IllegalArgumentException e) {
            numberFormat = NumberFormat.COMMAS;
        }

        whitelistedWorldNames.addAll(mobHealthSection.getStringList("whitelisted-worlds"));
        whitelistedMythicMobs.addAll(mobHealthSection.getStringList("whitelisted-mythic-mobs"));

        //reload all existing holograms
        activeMobIndicators.forEach((e, holo) -> holo.reloadHologram());
    }

    public boolean areHealthBarsEnabled() {
        return areHealthBarsEnabled;
    }

    public Vector3f getDisplayBarScale() {
        return new Vector3f(displayBarScale, displayBarScale, displayBarScale);
    }

    public int getHologramVisibilityDistance() {
        return hologramVisibilityDistance;
    }

    public List<String> getHealthFormat(String mobName, double mobHealth, double mobMaxHealth, double mobLevel) {
        return new ArrayList<>(barFormat).stream().map(s -> {
            s = Utils.parsePlaceholder(s, "health", numberFormat.format(Math.max(0, mobHealth)));
            s = Utils.parsePlaceholder(s, "max_health", numberFormat.format(mobMaxHealth));
            s = Utils.parsePlaceholder(s, "name", mobName);
            if (DamageIndicators.getInstance().isMythicMobsEnabled() && mobLevel > -1) {
                s = Utils.parsePlaceholder(s, "level", NumberFormat.COMMAS.format(mobLevel));
            }
            if (enableTickedBarFormat && s.contains(barReplacement)) {
                StringBuilder builder = new StringBuilder();
                for (int i = 0; i < barLength; i++) {
                    if ((float) i / barLength < mobHealth / mobMaxHealth) {
                        builder.append(fullHealthTick);
                    } else {
                        builder.append(emptyHealthTick);
                    }
                }
                s = s.replaceAll(barReplacement, builder.toString());
            }
            return s;
        }).toList();
    }

    public boolean canUseHealthBarInWorld(World world) {
        return whitelistedWorldNames.isEmpty() || whitelistedWorldNames.contains(world.getName());
    }

    public boolean canMythicMobHaveHealthBar(MythicMob mob) {
        return whitelistedMythicMobs.isEmpty() || whitelistedMythicMobs.contains(mob.getInternalName());
    }

}
