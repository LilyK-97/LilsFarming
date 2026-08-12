package dev.lily.lilsfarming.crop;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;

import java.util.EnumMap;
import java.util.Map;

public enum CropType {

    WHEAT(
            Material.WHEAT,
            Material.WHEAT_SEEDS
    ),

    CARROTS(
            Material.CARROTS,
            Material.CARROT
    ),

    POTATOES(
            Material.POTATOES,
            Material.POTATO
    ),

    BEETROOT(
            Material.BEETROOTS,
            Material.BEETROOT_SEEDS
    ),

    NETHER_WART(
            Material.NETHER_WART,
            Material.NETHER_WART
    ),

    COCOA(
            Material.COCOA,
            Material.COCOA_BEANS
    );

    private static final Map<Material, CropType> BY_MATERIAL = new EnumMap<>(Material.class);

    static {
        for (CropType crop : values()) BY_MATERIAL.put(crop.blockMaterial, crop);
    }

    private final Material blockMaterial;
    private final Material replantMaterial;

    CropType(Material blockMaterial, Material replantMaterial) {
        this.blockMaterial = blockMaterial;
        this.replantMaterial = replantMaterial;
    }

    public Material blockMaterial() {
        return blockMaterial;
    }

    public Material replantMaterial() {
        return replantMaterial;
    }

    public boolean isMature(Block block) {
        return isMature(block.getBlockData());
    }

    public boolean isMature(BlockData data) {

        if (!(data instanceof Ageable ageable)) return false;

        return ageable.getAge() >= ageable.getMaximumAge();
    }

    public void reset(Block block) {
        reset(block, block.getBlockData());
    }

    public void reset(Block block, BlockData data) {

        if (!(data instanceof Ageable ageable)) return;

        ageable.setAge(0);
        block.setBlockData(ageable);
    }

    public static CropType fromBlock(Material material) {
        return BY_MATERIAL.get(material);
    }

    public static CropType fromBlock(Block block) {
        return fromBlock(block.getType());
    }
}