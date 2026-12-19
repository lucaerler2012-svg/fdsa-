package de.crystalautoboom;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class Attacker {
    private final Config config;
    private final Puncher puncher;
    private final Map<BlockPos, Integer> pending = new HashMap<>();

    public Attacker(Config config) {
        this.config = config;
        this.puncher = new Puncher(config);
    }

    public void onPlace(BlockPos pos) {
        if (config.maxQueue > pending.size()) {
            pending.put(pos, 0);
        }
    }

    public void tick(Minecraft mc) {
        if (!config.enabled || mc.player == null || mc.level == null || mc.gameMode == null) {
            pending.clear();
            puncher.clear();
            return;
        }
        Iterator<Map.Entry<BlockPos, Integer>> it = pending.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<BlockPos, Integer> e = it.next();
            if (searchAt(mc, e.getKey())) {
                it.remove();
                continue;
            }
            e.setValue(e.getValue() + 1);
            if (e.getValue() > 10) {
                it.remove();
            }
        }
        puncher.tick(mc);
    }

    private boolean searchAt(Minecraft mc, BlockPos pos) {
        List<EndCrystal> found = mc.level.getEntitiesOfClass(EndCrystal.class, new AABB(pos));
        if (found.isEmpty()) return false;
        puncher.add(found.get(0));
        return true;
    }
}
