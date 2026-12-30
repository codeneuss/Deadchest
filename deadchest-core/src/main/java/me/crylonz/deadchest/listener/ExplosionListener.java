package me.crylonz.deadchest.listener;

import me.crylonz.deadchest.ChestData;
import me.crylonz.deadchest.DeadChestLoader;
import me.crylonz.deadchest.db.InMemoryChestStore;
import me.crylonz.deadchest.utils.ConfigKey;
import org.bukkit.block.Block;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static me.crylonz.deadchest.DeadChestLoader.config;
import static me.crylonz.deadchest.utils.Utils.generateLog;
import static me.crylonz.deadchest.utils.Utils.isGraveBlock;

public class ExplosionListener implements Listener {

    @EventHandler
    public void onEntityExplodeEvent(EntityExplodeEvent e) {
        chestExplosionHandler(e);
    }

    @EventHandler
    public void onBlockExplodeEvent(BlockExplodeEvent e) {
        chestExplosionHandler(e);
    }

    /**
     * Withers break blocks through EntityChangeBlockEvent, not through an explosion.
     */
    @EventHandler(ignoreCancelled = true)
    public void onEntityChangeBlockEvent(EntityChangeBlockEvent e) {
        if (config.getBoolean(ConfigKey.INDESTRUCTIBLE_CHEST)
                && isGraveBlock(e.getBlock().getType())
                && DeadChestLoader.getChestData(e.getBlock().getLocation()) != null) {
            e.setCancelled(true);
        }
    }

    public void chestExplosionHandler(Event e) {
        List<Block> blocklist = new ArrayList<>();
        if (e instanceof EntityExplodeEvent) {
            blocklist = ((EntityExplodeEvent) e).blockList();
        } else if (e instanceof BlockExplodeEvent) {
            blocklist = ((BlockExplodeEvent) e).blockList();
        }

        if (!blocklist.isEmpty()) {
            final InMemoryChestStore inMemoryChestStore = DeadChestLoader.getChestDataCache();
            // Iterate over a copy: protected graves are removed from the live list.
            for (Block block : new ArrayList<>(blocklist)) {
                if (!isGraveBlock(block.getType())) {
                    continue;
                }
                final ChestData chestData = inMemoryChestStore.getChestData(block.getLocation());

                if (chestData != null) {
                    if (shouldProtectFromExplosion(e)) {
                        blocklist.remove(block);
                        generateLog("Deadchest of [" + chestData.getPlayerName() + "] was protected from explosion in " + Objects.requireNonNull(chestData.getChestLocation().getWorld()).getName());
                    } else {
                        inMemoryChestStore.removeChestData(chestData);
                        generateLog("Deadchest of [" + chestData.getPlayerName() + "] was blown up in " + Objects.requireNonNull(chestData.getChestLocation().getWorld()).getName());
                    }
                }
            }
        }
    }

    private boolean shouldProtectFromExplosion(Event event) {
        if (config.getBoolean(ConfigKey.INDESTRUCTIBLE_CHEST)) {
            return true;
        }

        if (event instanceof EntityExplodeEvent) {
            EntityExplodeEvent explodeEvent = (EntityExplodeEvent) event;
            return explodeEvent.getEntityType().name().equals("WIND_CHARGE");
        }
        return false;
    }
}
