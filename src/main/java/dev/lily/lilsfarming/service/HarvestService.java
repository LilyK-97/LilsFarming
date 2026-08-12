package dev.lily.lilsfarming.service;

import dev.lily.lilsfarming.config.FarmingSettings;
import dev.lily.lilsfarming.crop.CropType;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class HarvestService {

    private final FarmingSettings settings;

    public HarvestService(FarmingSettings settings) {
        this.settings = settings;
    }

    public CropType getHarvestableCrop(Block block) {

        CropType crop = CropType.fromBlock(block);

        if (crop == null) return null;

        if (!settings.isCropEnabled(crop)) return null;

        if (!crop.isMature(block)) return null;

        return crop;
    }

    public CropType getHarvestableCrop(BlockState state) {

        CropType crop = CropType.fromBlock(state.getType());

        if (crop == null) return null;

        if (!settings.isCropEnabled(crop)) return null;

        if (!crop.isMature(state.getBlockData())) return null;

        return crop;
    }

    public boolean canHarvest(Block block) {
        return getHarvestableCrop(block) != null;
    }

    public boolean harvest(Player player, Block block) {

        CropType crop = getHarvestableCrop(block);

        if (crop == null) return false;

        return harvest(player, block, crop);
    }

    private boolean harvest(Player player, Block block, CropType crop) {

        ItemStack tool = player.getInventory().getItemInMainHand();

        List<ItemStack> drops = new ArrayList<>(block.getDrops(tool, player));

        boolean replanted = consumeReplantStack(drops, crop.replantMaterial());

        if (replanted) crop.reset(block); else block.setType(Material.AIR);

        dropItems(block, drops);

        return true;
    }

    private boolean consumeReplantStack(List<ItemStack> drops, Material replantMaterial) {

        Iterator<ItemStack> iterator = drops.iterator();

        while (iterator.hasNext()) {

            ItemStack stack = iterator.next();

            if (stack.getType() != replantMaterial) continue;

            if (stack.getAmount() <= 1) iterator.remove(); else stack.setAmount(stack.getAmount() - 1);

            return true;
        }

        return false;
    }

    public boolean replantAfterBreak(Block block, BlockState originalState, List<Item> drops) {

        CropType crop = getHarvestableCrop(originalState);

        if (crop == null) return false;

        boolean replanted = consumeReplantDrop(drops, crop.replantMaterial());

        if (!replanted) return false;

        crop.reset(block, originalState.getBlockData());

        return true;
    }

    private boolean consumeReplantDrop(List<Item> drops, Material replantMaterial) {

        Iterator<Item> iterator = drops.iterator();

        while (iterator.hasNext()) {

            Item drop = iterator.next();
            ItemStack stack = drop.getItemStack();

            if (stack.getType() != replantMaterial) continue;

            if (stack.getAmount() <= 1) {

                iterator.remove();

            } else {

                ItemStack reducedStack = stack.clone();

                reducedStack.setAmount(stack.getAmount() - 1);

                drop.setItemStack(reducedStack);
            }

            return true;
        }

        return false;
    }

    private void dropItems(Block block, List<ItemStack> drops) {

        if (drops.isEmpty()) return;

        Location location = block.getLocation().add(0.5, 0.5, 0.5);

        for (ItemStack drop : drops) block.getWorld().dropItemNaturally(location, drop);
    }

    public int harvestArea(Player player, Block center, int radius) {

        CropType centerCrop = getHarvestableCrop(center);

        if (centerCrop == null) return 0;

        int harvested = 0;

        for (int x = -radius; x <= radius; x++) {

            for (int z = -radius; z <= radius; z++) {

                Block block = center.getRelative(x, 0, z);

                CropType crop = getHarvestableCrop(block);

                if (crop == null) continue;

                if (!settings.harvestMixedCrops() && crop != centerCrop) continue;

                if (harvest(player, block, crop)) harvested++;
            }
        }

        return harvested;
    }
}