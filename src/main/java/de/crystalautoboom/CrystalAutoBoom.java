package de.crystalautoboom;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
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

/**
 * Wenn du einen End-Kristall platzierst, wird genau dieser Kristall automatisch angeschlagen.
 * Lag-Schutz: nur eigene Kristalle, 1 Schlag pro Intervall, begrenzte Warteschlange,
 * keine Suche in der ganzen Welt (nur kleine Box an der Platzier-Stelle).
 */
public class CrystalAutoBoom implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("crystal-auto-boom");

    /** Platzierte Position, auf die wir warten, dass der Kristall dort erscheint. */
    private record Pending(BlockPos pos, int[] age) {}

    private final List<Pending> pending = new ArrayList<>();
    private final ArrayDeque<EndCrystal> queue = new ArrayDeque<>();
    private final Set<Integer> handled = new HashSet<>();
    private Config config;
    private int cooldown = 0;

    @Override
    public void onInitializeClient() {
        config = Config.load();

        // Merken, wo du einen Kristall platzierst
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (!config.enabled || !level.isClientSide()) return InteractionResult.PASS;
            if (!player.getItemInHand(hand).is(Items.END_CRYSTAL)) return InteractionResult.PASS;

            var state = level.getBlockState(hit.getBlockPos());
            if (!state.is(Blocks.OBSIDIAN) && !state.is(Blocks.BEDROCK)) return InteractionResult.PASS;

            if (pending.size() < config.maxQueue) {
                pending.add(new Pending(hit.getBlockPos().above(), new int[]{0}));
            }
            return InteractionResult.PASS; // normales Platzieren nicht veraendern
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

        // 1) Auf den Kristall an der Platzier-Stelle warten (max. 10 Ticks)
        Iterator<Pending> it = pending.iterator();
        while (it.hasNext()) {
            Pending p = it.next();
            if (++p.age()[0] > 10) {
                it.remove();
                continue;
            }
            // Nur eine winzige Box an genau dieser Stelle absuchen
            List<EndCrystal> found = mc.level.getEntitiesOfClass(EndCrystal.class, new AABB(p.pos()));
            for (EndCrystal crystal : found) {
                if (handled.add(crystal.getId())) {
                    if (queue.size() < config.maxQueue) queue.add(crystal);
                    it.remove();
                    break;
                }
            }
        }
        if (handled.size() > 256) handled.clear();

        // 2) Hoechstens EIN Schlag pro Intervall
        if (cooldown > 0 || mc.screen != null) return;

        EndCrystal target;
        while ((target = queue.poll()) != null) {
            if (target.isRemoved()) continue;
            double maxDist = mc.player.entityInteractionRange();
            if (target.getBoundingBox().distanceToSqr(mc.player.getEyePosition()) > maxDist * maxDist) continue;

            mc.gameMode.attack(mc.player, target);
            mc.player.swing(InteractionHand.MAIN_HAND);
            cooldown = config.attackDelayTicks;
            break;
        }
    }
}
