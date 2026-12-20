package de.crystalautoboom;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class Attacker {
    private final Config config;
    private BlockPos target = null;
    private int waited = 0;
    private int cooldown = 0;
    private int lastHit = -1;

    public Attacker(Config config) {
        this.config = config;
    }

    public void onPlace(BlockPos pos) {
        target = pos;
        waited = 0;
    }

    public void tick(Minecraft mc) {
        if (cooldown > 0) cooldown--;
        if (target == null || !config.enabled) return;
        if (mc.player == null || mc.level == null || mc.gameMode == null) {
            target = null;
            return;
        }
        waited++;
        if (waited > 10) {
            target = null;
            return;
        }
        if (cooldown > 0) return;

        List<EndCrystal> found = mc.level.getEntitiesOfClass(EndCrystal.class, new AABB(target));
        for (EndCrystal crystal : found) {
            if (crystal.isRemoved() || crystal.getId() == lastHit) continue;
            mc.gameMode.attack(mc.player, crystal);
            lastHit = crystal.getId();
            cooldown = config.attackDelayTicks;
            target = null;
            return;
        }
    }
}
