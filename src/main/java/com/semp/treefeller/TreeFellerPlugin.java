package com.semp.treefeller;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

public class TreeFellerPlugin extends JavaPlugin implements Listener {

    private static final int MAX_CHAIN_BREAK = 64;

    private static final BlockFace[] NEIGHBORS = {
            BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH,
            BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST
    };

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("TreeFellerPlugin enabled");
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (!player.isSneaking()) return;

        Block startBlock = event.getBlock();
        Material type = startBlock.getType();
        if (!isLog(type)) return;

        ItemStack tool = player.getInventory().getItemInMainHand();

        Set<Block> visited = new HashSet<>();
        Queue<Block> queue = new LinkedList<>();
        visited.add(startBlock);
        queue.add(startBlock);

        while (!queue.isEmpty() && visited.size() < MAX_CHAIN_BREAK) {
            Block current = queue.poll();
            for (BlockFace face : NEIGHBORS) {
                Block relative = current.getRelative(face);
                if (!visited.contains(relative) && relative.getType() == type) {
                    visited.add(relative);
                    queue.add(relative);
                    if (visited.size() >= MAX_CHAIN_BREAK) break;
                }
            }
        }

        visited.remove(startBlock);
        for (Block block : visited) {
            block.breakNaturally(tool, true);
        }
    }

    private boolean isLog(Material type) {
        String name = type.name();
        return name.endsWith("_LOG") || name.endsWith("_STEM");
    }
}
