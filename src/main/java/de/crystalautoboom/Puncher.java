package de.crystalautoboom;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class Puncher {
    private static final int MAX_WAIT_TICKS = 20;
    private static final int REMEMBER_TICKS = 40;
    private static final int MIN_AGE = 1;

    private static class Entry {
        final EndCrystal crystal;
        int age = 0;

        Entry(EndCrystal crystal) {
            this.crystal = crystal;
        }
    }

    private final Config config;
    private final List<Entry> queue = new ArrayList<>();
    private final Map<Integer, Integer> known = new HashMap<>();
    private int cooldown = 0;

    public Puncher(Config config) {
        this.config = config;
    }

    public boolean isKnown(int id) {
        return known.containsKey(id);
    }

    public void add(EndCrystal crystal) {
        known.put(crystal.getId(), 0);
        if (config.maxQueue > queue.size()) {
            queue.add(new Entry(crystal));
        }
    }

    public void clear() {
        queue.clear();
        known.clear();
    }

    public void tick(Minecraft mc) {
        known.replaceAll((id, age) -> age + 1);
        known.values().removeIf(age -> age > REMEMBER_TICKS);

        Iterator<Entry> it = queue.iterator();
        while (it.hasNext()) {
            Entry e = it.next();
            e.age++;
            if (e.crystal.isRemoved()) {
                it.remove();
            } else if (e.age > MAX_WAIT_TICKS) {
                CrystalAutoBoom.LOGGER.info("Kristall {} nicht in Reichweite, aufgegeben", e.crystal.getId());
                it.remove();
            }
        }
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (!inputFree(mc.player)) {
            return;
        }
        for (Entry e : queue) {
            if (e.age >= MIN_AGE && inRange(mc.player, e.crystal)) {
                mc.gameMode.attack(mc.player, e.crystal);
                CrystalAutoBoom.LOGGER.info("Schlag auf Kristall {}", e.crystal.getId());
                queue.remove(e);
                cooldown = config.attackDelayTicks + ThreadLocalRandom.current().nextInt(2);
                return;
            }
        }
    }

    private boolean inputFree(Player p) {
        if (p.isUsingItem()) return false;
        return p.containerMenu == p.inventoryMenu;
    }

    private boolean inRange(Player p, EndCrystal target) {
        double range = p.entityInteractionRange();
        double distSq = target.getBoundingBox().distanceToSqr(p.getEyePosition());
        return range * range >= distSq;
    }
}
