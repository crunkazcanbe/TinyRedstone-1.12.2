package com.dannyandson.tinyredstone.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

/**
 * 1.12.2: "made_from" = the block a tiny block / cover was chopped from. 1.12 blocks need a meta
 * (wool colour, plank type...), so the item tag carries {namespace, path, meta}.
 */
public class MadeFrom {

    @SuppressWarnings("deprecation")
    public static IBlockState state(ResourceLocation id, int meta) {
        Block block = ForgeRegistries.BLOCKS.getValue(id);
        if (block == null) return null;
        try {
            return block.getStateFromMeta(meta);
        } catch (Exception e) {
            return block.getDefaultState();
        }
    }

    public static String displayName(ResourceLocation id, int meta) {
        Block block = ForgeRegistries.BLOCKS.getValue(id);
        if (block == null) return id.toString();
        ItemStack stack = new ItemStack(block, 1, meta);
        return stack.isEmpty() ? block.getLocalizedName() : stack.getDisplayName();
    }

    public static NBTTagCompound tag(ResourceLocation id, int meta) {
        NBTTagCompound t = new NBTTagCompound();
        t.setString("namespace", id.getResourceDomain());
        t.setString("path", id.getResourcePath());
        t.setInteger("meta", meta);
        return t;
    }

    /** sprites in the order drawCube wants: top, front, right, back, left, bottom (null = unknown block) */
    @SideOnly(Side.CLIENT)
    public static TextureAtlasSprite[] sprites(ResourceLocation id, int meta) {
        IBlockState state = state(id, meta);
        if (state == null) return null;
        IBakedModel model = Minecraft.getMinecraft().getBlockRendererDispatcher().getModelForState(state);
        TextureAtlasSprite particle = model.getParticleTexture();
        EnumFacing[] order = {EnumFacing.UP, EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.DOWN};
        TextureAtlasSprite[] out = new TextureAtlasSprite[6];
        for (int i = 0; i < 6; i++) {
            TextureAtlasSprite s = particle;
            try {
                List<BakedQuad> quads = model.getQuads(state, order[i], 0L);
                if (!quads.isEmpty()) s = quads.get(0).getSprite();
            } catch (Exception ignored) {
            }
            out[i] = s;
        }
        return out;
    }
}
