package dev.lily.lilsfarming.config;

import dev.lily.lilsfarming.LilsFarming;
import dev.lily.lilsfarming.crop.CropType;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class FarmingSettings {

    private final LilsFarming plugin;

    private boolean rightClickHarvest;
    private boolean autoReplant;
    private boolean hoeAreaHarvest;

    private Set<CropType> enabledCrops = EnumSet.noneOf(CropType.class);

    private boolean damageHoe;
    private boolean harvestMixedCrops;

    private final Map<Material, Integer> hoeRadii = new EnumMap<>(Material.class);

    public FarmingSettings(LilsFarming plugin) {
        this.plugin = plugin;
    }

    public void reload() {

        plugin.reloadConfig();

        FileConfiguration config = plugin.getConfig();

        rightClickHarvest = config.getBoolean("features.right-click-harvest", true);

        autoReplant = config.getBoolean("features.auto-replant", true);

        hoeAreaHarvest = config.getBoolean("features.hoe-area-harvest", true);

        EnumSet<CropType> crops = EnumSet.noneOf(CropType.class);

        if (config.getBoolean("crops.wheat", true)) crops.add(CropType.WHEAT);

        if (config.getBoolean("crops.carrots", true)) crops.add(CropType.CARROTS);

        if (config.getBoolean("crops.potatoes", true)) crops.add(CropType.POTATOES);

        if (config.getBoolean("crops.beetroot", true)) crops.add(CropType.BEETROOT);

        if (config.getBoolean("crops.nether-wart", true)) crops.add(CropType.NETHER_WART);

        if (config.getBoolean("crops.cocoa", true)) crops.add(CropType.COCOA);

        enabledCrops = crops;

        damageHoe = config.getBoolean("hoe-harvest.damage-tool", true);

        harvestMixedCrops = config.getBoolean("hoe-harvest.harvest-mixed-crops", true);

        hoeRadii.clear();

        hoeRadii.put(Material.WOODEN_HOE, Math.max(0, config.getInt("hoe-harvest.radius.wooden", 0)));

        hoeRadii.put(Material.GOLDEN_HOE, Math.max(0, config.getInt("hoe-harvest.radius.golden", 0)));

        hoeRadii.put(Material.STONE_HOE, Math.max(0, config.getInt("hoe-harvest.radius.stone", 1)));

        hoeRadii.put(Material.IRON_HOE, Math.max(0, config.getInt("hoe-harvest.radius.iron", 2)));

        hoeRadii.put(Material.DIAMOND_HOE, Math.max(0, config.getInt("hoe-harvest.radius.diamond", 3)));

        hoeRadii.put(Material.NETHERITE_HOE, Math.max(0, config.getInt("hoe-harvest.radius.netherite", 4)));
    }

    public boolean rightClickHarvest() {
        return rightClickHarvest;
    }

    public boolean autoReplant() {
        return autoReplant;
    }

    public boolean hoeAreaHarvest() {
        return hoeAreaHarvest;
    }

    public boolean isCropEnabled(CropType crop) {
        return enabledCrops.contains(crop);
    }

    public boolean damageHoe() {
        return damageHoe;
    }

    public boolean harvestMixedCrops() {
        return harvestMixedCrops;
    }

    public boolean isHoe(Material material) {
        return hoeRadii.containsKey(material);
    }

    public int hoeRadius(Material material) {
        return hoeRadii.getOrDefault(material, 0);
    }
}