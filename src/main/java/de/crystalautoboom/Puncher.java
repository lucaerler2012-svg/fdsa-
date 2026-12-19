package de.crystalautoboom;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

import java.util.ArrayDeque;

public class Puncher {
    private final Config config;
    private final ArrayDeque<EndCrystal> queue = new ArrayDeque<>();
    private int cooldown = 0;

    public Puncher(Config config) {
        this.config = config;
    }

    public void add(EndCrystal crystal) {
        if (config.maxQueue > queue.size()) {
            queue.add(crystal);
        }
    }

    public void clear() {
        queue.clear();
    }

    public void tick(Minecraft mc) {
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        EndCrystal target = queue.poll();
        while (target != null) {
            if (canHit(mc, target)) {
                mc.gameMode.attack(mc.player, target);
                cooldown = config.attackDelayTicks;
                return;
            }
            target = queue.poll();
        }
    }

    private boolean canHit(Minecraft mc, EndCrystal target) {
        if (target.isRemoved()) return false;
        double range = mc.player.entityInteractionRange();
        double distSq = target.getBoundingBox().distanceToSqr(mc.player.getEyePosition());
        return range * range >= distSq;
    }
}
