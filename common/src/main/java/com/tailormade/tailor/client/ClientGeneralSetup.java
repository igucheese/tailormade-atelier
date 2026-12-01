package com.tailormade.tailor.client;

import com.tailormade.tailor.registries.ModDataComponents;
import com.tailormade.tailor.registries.ModItems;
import dev.architectury.event.events.client.ClientLifecycleEvent;
import dev.architectury.registry.item.ItemPropertiesRegistry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

import static com.tailormade.tailor.Tailormade.MODID;

@Environment(EnvType.CLIENT)
public class ClientGeneralSetup {
    private ClientGeneralSetup() {}

    public static void init() {
        ClientLifecycleEvent.CLIENT_SETUP.register(client -> register());
    }

    public static void register() {
        ItemPropertiesRegistry.register(
                ModItems.PATTERN_HELMET.get(),
                ResourceLocation.fromNamespaceAndPath(MODID, "locked"),
                (stack, level, entity, seed) -> getPredicate(stack, entity)
        );
        ItemPropertiesRegistry.register(
                ModItems.PATTERN_CHESTPLATE.get(),
                ResourceLocation.fromNamespaceAndPath(MODID, "locked"),
                (stack, level, entity, seed) -> getPredicate(stack, entity)
        );
        ItemPropertiesRegistry.register(
                ModItems.PATTERN_LEGGINGS.get(),
                ResourceLocation.fromNamespaceAndPath(MODID, "locked"),
                (stack, level, entity, seed) -> getPredicate(stack, entity)
        );
        ItemPropertiesRegistry.register(
                ModItems.PATTERN_BOOTS.get(),
                ResourceLocation.fromNamespaceAndPath(MODID, "locked"),
                (stack, level, entity, seed) -> getPredicate(stack, entity)
        );
    }

    private static float getPredicate(ItemStack stack, LivingEntity entity) {
        boolean isLocked = Boolean.TRUE.equals(stack.get(ModDataComponents.IS_LOCKED.get()));
        String ownerId = stack.get(ModDataComponents.OWNER_ID.get());
        boolean isMine = ownerId != null && entity != null && !ownerId.isBlank() && UUID.fromString(ownerId).equals(entity.getUUID());
        return !isLocked ? 0.0F : isMine ? 0.5F : 1.0F;
    }
}
