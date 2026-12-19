package de.crystalautoboom;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class CrystalAutoBoom implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("crystal-auto-boom");

    private record Pending(BlockPos pos, int[] age) {}

    private final List<Pending> pending = new ArrayList<>();
    private final ArrayDeque<EndCrystal> queue = new ArrayDeque<>();
    private final Set<Integer> handled = new HashSet<>();
    private Config config;
    private int cooldown = 0;

    @Override
    public void onInitializeClient() {
        config = Config.load();

        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (!config.enabled || !level.isClientSide()) return InteractionResult.PASS;
            if (!player.getItemInHand(hand).is(Items.END_CRYSTAL)) return InteractionResult.PASS;

            var state = level.getBlockState(hit.getBlockPos());
            if (!state.is(Blocks.OBSIDIAN) && !state.is(Blocks.BEDROCK)) return InteractionResult.PASS;

            if (config.maxQueue > pending.size()) {
                pending.add(new Pending(hit.getBlockPos().above(), new int[]{0}));
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft mc) {
        if (!config.enabled || mc.player == null || mc.level == null || mc.gameMode == null) {
            pending.clear();
            queue.clear();
            return;
        }

        if (cooldown > 0) cooldown--;

        Iterator<Pending> it = pending.iterator();
        while (it.hasNext()) {
            Pending p = it.next();
            p.age()[0]++;
            if (p.age()[0] > 10) {
                it.remove();
                continue;
            }
            List<EndCrystal> found = mc.level.getEntitiesOfClass(EndCrystal.class, new AABB(p.pos()));
            for (EndCrystal crystal : found) {
                if (handled.add(crystal.getId())) {
                    if (config.maxQueue > queue.size()) {
                        queue.add(crystal);
                    }
                    it.remove();
                    break;
                }
            }
        }
        if (handled.size() > 256) handled.clear();

        if
