package me.crylonz.deadchest.listener;

import me.crylonz.deadchest.DeadChestLoader;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPistonEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;

import java.util.List;

import static me.crylonz.deadchest.utils.Utils.isGraveBlock;

public class PistonListener implements Listener {

    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockPistonExtendEvent(BlockPistonExtendEvent event) {
        protectGraves(event, event.getBlocks());
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockPistonRetractEvent(BlockPistonRetractEvent event) {
        protectGraves(event, event.getBlocks());
    }

    private void protectGraves(BlockPistonEvent event, List<Block> blocks) {
        for (Block block : blocks) {
            if (block == null || !(isGraveBlock(block.getType())
                    || block.getType() == Material.PLAYER_HEAD || block.getType() == Material.PLAYER_WALL_HEAD)) {
                continue;
            }
            if (DeadChestLoader.getChestData(block.getLocation()) != null) {
                event.setCancelled(true);
                return;
            }
        }
    }
}
