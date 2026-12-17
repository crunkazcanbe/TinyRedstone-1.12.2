package com.dannyandson.tinyredstone.blocks.panelcells;

import com.dannyandson.tinyredstone.TinyRedstone;
import com.dannyandson.tinyredstone.blocks.RenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 3D Logic Gate look = Project Red 1.12 gates (MIT, MrTJP; models/textures/wire masks copied from ProjectRed
 * 4.9.4, see NOTICE): 2px circuit base, raised 3D wires (border + matte, lit red when on), vanilla-style redstone
 * torches, chips, pointers, levers, sensors and the array-cell frames. Component positions + on/off rules are
 * ported 1:1 from PR's integration/gaterenders.scala. Works without Project Red installed.
 *
 * Local frame while drawing = PR block space: x right, y up, z 0 = front (output side), 1 block = 1 cell.
 */
@SideOnly(Side.CLIENT)
public final class PRGateRenderer {
    private PRGateRenderer() {}

    private static final String TEX = TinyRedstone.MODID + ":block/pr/";
    public static final String[] SPRITES = {"base", "pointer", "yellowchipon", "yellowchipoff", "redchipon", "redchipoff",
            "minuschipon", "minuschipoff", "pluschipon", "pluschipoff", "lever", "solar0", "rainsensor", "cells",
            "busxcvr", "busrand", "busconv", "businput", "bordermatte", "wirematte-on", "wirematte-off"};

    private static final Map<String, float[][]> OBJ = new HashMap<>();
    private static Map<String, int[][]> wires;
    private static final FloatBuffer MAT = BufferUtils.createFloatBuffer(16);

    // per-frame state, filled by prepare()
    private static final boolean[] W = new boolean[8], T = new boolean[8], C = new boolean[4];
    private static BufferBuilder buf;
    private static int light, sky, blk, a;

