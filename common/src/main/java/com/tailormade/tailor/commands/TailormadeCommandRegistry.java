package com.tailormade.tailor.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.tailormade.tailor.config.TailormadeServerConfig;
import com.tailormade.tailor.data.DesignData;
import com.tailormade.tailor.data.PowderRoomSavedData;
import com.tailormade.tailor.data.records.DesignDataRecord;
import com.tailormade.tailor.network.payloads.SyncSkinLayerRemovePayload;
import com.tailormade.tailor.registries.ModDataComponents;
import com.tailormade.tailor.utils.OldDataMerger;
import com.tailormade.tailor.utils.files.TemplateConverter;
import dev.architectury.networking.NetworkManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.UUID;

public final class TailormadeCommandRegistry {
    private TailormadeCommandRegistry() {}

    public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("tailormade")
                .then(Commands.literal("skin")
                        .then(Commands.literal("delete")
                                .executes(context -> deleteSkin(context.getSource()))
                        )
                )
                .then(Commands.literal("inventory")
                        .then(Commands.literal("update")
                                .executes(context -> updateInventory(context.getSource()))
                        )
                )
                .then(Commands.literal("admin")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("getAllPatterns")
                                .executes(context -> getAllPatterns(context.getSource()))
                        )
                        .then(Commands.literal("oldData")
                                .then(Commands.literal("count")
                                        .executes(context -> countOldData(context.getSource()))
                                )
                                .then(Commands.literal("merge")
                                        .executes(context -> mergeOldData(context.getSource()))
                                )
                                .then(Commands.literal("cleanUp")
                                        .executes(context -> cleanUpOldData(context.getSource()))
                                )
                        )
                        .then(Commands.literal("create")
                                .then(Commands.literal("template")
                                        .then(Commands.argument("inputFileName", StringArgumentType.string())
                                                .then(Commands.argument("outputFileName", StringArgumentType.string())
                                                        .executes(context -> {
                                                            String inputFileName = StringArgumentType.getString(context, "inputFileName");
                                                            String outputFileName = StringArgumentType.getString(context, "outputFileName");
                                                            return createPatternTemplate(context.getSource(), inputFileName, outputFileName);
                                                        })
                                                )
                                        )
                                )
                        )
                        .then(Commands.literal("set")
                                .then(Commands.literal("dyeCost")
                                        .then(Commands.argument("multiplier", FloatArgumentType.floatArg())
                                                .executes(context -> {
                                                    float multiplier = FloatArgumentType.getFloat(context, "multiplier");
                                                    return setDyeCostMultiplier(context.getSource(), multiplier);
                                                })
                                        )
                                )
                        )
                )
        );
    }

    private static int getAllPatterns(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        Collection<DesignDataRecord> designs = DesignData.get(level).index();
        for (DesignDataRecord d: designs) {
            source.sendSuccess(() -> Component.translatable("command.tailormade.updateAllData.listed", d.name(), d.uuid().toString(), d.designerId().toString()), true);
        }
        return 1;
    }

    private static int countOldData(CommandSourceStack source) {
        MinecraftServer server = source.getServer();
        int counted = OldDataMerger.countMergeRequiredDesigns(server);
        source.sendSuccess(() -> Component.translatable("command.tailormade.updateAllData.count_merge_required", counted), true);
        return counted;
    }
    private static int mergeOldData(CommandSourceStack source) {
        MinecraftServer server = source.getServer();
        int processed = OldDataMerger.mergeAllDimensionsData(server);
        source.sendSuccess(() -> Component.translatable("command.tailormade.updateAllData.merged", processed), true);
        return processed;
    }
    private static int cleanUpOldData(CommandSourceStack source) {
        MinecraftServer server = source.getServer();
        int counted = OldDataMerger.cleanUp(server);
        source.sendSuccess(() -> Component.translatable("command.tailormade.updateAllData.clean_up", counted), true);
        return counted;
    }

    private static int createPatternTemplate(CommandSourceStack source, String inputFileName, String outputFileName) {
        MinecraftServer server = source.getServer();

        Path inputDir = server.getServerDirectory().toAbsolutePath().resolve("tailormade_exports");
        Path inputFile = inputDir.resolve(inputFileName + ".nbt");

        Path outputDir = server.getServerDirectory().toAbsolutePath().resolve("tailormade_templates");
        Path outputFile = outputDir.resolve(outputFileName + ".json");

        if (!Files.exists(inputFile)) {
            source.sendFailure(Component.literal("[TailorMade] Input file not found: " + inputFile));
            return 0;
        }

        try {
            CompoundTag exportedNbt = NbtIo.read(inputFile);
            if (exportedNbt == null) {
                source.sendFailure(Component.literal("[TailorMade] Failed to read NBT (empty or corrupt): " + inputFile));
                return 0;
            }

            String json = TemplateConverter.toTemplateJson(exportedNbt);

            Files.createDirectories(outputDir);
            Files.writeString(outputFile, json, StandardCharsets.UTF_8);

            source.sendSuccess(() -> Component.literal("[TailorMade] Converted template: " + outputFile), true);
            return 1;
        } catch (IOException e) {
            source.sendFailure(Component.literal("[TailorMade] Conversion failed: " + e.getMessage()));
            e.printStackTrace();
            return 0;
        }
    }

    private static int setDyeCostMultiplier(CommandSourceStack source, float multiplier) {
        TailormadeServerConfig.DYE_COST_MULTIPLIER.set(multiplier);
        source.sendSuccess(() -> Component.translatable("command.tailormade.set.dyecost.done", multiplier), true);
        return 1;
    }

    private static int deleteSkin(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        ServerLevel level = player.serverLevel();
        PowderRoomSavedData.get(level).removeSkinLayer(player.getUUID());
        NetworkManager.sendToPlayer(player, new SyncSkinLayerRemovePayload(player.getUUID()));
        source.sendSuccess(() -> Component.translatable("command.tailormade.skin.delete.done"), true);
        return 1;
    }

    private static int updateInventory(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        ServerLevel level = player.serverLevel();
        Inventory inv = player.getInventory();
        int processed = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.has(ModDataComponents.PATTERN_ID.get())) continue;
            // データ取得
            String id = stack.get(ModDataComponents.PATTERN_ID.get());
            if (id == null || id.isBlank()) continue;
            DesignDataRecord design = DesignData.get(level).get(UUID.fromString(id));
            if (design == null) continue;
            stack.set(ModDataComponents.OWNER_ID.get(), design.userId().toString());
            if (design.isLocked()) {
                stack.set(ModDataComponents.IS_LOCKED.get(), true);
            }
            if (design.showOverlay()) {
                stack.set(ModDataComponents.SHOW_OVERLAY.get(), true);
            }
            processed++;
        }
        int finalProcessed = processed;
        source.sendSuccess(() -> Component.translatable("command.tailormade.inventory.update.done", finalProcessed), true);
        return 1;
    }
}