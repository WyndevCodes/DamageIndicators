package me.wyndev.damageIndicators.healthbar;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import de.oliver.fancyholograms.api.FancyHologramsPlugin;
import de.oliver.fancyholograms.api.HologramManager;
import de.oliver.fancyholograms.api.data.TextHologramData;
import de.oliver.fancyholograms.api.data.property.Visibility;
import de.oliver.fancyholograms.api.hologram.Hologram;
import io.lumine.mythic.bukkit.MythicBukkit;
import io.lumine.mythic.core.mobs.ActiveMob;
import me.wyndev.damageIndicators.DamageIndicators;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Display;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class MobHealthIndicator {

    private final LivingEntity tracked;
    private String mobName;
    private double height;
    private Hologram hologram;

    private double mythicMobLevel;

    public MobHealthIndicator(LivingEntity tracked) {
        this.tracked = tracked;

        loadMobDataFromTrackedEntity();

        spawnHologram(tracked.getLocation(), tracked.getWorld().getPlayers());
    }

    public void reloadHologram() {
        loadMobDataFromTrackedEntity();
        hologram.forceUpdate();
        hologram.refreshForViewers();
    }

    private void spawnHologram(Location mobLocation, @NotNull List<Player> viewers) {
        if (!FancyHologramsPlugin.isEnabled() || !DamageIndicators.getInstance().getHealthBarManager().areHealthBarsEnabled()) return;
        HologramManager manager = FancyHologramsPlugin.get().getHologramManager();
        TextHologramData data = new TextHologramData(UUID.randomUUID().toString(), mobLocation);
        data.setSeeThrough(true);
        data.setText(DamageIndicators.getInstance().getHealthBarManager().getHealthFormat(
                mobName,
                tracked.getHealth(),
                getMaxHealth(),
                mythicMobLevel
        ));
        data.setTextShadow(true);
        data.setScale(DamageIndicators.getInstance().getHealthBarManager().getDisplayBarScale());
        data.setTextAlignment(TextDisplay.TextAlignment.CENTER);
        data.setBillboard(Display.Billboard.CENTER);
        data.setBrightness(new Display.Brightness(15, 15));
        data.setPersistent(false);
        data.setVisibility(Visibility.MANUAL);
        data.setVisibilityDistance(DamageIndicators.getInstance().getHealthBarManager().getHologramVisibilityDistance());
        data.setBackground(Hologram.TRANSPARENT);
        data.setInterpolationDuration(1);
        hologram = manager.create(data);
        viewers.forEach(player -> {
            if (hologram.isWithinVisibilityDistance(player)) hologram.forceShowHologram(player);

            WrapperPlayServerEntityMetadata packet = new WrapperPlayServerEntityMetadata(
                    hologram.getEntityId(),
                    List.of(new EntityData<>(10, EntityDataTypes.INT, 1))
            );

            PacketEvents.getAPI().getPlayerManager().sendPacket(player, packet);
        });
    }

    /**
     * Updates this health indicator with its tracked mob's current data.
     */
    public void updateHologram() {
        updateHologram(0);
    }

    /**
     * Updates this health indicator with a specified change in the mob's health.
     * Useful for immediate damage event updates.
     * @param changeInHealth The change in the mob's health, negative to subtract
     */
    public void updateHologram(double changeInHealth) {
        if (tracked.isDead() || !tracked.isValid()) return;
        Location loc = tracked.getLocation();
        TextHologramData textHologramData = (TextHologramData) hologram.getData();
        textHologramData.setLocation(loc.clone().add(0, height + 0.6, 0));
        textHologramData.setText(DamageIndicators.getInstance().getHealthBarManager().getHealthFormat(
                mobName,
                tracked.getHealth() + changeInHealth,
                getMaxHealth(),
                mythicMobLevel
        ));
        loc.getWorld().getPlayers().forEach(player -> {
            int visibilityDistance = DamageIndicators.getInstance().getHealthBarManager().getHologramVisibilityDistance();
            if (player.getLocation().distanceSquared(loc) >= visibilityDistance) {
                if (hologram.isViewer(player)) hologram.forceHideHologram(player);
                return;
            }
            if (!hologram.isViewer(player)) hologram.forceShowHologram(player);
        });
        hologram.forceUpdate();
        hologram.refreshForViewers();
    }

    public void removeHologram() {
        if (!FancyHologramsPlugin.isEnabled() || hologram == null) return;
        List<Player> viewers = hologram.getViewers().stream().map(Bukkit::getPlayer).toList();
        viewers.forEach(player -> {
            if (player != null) hologram.forceHideHologram(player);
        });
        hologram.deleteHologram();
        hologram = null;
    }

    private void loadMobDataFromTrackedEntity() {
        mobName = mobNameFromComponent(tracked.customName());
        mythicMobLevel = -1;
        height = tracked.getHeight();
        if (DamageIndicators.getInstance().isMythicMobsEnabled()) {
            try (MythicBukkit mythicBukkit = MythicBukkit.inst()) {
                Optional<ActiveMob> optActiveMob = mythicBukkit.getMobManager().getActiveMob(tracked.getUniqueId());
                optActiveMob.ifPresent(activeMob -> {
                    mythicMobLevel = activeMob.getLevel();
                    height = activeMob.getEntity().getNameplateHeight();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private double getMaxHealth() {
        if (!tracked.isValid() || tracked.isDead()) return 0;
        AttributeInstance attributeInstance = tracked.getAttribute(Attribute.MAX_HEALTH);
        return attributeInstance != null ? attributeInstance.getValue() : 20;
    }

    @NotNull
    private String mobNameFromComponent(Component text) {
        if (text == null) return "";
        return MiniMessage.miniMessage().serialize(text);
    }

}