    static void render(LogicGate g, int rotation, float pt, int combinedLight, float alpha) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.5f, 0.5f, 0f);
        GlStateManager.rotate(rotation * 90f, 0f, 0f, 1f);
        GlStateManager.translate(-0.5f, -0.5f, 0f);
        // cell space (x, y, z-up, front = +y) -> PR block space (x, y-up, z, front = z0)
        GlStateManager.translate(0f, 1f, 0f);
        MAT.clear();
        MAT.put(new float[]{1, 0, 0, 0, 0, 0, 1, 0, 0, -1, 0, 0, 0, 0, 0, 1});
        MAT.flip();
        GlStateManager.multMatrix(MAT);
        GlStateManager.enableAlpha();
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1f);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);

        light = combinedLight; sky = (light >> 16) & 0xFFFF; blk = light & 0xFFFF; a = (int) (alpha * 255);
        buf = Tessellator.getInstance().getBuffer();
        boolean lit = GL11.glIsEnabled(GL11.GL_LIGHTING); // no normals here: GL lighting would darken the board
        GlStateManager.disableLighting();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_LMAP_COLOR);
        draw(g, pt);
        Tessellator.getInstance().draw();
        if (lit) GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }

    private static void draw(LogicGate g, float pt) {
        Arrays.fill(W, false); Arrays.fill(T, false); Arrays.fill(C, false);
        boolean out = g.isOutputOn();
        int s = (g.inRight() ? 2 : 0) | (g.inBack() ? 4 : 0) | (g.inLeft() ? 8 : 0) | (out ? 0x10 : 0);
        GateType type = g.getGateType();
        if (type != GateType.NULL_CELL && type != GateType.INVERT_CELL && type != GateType.BUFFER_CELL) // PR: these cells carry their own base
            obj("base", 0.5, 0, 0.5, "base", 0xFFFFFF);
        switch (type) {
            case OR:
                W[0] = (s & 0x10) == 0; W[1] = (s & 2) != 0; W[2] = (s & 4) != 0; W[3] = (s & 8) != 0;
                wires("or", 4); torch(8, 9, 6, (s & 0xE) == 0); torch(8, 2.5, 8, !W[0]); break;
            case NOR:
                W[0] = (s & 0x11) != 0; W[1] = (s & 2) != 0; W[2] = (s & 4) != 0; W[3] = (s & 8) != 0;
                wires("nor", 4); torch(8, 9, 6, (s & 0xE) == 0); break;
            case NOT:
                if (out) s |= 0xA0; // PR's NOT also drives left/right
                W[0] = (s & 0x11) != 0; W[1] = (s & 0x22) != 0; W[2] = (s & 4) != 0; W[3] = (s & 0x88) != 0;
                wires("not", 4); torch(8, 8, 6, (s & 0xF0) != 0); break;
            case AND:
                W[0] = (s & 0x11) == 0; W[3] = (s & 2) != 0; W[1] = (s & 4) != 0; W[2] = (s & 8) != 0;
                wires("and", 4); torch(4, 8, 6, !W[2]); torch(12, 8, 6, !W[3]); torch(8, 8, 6, !W[1]); torch(8, 2, 8, !W[0]); break;
            case NAND:
                W[0] = (s & 0x11) != 0; W[3] = (s & 2) != 0; W[1] = (s & 4) != 0; W[2] = (s & 8) != 0;
                wires("nand", 4); torch(4, 8, 6, !W[2]); torch(12, 8, 6, !W[3]); torch(8, 8, 6, !W[1]); break;
            case XOR:
                W[0] = (s & 0x11) != 0; W[3] = (s & 2) != 0; W[2] = (s & 8) != 0; W[1] = !W[3] && !W[2];
                wires("xor", 4); torch(4.5, 8, 6, !W[2] && !W[1]); torch(11.5, 8, 6, !W[3] && !W[1]); torch(8, 12, 6, W[1]); break;
            case XNOR:
                W[0] = (s & 2) != 0 && (s & 8) == 0; W[1] = (s & 8) != 0 && (s & 2) == 0; W[2] = (s & 8) != 0;
                W[3] = (s & 2) != 0; W[4] = !W[3] && !W[2];
                wires("xnor", 5); torch(8, 2, 8, (s & 0x11) != 0); torch(4.5, 8, 6, !W[4] && (s & 8) == 0);
                torch(11.5, 8, 6, !W[4] && (s & 2) == 0); torch(8, 12, 6, (s & 2) == 0 && (s & 8) == 0); break;
            case BUFFER:
                if (out) s |= 0xA0;
                W[0] = (s & 4) == 0; W[1] = (s & 0x22) != 0; W[2] = (s & 0x44) != 0; W[3] = (s & 0x88) != 0;
                wires("buffer", 4); torch(8, 3.5, 8, (s & 4) != 0); torch(8, 9, 6, (s & 4) == 0); break;
            case MULTIPLEXER: {
                W[2] = (s & 4) == 0; W[3] = (s & 4) != 0; W[4] = (s & 8) != 0; W[5] = (s & 2) != 0;
                boolean t2 = (s & 8) == 0 && W[3], t3 = (s & 4) == 0 && !W[5];
                W[0] = t2; W[1] = t3;
                wires("multiplexer", 6); torch(8, 2, 8, (s & 0x10) != 0); torch(9, 10.5, 6, !W[3]); torch(4.5, 8, 6, t2); torch(11.5, 8, 6, t3); break;
            }
            case PULSE_FORMER:
                W[0] = (s & 4) == 0; W[1] = (s & 4) != 0; W[2] = (s & 0x14) == 4;
                wires("pulse", 3); torch(4, 9.5, 6, W[0]); torch(11, 9.5, 6, W[1]); torch(8, 3.5, 8, (s & 0x10) != 0); break;
            case REPEATER:
                W[0] = (s & 0x10) == 0; W[1] = (s & 4) != 0;
                wires("repeater", 2); torch(8, 2, 6, (s & 0x10) != 0); torch(12.5, 12, 6, (s & 4) == 0); break;
            case RANDOMIZER:
                W[2] = (s & 4) != 0; W[0] = (s & 0x11) != 0; W[1] = (s & 0x22) != 0; W[3] = (s & 0x88) != 0;
                W[4] = W[5] = W[6] = W[2];
                wires("rand", 7); chip("yellowchip", 8, 5.5, out); chip("yellowchip", 11.5, 11.5, false); chip("yellowchip", 4.5, 11.5, false); break;
            case RS_LATCH:
                if (!out) s |= 0x40; // !Q on the back torch
                W[0] = (s & 0x88) != 0; W[1] = (s & 0x22) != 0;
                wires("rslatch", 2); torch(8, 3, 6, (s & 0x10) != 0); torch(8, 13, 6, (s & 0x40) != 0); break;
            case TOGGLE_LATCH:
                if (!out) s |= 0x40;
                W[0] = (s & 8) != 0; W[1] = (s & 2) != 0;
                wires("toglatch", 2); torch(4, 4, 6, (s & 0x10) != 0); torch(4, 12, 6, (s & 0x40) != 0);
                obj(out ? "leveron" : "leveroff", 11 / 16.0, 2 / 16.0, 0.5, "lever", 0xFFFFFF); break;
            case TRANSPARENT_LATCH: {
                // our enable input is RIGHT, data is LEFT -> PR's clock (back) / data (sides)
                boolean en = g.inRight(), data = g.inLeft();
                W[0] = !out; W[1] = en; W[2] = !en; W[3] = out; W[4] = data;
                wires("translatch", 5); torch(4, 12.5, 6, W[2]); torch(4, 8, 6, !W[2] && !W[4]); torch(8, 8, 6, !W[1] && !W[3]);
                torch(8, 2, 8, out); torch(14, 8, 8, out); break;
            }
            case LIGHT_SENSOR:
                W[0] = out; wires("lightsensor", 1); obj("solar", 0.5, 0, 5.5 / 16, "solar0", 0xFFFFFF); break;
            case RAIN_SENSOR:
                W[0] = out; wires("rainsensor", 1); obj("rainsensor", 0.5, 0, 6 / 16.0, "rainsensor", 0xFFFFFF); break;
            case TIMER:
                W[0] = (s & 0x88) != 0; W[1] = (s & 0x22) != 0; W[2] = (s & 4) != 0;
                wires("time", 3); torch(8, 3, 6, out); torch(8, 8, 12, true);
                pointer(8, 8, 8, 1, g.pointerFraction(pt, g.getInterval()) * Math.PI * 2); break;
            case SEQUENCER: {
                torch(8, 8, 12, true); torch(8, 3, 6, out); torch(13, 8, 6, false); torch(8, 13, 6, false); torch(3, 8, 6, false);
                double max = Math.max(1, g.getInterval()) * 4.0;
                double t = Minecraft.getMinecraft().world == null ? 0 : Minecraft.getMinecraft().world.getTotalWorldTime() % (long) max;
                pointer(8, 8, 8, 1, (t + pt) / max * Math.PI * 2); break;
            }
            case COUNTER: {
                W[0] = (s & 8) != 0; W[1] = (s & 2) != 0;
                wires("count", 2); torch(11, 8, 12, true); torch(8, 3, 6, out); torch(8, 13, 6, g.getCounterValue() == 0);
                double v = g.getCounterValue() / (double) Math.max(1, g.getMaxCount());
                pointer(11, 8, 8, 1.2, Math.toRadians(v * (340 - 220) + 210)); break;
            }
            case STATE_CELL: {
                boolean running = g.getPulseRemaining() > 0;
                W[0] = out; W[1] = (s & 4) != 0; W[2] = !running || (s & 4) != 0; W[3] = (s & 0x88) != 0; W[4] = (s & 2) != 0;
                wires("statecell", 5); torch(10, 3.5, 6, out); torch(13, 8, 12, running); chip("redchip", 6.5, 10, running);
                double f = running ? 1 - g.getPulseRemaining() / (double) Math.max(1, g.getInterval()) : 0;
                pointer(13, 8, 8, 1, f * Math.PI * 2 - Math.PI / 2); break;
            }
            case SYNCHRONIZER: {
                boolean l = g.inLeft(), r = g.inRight();
                W[0] = !l; W[1] = !r; W[2] = (s & 4) != 0; W[3] = l && r; W[4] = (s & 8) != 0; W[5] = (s & 2) != 0;
                wires("sync", 6); chip("redchip", 4.5, 9, l); chip("redchip", 11.5, 9, r); torch(8, 3, 6, out); break;
            }
            case COMPARATOR: {
                boolean sub = g.isSubtractMode();
                W[0] = (s & 0x10) == 0; W[1] = (s & 2) != 0; W[2] = (s & 4) != 0; W[3] = (s & 8) != 0;
                if (sub) { boolean x = W[1]; W[1] = W[3]; W[3] = x; }
                wires("comparator", 4); torch(8, 2, 6, out);
                chip("minuschip", 5, 8, sub && out); chip("pluschip", 11, 8, !sub && out); break;
            }
            // ---- array / bus cells: PR's 3D frames + cables (logic inert until bundled cable lands) ----
            case NULL_CELL:
                cell("nullcellbase", 0xFFFFFF); cell("cellstand", 0xFFFFFF);
                cellWire("nullcellbottomwire", g.inBack()); cellWire("nullcelltopwire", g.inLeft() || g.inRight()); sideWires(g.inLeft() || g.inRight()); break;
            case INVERT_CELL:
            case BUFFER_CELL: {
                boolean inv = type == GateType.INVERT_CELL;
                if (inv) { W[0] = !out; wires("invcell", 1); torch(8, 8, 6, !g.inBack()); }
                else { W[0] = out; W[1] = g.inBack(); wires("buffcell", 2); torch(11, 13, 6, g.inBack()); torch(8, 8, 6, !g.inBack()); }
                cell("extendedcellbase", 0xFFFFFF); cell("cellplate", 0xFFFFFF); cell("cellstand", 0xFFFFFF);
                cellWire("extendedcellbottomwire", g.inBack()); cellWire("extendedcelltopwire", g.inLeft() || g.inRight()); sideWires(g.inLeft() || g.inRight()); break;
            }
            case AND_CELL: {
                boolean sig = g.inLeft() || g.inRight();
                W[0] = (s & 4) == 0 || !sig; W[1] = (s & 4) != 0;
                wires("andcell", 2); torch(8, 13, 6, (s & 4) == 0); torch(8, 2, 8, out); torch(8, 8, 4, !sig);
                cell("cellstand", 0xFFFFFF); cellWire("nullcelltopwire", sig); sideWires(sig); break;
            }
            case BUS_TRANSCEIVER:
                W[0] = (s & 2) != 0; W[1] = (s & 8) != 0; wires("busxcvr", 2); obj("busxcvr", 0.5, 0, 0.5, "busxcvr", 0xFFFFFF); break;
            case BUS_RANDOMIZER:
                W[0] = (s & 2) != 0; W[1] = (s & 8) != 0; wires("busrand1", 2); obj("busrand", 0.5, 0, 0.5, "busrand", 0xFFFFFF); break;
            case BUS_CONVERTER:
                W[0] = out; W[1] = (s & 2) != 0; W[2] = (s & 8) != 0; wires("busconv", 3); obj("busconv", 0.5, 0, 0.5, "busconv", 0xFFFFFF); break;
            case BUS_INPUT_PANEL:
                W[0] = out; wires("businput", 1); obj("businput", 0.5, 0, 0.5, "businput", 0xFFFFFF); break;
            default: // our own cells PR never had (stretching cell, segment display, dec counter): own art on the PR base
                flat(new ResourceLocation(TinyRedstone.MODID, "block/gate_" + type.name().toLowerCase(Locale.ROOT)), out);
        }
    }

    // ---------------------------------------------------------------- components

    private static void torch(double x, double z, int h, boolean on) {
        TextureAtlasSprite sp = RenderHelper.getSprite(new ResourceLocation(on ? "minecraft:blocks/redstone_torch_on" : "minecraft:blocks/redstone_torch_off"));
        double y1 = (h + 1) / 16.0, vTop = 6 + h - (h + 1), vBot = 6 + h; // v(pixels) = 6 + h - y(pixels)
        for (int k = -1; k <= 1; k += 2) {
            double zf = (z + k) / 16, xf = (x + k) / 16;
            quad(sp, (x - 2) / 16, 0, zf, 6, vBot, (x + 2) / 16, 0, zf, 10, vBot, (x + 2) / 16, y1, zf, 10, vTop, (x - 2) / 16, y1, zf, 6, vTop);
            quad(sp, xf, 0, (z - 2) / 16, 6, vBot, xf, 0, (z + 2) / 16, 10, vBot, xf, y1, (z + 2) / 16, 10, vTop, xf, y1, (z - 2) / 16, 6, vTop);
        }
        double y = h / 16.0;
        quad(sp, (x - 1) / 16, y, (z + 1) / 16, 7, 8, (x + 1) / 16, y, (z + 1) / 16, 9, 8, (x + 1) / 16, y, (z - 1) / 16, 9, 6, (x - 1) / 16, y, (z - 1) / 16, 7, 6);
    }

    private static void chip(String kind, double x, double z, boolean on) {
        obj("chip", x / 16, 0, z / 16, kind + (on ? "on" : "off"), 0xFFFFFF);
    }

    private static void pointer(double x, double y, double z, double scale, double angle) {
        float[][] m = model("pointer");
        TextureAtlasSprite sp = sprite("pointer");
        double r = -angle + Math.PI, cos = Math.cos(r), sin = Math.sin(r);
        for (float[] q : m) {
            double[] p = new double[20];
            for (int i = 0; i < 4; i++) {
                double px = q[i * 5] * scale, pz = q[i * 5 + 2] * scale;
                p[i * 5] = px * cos + pz * sin + x / 16;
                p[i * 5 + 1] = q[i * 5 + 1] + (y - 1) / 16;
                p[i * 5 + 2] = -px * sin + pz * cos + z / 16;
                p[i * 5 + 3] = q[i * 5 + 3] * 16; p[i * 5 + 4] = q[i * 5 + 4] * 16;
            }
            emit(sp, p, 0xFFFFFF);
        }
    }

    private static void cell(String name, int color) { obj(name, 0.5, 0, 0.5, "cells", color); }

    private static int cellColor(boolean on) { int r = (on ? 255 : 0) / 2 + 60; return r << 16; }

    private static void cellWire(String name, boolean on) { cell(name, cellColor(on)); }

    private static void sideWires(boolean on) {
        obj("cellsidewire", 0.5 - 7.001 / 16, 0, 0.5, "cells", cellColor(on));
        obj("cellsidewire", 0.5 + 7.001 / 16, 0, 0.5, "cells", cellColor(on));
    }

    private static void flat(ResourceLocation art, boolean on) {
        TextureAtlasSprite sp = RenderHelper.getSprite(art);
        double y = 2.05 / 16;
        quad(sp, 0, y, 1, 0, 16, 1, y, 1, 16, 16, 1, y, 0, 16, 0, 0, y, 0, 0, 0);
    }

    /** PR WireModel3D: per rectangle a border slab (bordermatte, +0.01) and the wire (wirematte on/off, +0.02). */
    private static void wires(String name, int count) {
        if (wires == null) loadWires();
        TextureAtlasSprite border = sprite("bordermatte");
        for (int i = 0; i < count; i++) {
            int[][] rects = wires.get(name + "-" + i);
            if (rects == null) continue;
            TextureAtlasSprite top = sprite(W[i] ? "wirematte-on" : "wirematte-off");
            for (int[] r : rects) {
                int bx = Math.max(0, r[0] - 2), by = Math.max(0, r[1] - 2);
                int bx2 = Math.min(32, r[0] + r[2] + 2), by2 = Math.min(32, r[1] + r[3] + 2);
                double d = 0.0004 - 0.01 / 50;
                box(border, bx / 32.0 + d, 0.125, by / 32.0 + d, bx2 / 32.0 - d, 0.135, by2 / 32.0 - d);
                d = 0.0004 - 0.02 / 50;
                box(top, r[0] / 32.0 + d, 0.125, r[1] / 32.0 + d, (r[0] + r[2]) / 32.0 - d, 0.145, (r[1] + r[3]) / 32.0 - d);
            }
        }
    }

    /** Box with position-projected UVs (like CCL generateBlock): top u=x v=z, sides u=x|z v=1-y. */
    private static void box(TextureAtlasSprite sp, double x0, double y0, double z0, double x1, double y1, double z1) {
        double X0 = x0 * 16, X1 = x1 * 16, Z0 = z0 * 16, Z1 = z1 * 16, V0 = 16 - y1 * 16, V1 = 16 - y0 * 16;
        quad(sp, x0, y1, z0, X0, Z0, x0, y1, z1, X0, Z1, x1, y1, z1, X1, Z1, x1, y1, z0, X1, Z0);
        quad(sp, x0, y0, z0, X0, V1, x1, y0, z0, X1, V1, x1, y1, z0, X1, V0, x0, y1, z0, X0, V0);
        quad(sp, x0, y0, z1, X0, V1, x1, y0, z1, X1, V1, x1, y1, z1, X1, V0, x0, y1, z1, X0, V0);
        quad(sp, x0, y0, z0, Z0, V1, x0, y0, z1, Z1, V1, x0, y1, z1, Z1, V0, x0, y1, z0, Z0, V0);
        quad(sp, x1, y0, z0, Z0, V1, x1, y0, z1, Z1, V1, x1, y1, z1, Z1, V0, x1, y1, z0, Z0, V0);
    }

    private static void obj(String name, double ox, double oy, double oz, String tex, int color) {
        TextureAtlasSprite sp = sprite(tex);
        for (float[] q : model(name)) {
            double[] p = new double[20];
            for (int i = 0; i < 4; i++) {
                p[i * 5] = q[i * 5] + ox; p[i * 5 + 1] = q[i * 5 + 1] + oy; p[i * 5 + 2] = q[i * 5 + 2] + oz;
                p[i * 5 + 3] = q[i * 5 + 3] * 16; p[i * 5 + 4] = q[i * 5 + 4] * 16;
            }
            emit(sp, p, color);
        }
    }

    private static void quad(TextureAtlasSprite sp, double... v) { emit(sp, v, 0xFFFFFF); }

    /** 4 vertices of (x, y, z, u, v) with u/v in sprite pixels (0..16). */
    private static void emit(TextureAtlasSprite sp, double[] v, int color) {
        int r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255;
        for (int i = 0; i < 4; i++)
            buf.pos(v[i * 5], v[i * 5 + 1], v[i * 5 + 2]).tex(sp.getInterpolatedU(v[i * 5 + 3]), sp.getInterpolatedV(v[i * 5 + 4]))
                    .lightmap(sky, blk).color(r, g, b, a).endVertex();
    }

    private static TextureAtlasSprite sprite(String n) { return RenderHelper.getSprite(new ResourceLocation(TEX + n)); }

    // ---------------------------------------------------------------- loading

    /** OBJ quads as float[20] (x,y,z,u,v)*4; x mirrored + v flipped like PR's CCL OBJParser(InvertX). */
    private static float[][] model(String name) {
        return OBJ.computeIfAbsent(name, n -> {
            List<float[]> v = new ArrayList<>(), vt = new ArrayList<>(), quads = new ArrayList<>();
            try (BufferedReader r = reader("models/pr/" + n + ".obj")) {
                String line;
                while ((line = r.readLine()) != null) {
                    String[] t = line.trim().split("\\s+");
                    if (t[0].equals("v")) v.add(new float[]{-Float.parseFloat(t[1]), Float.parseFloat(t[2]), Float.parseFloat(t[3])});
                    else if (t[0].equals("vt")) vt.add(new float[]{Float.parseFloat(t[1]), 1 - Float.parseFloat(t[2])});
                    else if (t[0].equals("f")) {
                        int k = t.length - 1;
                        for (int s = 1; s + 1 < k; s += 2) { // fan into quads (last one may be a doubled triangle)
                            int[] idx = {0, s, s + 1, Math.min(s + 2, k - 1)};
                            float[] q = new float[20];
                            for (int i = 0; i < 4; i++) {
                                String[] f = t[1 + idx[i]].split("/");
                                float[] p = v.get(Integer.parseInt(f[0]) - 1);
                                float[] uv = f.length > 1 && !f[1].isEmpty() ? vt.get(Integer.parseInt(f[1]) - 1) : new float[2];
                                q[i * 5] = p[0]; q[i * 5 + 1] = p[1]; q[i * 5 + 2] = p[2]; q[i * 5 + 3] = uv[0]; q[i * 5 + 4] = uv[1];
                            }
                            quads.add(q);
                        }
                    }
                }
            } catch (Exception e) {
                TinyRedstone.LOGGER.error("Tiny Redstone: could not load gate model " + n, e);
            }
            return quads.toArray(new float[0][]);
        });
    }

    private static void loadWires() {
        wires = new HashMap<>();
        try (BufferedReader r = reader("pr/wires.txt")) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.startsWith("#") || line.trim().isEmpty()) continue;
                String[] t = line.trim().split(" ");
                int[][] rects = new int[t.length - 1][];
                for (int i = 1; i < t.length; i++) rects[i - 1] = Arrays.stream(t[i].split(",")).mapToInt(Integer::parseInt).toArray();
                wires.put(t[0], rects);
            }
        } catch (Exception e) {
            TinyRedstone.LOGGER.error("Tiny Redstone: could not load gate wires", e);
        }
    }

    private static BufferedReader reader(String path) throws java.io.IOException {
        return new BufferedReader(new InputStreamReader(Minecraft.getMinecraft().getResourceManager()
                .getResource(new ResourceLocation(TinyRedstone.MODID, path)).getInputStream(), StandardCharsets.UTF_8));
    }
}
