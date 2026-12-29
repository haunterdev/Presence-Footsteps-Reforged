package com.xy.presence_footsteps_reforged.world;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAnvil;
import net.minecraft.block.BlockBanner;
import net.minecraft.block.BlockBasePressurePlate;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockCarpet;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFlowerPot;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockSapling;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Stands in for the block tags blockmap.json names. Blocks of other mods count as tagged through their class,
 * material or ore dictionary name. Vanilla blocks have their own entries in blockmap.json.
 */
final class BlockTags {
    private static final Map<String, Predicate<IBlockState>> TAGS = new HashMap<>();

    static {
        TAGS.put("planks", state -> hasOre(state, "plankWood"));
        TAGS.put("sand", state -> hasOre(state, "sand"));
        TAGS.put("leaves", state -> state.getMaterial() == Material.LEAVES || hasOre(state, "treeLeaves"));
        TAGS.put("wool", state -> hasOre(state, "wool"));
        TAGS.put("wool_carpets", state -> state.getBlock() instanceof BlockCarpet);
        TAGS.put("rails", state -> state.getBlock() instanceof BlockRailBase);
        TAGS.put("wooden_pressure_plates", wooden(BlockBasePressurePlate.class));
        TAGS.put("ice", state -> state.getMaterial() == Material.ICE || state.getMaterial() == Material.PACKED_ICE);
        TAGS.put("wooden_fences", wooden(BlockFence.class));
        TAGS.put("wooden_trapdoors", wooden(BlockTrapDoor.class));
        TAGS.put("wooden_doors", wooden(BlockDoor.class));
        TAGS.put("wooden_stairs", wooden(BlockStairs.class));
        TAGS.put("saplings", state -> state.getBlock() instanceof BlockSapling || hasOre(state, "treeSapling"));
        TAGS.put("anvil", state -> state.getBlock() instanceof BlockAnvil);
        TAGS.put("standing_signs", state -> state.getBlock() instanceof BlockStandingSign);
        TAGS.put("beds", state -> state.getBlock() instanceof BlockBed);
        TAGS.put("flower_pots", state -> state.getBlock() instanceof BlockFlowerPot);
        TAGS.put("banners", state -> state.getBlock() instanceof BlockBanner);
    }

    private BlockTags() {
    }

    static boolean contains(ResourceLocation tag, IBlockState state) {
        ResourceLocation id = Block.REGISTRY.getNameForObject(state.getBlock());
        if (id == null || "minecraft".equals(id.getNamespace()) || !"minecraft".equals(tag.getNamespace())) {
            return false;
        }
        Predicate<IBlockState> test = TAGS.get(tag.getPath());
        return test != null && test.test(state);
    }

    private static Predicate<IBlockState> wooden(Class<? extends Block> type) {
        return state -> type.isInstance(state.getBlock()) && state.getMaterial() == Material.WOOD;
    }

    private static boolean hasOre(IBlockState state, String name) {
        Item item = Item.getItemFromBlock(state.getBlock());
        if (item == null || !OreDictionary.doesOreNameExist(name)) {
            return false;
        }
        ItemStack stack = new ItemStack(item, 1, state.getBlock().damageDropped(state));
        return !stack.isEmpty() && OreDictionary.containsMatch(false, OreDictionary.getOres(name), stack);
    }
}
