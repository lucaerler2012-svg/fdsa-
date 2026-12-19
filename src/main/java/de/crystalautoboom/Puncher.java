package de.crystalautoboom;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Puncher {
    private static final int MAX_WAIT_TICKS = 20;

    private static class Entry {
        final EndCrystal crystal;
        int age = 0;

        Entry(EndCrystal crystal) {
            this.crystal = crystal;
        }
    }

    private final Config config;
    private final List<Entry> queue = new ArrayList<>();
    private int cooldown = 0;

    public Puncher(Config config) {
        this.config = config;
    }

    public void add(EndCrystal crystal) {
        if (config.maxQueue > queue.size()) {
            queue.add(new Entry(crystal));
        }
    }

    public void clear() {
        queue.clear();
    }

    public void tick(Minecraft mc) {
        Iterator<Entry> it = queue.iterator();
        while (it.hasNext()) {
            Entry e = it.next();
            e.age++;
            if (e.crystal.isRemoved() || e.age > MAX_WAIT_TICKS) {
                it.remove();
            }
        }
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        for (Entry e : queue) {
            if (canHit(mc, e.crystal)) {
                mc.gameMode.attack(mc.player, e.crystal);
                queue.remove(e);
                cooldown = config.attackDelayTicks;
                return;
            }
        }
    }

    private boolean canHit(Minecraft mc, EndCrystal target) {
        double range = mc.player.entityInteractionRange();
        double distSq = target.getBoundingBox().distanceToSqr(mc.player.getEyePosition());
        return range * range >= distSq;
    }
}
