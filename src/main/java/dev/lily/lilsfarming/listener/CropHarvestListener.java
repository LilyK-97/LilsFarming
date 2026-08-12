package dev.lily.lilsfarming.listener;

import dev.lily.lilsfarming.config.FarmingSettings;
import dev.lily.lilsfarming.service.HarvestService;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

public final class CropHarvestListener implements Listener {

    private final FarmingSettings settings;
    private final HarvestService harvestService;

    public CropHarvestListener(FarmingSettings settings, HarvestService harvestService) {
        this.settings = settings;
        this.harvestService = harvestService;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCropInteract(PlayerInteractEvent event) {

        if (!settings.rightClickHarvest() && !settings.hoeAreaHarvest()) return;

        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        if (event.getHand() != EquipmentSlot.HAND) return;

        Block block = event.getClickedBlock();

        if (block == null) return;

        if (!harvestService.canHarvest(block)) return;

        Material heldMaterial = event.getPlayer().getInventory().getItemInMainHand().getType();

        boolean usingHoe = settings.isHoe(heldMaterial);

        if (usingHoe && settings.hoeAreaHarvest()) {

            handleHoeHarvest(event, block, heldMaterial);

            return;
        }

        if (!settings.rightClickHarvest()) return;

        event.setCancelled(true);

        harvestService.harvest(event.getPlayer(), block);
    }

    private void handleHoeHarvest(PlayerInteractEvent event, Block block, Material hoe) {

        event.setCancelled(true);

        int radius = settings.hoeRadius(hoe);

        if (event.getPlayer().isSneaking() || radius <= 0) {

            harvestService.harvest(event.getPlayer(), block);

            return;
        }

        int harvested = harvestService.harvestArea(event.getPlayer(), block, radius);

        if (harvested <= 0) return;

        if (settings.damageHoe()) event.getPlayer().damageItemStack(EquipmentSlot.HAND, 1);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCropDrops(BlockDropItemEvent event) {

        if (!settings.autoReplant()) return;

        harvestService.replantAfterBreak(event.getBlock(), event.getBlockState(), event.getItems());
    }
}