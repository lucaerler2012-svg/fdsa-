package de.crystalautoboom;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CrystalAutoBoom implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("crystal-auto-boom");

    @Override
    public void onInitializeClient() {
        Config config = Config.load();
        Attacker attacker = new Attacker(config);

        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (!config.enabled || !level.isClientSide()) return InteractionResult.PASS;
            if (!player.getItemInHand(hand).is(Items.END_CRYSTAL)) return InteractionResult.PASS;
            var state = level.getBlockState(hit.getBlockPos());
            if (state.is(Blocks.OBSIDIAN) || state.is(Blocks.BEDROCK)) {
                attacker.onPlace(hit.getBlockPos().above());
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(attacker::tick);
    }
}
