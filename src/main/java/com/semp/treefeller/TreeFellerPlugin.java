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

    private static final int MAX_LOG_BREAK = 64;
    private static final int MAX_LEAF_BREAK = 256;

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
        Material logType = startBlock.getType();
        if (!isLog(logType)) return;

        ItemStack tool = player.getInventory().getItemInMainHand();

        // 1. 연결된 원목 찾기
        Set<Block> logs = new HashSet<>();
        Queue<Block> logQueue = new LinkedList<>();
        logs.add(startBlock);
        logQueue.add(startBlock);

        while (!logQueue.isEmpty() && logs.size() < MAX_LOG_BREAK) {
            Block current = logQueue.poll();
            for (BlockFace face : NEIGHBORS) {
                Block relative = current.getRelative(face);
                if (!logs.contains(relative) && relative.getType() == logType) {
                    logs.add(relative);
                    logQueue.add(relative);
                    if (logs.size() >= MAX_LOG_BREAK) break;
                }
            }
        }

        // 2. 원목 주변에 붙어있는 나뭇잎 찾기 (반경 1칸에서 시작해 연결된 나뭇잎 확장)
        Set<Block> leaves = new HashSet<>();
        Queue<Block> leafQueue = new LinkedList<>();

        for (Block log : logs) {
            for (BlockFace face : NEIGHBORS) {
                Block relative = log.getRelative(face);
                if (!leaves.contains(relative) && isLeaf(relative.getType())) {
                    leaves.add(relative);
                    leafQueue.add(relative);
                }
            }
        }

        while (!leafQueue.isEmpty() && leaves.size() < MAX_LEAF_BREAK) {
            Block current = leafQueue.poll();
            for (BlockFace face : NEIGHBORS) {
                Block relative = current.getRelative(face);
                if (!leaves.contains(relative) && isLeaf(relative.getType())) {
                    leaves.add(relative);
                    leafQueue.add(relative);
                    if (leaves.size() >= MAX_LEAF_BREAK) break;
                }
            }
        }

        // 3. 원목과 나뭇잎 파괴
        logs.remove(startBlock);
        for (Block block : logs) {
            block.breakNaturally(tool, true);
        }
        for (Block leaf : leaves) {
            leaf.breakNaturally();
        }
    }

    private boolean isLog(Material type) {
        String name = type.name();
        return name.endsWith("_LOG") || name.endsWith("_STEM");
    }

    private boolean isLeaf(Material type) {
        String name = type.name();
        return name.endsWith("_LEAVES")
                || type == Material.NETHER_WART_BLOCK
                || type == Material.WARPED_WART_BLOCK
                || type == Material.SHROOMLIGHT;
    }
}
