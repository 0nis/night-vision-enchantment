package nl.onis.nightvisionenchantment;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class NightVisionEnchantmentMod implements ModInitializer {

    public static final String MOD_ID = "nightvisionenchantment";

    private static final RegistryKey<Enchantment> NIGHT_VISION = RegistryKey.of(
            RegistryKeys.ENCHANTMENT,
            Identifier.of(MOD_ID, "night_vision")
    );

    private static final int DURATION = 220;

    private static final Set<UUID> GIVEN = new HashSet<>();

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(NightVisionEnchantmentMod::tick);
        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) -> GIVEN.remove(handler.getPlayer().getUuid())
        );
    }

    private static void tick(MinecraftServer server) {
        Optional<? extends RegistryEntry<Enchantment>> enchantment = server.getRegistryManager()
                .get(RegistryKeys.ENCHANTMENT)
                .getEntry(NIGHT_VISION);
        if (enchantment.isEmpty()) {
            return; // Disabled by a data pack
        }

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (EnchantmentHelper.getEquipmentLevel(enchantment.get(), player) > 0) {
                player.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.NIGHT_VISION, DURATION, 0, true, false, false
                ));
                GIVEN.add(player.getUuid());
            } else if (GIVEN.remove(player.getUuid())) {
                removeOurNightVision(player);
            }
        }
    }

    private static void removeOurNightVision(ServerPlayerEntity player) {
        StatusEffectInstance current = player.getStatusEffect(StatusEffects.NIGHT_VISION);
        if (current != null && current.isAmbient() && current.getDuration() <= DURATION) {
            player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }
}
