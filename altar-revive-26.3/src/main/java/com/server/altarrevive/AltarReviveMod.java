package com.server.altarrevive;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AltarReviveMod implements ModInitializer {

    public static final String MOD_ID = "altarrevive";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("AltarRevive (Server-Side) initialized for Minecraft 26.3!");

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity instanceof ServerPlayer deadPlayer) {
                int idx = RevivePrices.getOrAssignPriceIndex(deadPlayer.getUUID());
                RevivePrices.PriceEntry entry = RevivePrices.ALL_PRICES.get(idx);
                deadPlayer.sendSystemMessage(Component.literal(
                        "§cВы погибли! §7Цена вашего воскрешения на алтаре (#" + (idx + 1) + "): §e" + entry.description()
                ));
            }
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            registerPriceCommand(dispatcher, "ревайв_прайс");
            registerPriceCommand(dispatcher, "revive_price");

            registerReviveCommand(dispatcher, "ревайв");
            registerReviveCommand(dispatcher, "revive");
        });

        ServerTickEvents.END_SERVER_TICK.register(RitualAnimator::onServerTick);
    }

    private void registerPriceCommand(CommandDispatcher<CommandSourceStack> dispatcher, String commandName) {
        dispatcher.register(Commands.literal(commandName)
                .then(Commands.argument("ник", StringArgumentType.word())
                        .suggests((ctx, builder) -> {
                            for (ServerPlayer p : ctx.getSource().getServer().getPlayerList().getPlayers()) {
                                if (p.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
                                    builder.suggest(p.getName().getString());
                                }
                            }
                            return builder.buildFuture();
                        })
                        .executes(this::executePriceCommand)
                )
        );
    }

    private void registerReviveCommand(CommandDispatcher<CommandSourceStack> dispatcher, String commandName) {
        dispatcher.register(Commands.literal(commandName)
                .then(Commands.argument("ник", StringArgumentType.word())
                        .suggests((ctx, builder) -> {
                            for (ServerPlayer p : ctx.getSource().getServer().getPlayerList().getPlayers()) {
                                if (p.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
                                    builder.suggest(p.getName().getString());
                                }
                            }
                            return builder.buildFuture();
                        })
                        .executes(this::executeReviveCommand)
                )
        );
    }

    private int executePriceCommand(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        String targetName = StringArgumentType.getString(ctx, "ник");
        MinecraftServer server = source.getServer();

        ServerPlayer target = server.getPlayerList().getPlayerByName(targetName);
        if (target == null) {
            source.sendFailure(Component.literal("§cИгрок с ником §e" + targetName + " §cне найден на сервере (он должен быть в сети в режиме наблюдателя)."));
            return 0;
        }

        if (target.gameMode.getGameModeForPlayer() != GameType.SPECTATOR) {
            source.sendFailure(Component.literal("§e" + target.getName().getString() + " §cсейчас жив и не нуждается в воскрешении!"));
            return 0;
        }

        int priceIdx = RevivePrices.getOrAssignPriceIndex(target.getUUID());
        RevivePrices.PriceEntry price = RevivePrices.ALL_PRICES.get(priceIdx);

        source.sendSuccess(() -> Component.literal(
                "§6[Алтарь Воскрешения] §fДля возрождения игрока §b" + target.getName().getString()
                        + " §7(тариф #" + (priceIdx + 1) + "/100) §fположите в сундук алтаря:\n§e➤ " + price.description()
        ), false);
        return 1;
    }

    private int executeReviveCommand(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        if (!(source.getEntity() instanceof ServerPlayer initiator)) {
            source.sendFailure(Component.literal("§cЭту команду может использовать только игрок у алтаря!"));
            return 0;
        }

        if (initiator.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
            source.sendFailure(Component.literal("§cПризраки не могут проводить ритуал воскрешения!"));
            return 0;
        }

        String targetName = StringArgumentType.getString(ctx, "ник");
        MinecraftServer server = source.getServer();
        ServerPlayer target = server.getPlayerList().getPlayerByName(targetName);

        if (target == null) {
            source.sendFailure(Component.literal("§cИгрок §e" + targetName + " §cдолжен быть онлайн на сервере в режиме наблюдателя!"));
            return 0;
        }

        if (target.gameMode.getGameModeForPlayer() != GameType.SPECTATOR) {
            source.sendFailure(Component.literal("§e" + target.getName().getString() + " §cи так жив!"));
            return 0;
        }

        ServerLevel level = initiator.serverLevel();

        AltarValidator.AltarCheckResult altar = AltarValidator.findAndValidateAltar(level, initiator.blockPosition());
        if (!altar.valid()) {
            source.sendFailure(Component.literal(altar.errorMessage()));
            return 0;
        }

        int priceIdx = RevivePrices.getOrAssignPriceIndex(target.getUUID());
        RevivePrices.PriceEntry price = RevivePrices.ALL_PRICES.get(priceIdx);

        if (!AltarValidator.hasAndConsumeItems(altar.chestContainer(), price)) {
            source.sendFailure(Component.literal(
                    "§cВ сундуке алтаря недостаточно подношений для §b" + target.getName().getString()
                            + "§c!\n§fТребуется: §e" + price.description()
            ));
            return 0;
        }

        RevivePrices.clearPrice(target.getUUID());

        RitualAnimator.startReviveRitual(server, level, initiator, target, altar.beaconPos(), altar.firePositions());
        return 1;
    }
}
