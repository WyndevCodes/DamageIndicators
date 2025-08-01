package me.wyndev.damageIndicators;

import com.destroystokyo.paper.event.entity.EntityAddToWorldEvent;
import io.lumine.mythic.bukkit.MythicBukkit;
import io.lumine.mythic.bukkit.events.MythicMobSpawnEvent;
import me.wyndev.damageIndicators.healthbar.HealthBarManager;
import me.wyndev.damageIndicators.healthbar.MobHealthIndicator;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.entity.EntitySpawnEvent;

public class MobListener implements Listener {

    private final HealthBarManager healthBarManager;

    public MobListener(HealthBarManager healthBarManager) {
        this.healthBarManager = healthBarManager;
    }

    @EventHandler
    public void onMobSpawn(EntitySpawnEvent e) {
        if (e.getEntity() instanceof Player) return;
        if (!healthBarManager.canUseHealthBarInWorld(e.getEntity().getWorld())) return;
        if (DamageIndicators.getInstance().isMythicMobsEnabled()) {
            try (MythicBukkit mythicBukkit = MythicBukkit.inst()) {
                if (mythicBukkit.getMobManager().isActiveMob(e.getEntity().getUniqueId())) return;
            }
        }
        healthBarManager.addHealthBar(e.getEntity());
    }

    @EventHandler
    public void onEntityRender(EntityAddToWorldEvent e) {
        if (e.getEntity() instanceof Player) return;
        if (!healthBarManager.canUseHealthBarInWorld(e.getEntity().getWorld())) return;
        healthBarManager.addHealthBar(e.getEntity());
    }

    @EventHandler
    public void onMythicMobSpawn(MythicMobSpawnEvent e) {
        if (!healthBarManager.canUseHealthBarInWorld(e.getEntity().getWorld())) return;
        if (!healthBarManager.canMythicMobHaveHealthBar(e.getMobType())) return;
        healthBarManager.addHealthBar(e.getEntity());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onMobDamage(EntityDamageEvent e) {
        if (e.isCancelled()) return;
        if (e.getEntity() instanceof Player) return;
        if (!healthBarManager.canUseHealthBarInWorld(e.getEntity().getWorld())) return;
        MobHealthIndicator mobHealthIndicator = healthBarManager.getIndicatorFor(e.getEntity());
        if (mobHealthIndicator != null) mobHealthIndicator.updateHologram(-e.getDamage());
    }

    @EventHandler
    public void onMobRemove(EntityRemoveEvent e) {
        if (e.getCause() == EntityRemoveEvent.Cause.UNLOAD) return;
        healthBarManager.removeHealthBar(e.getEntity());
    }

}
