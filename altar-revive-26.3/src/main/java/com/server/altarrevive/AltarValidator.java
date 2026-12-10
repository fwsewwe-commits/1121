package com.server.altarrevive;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class AltarValidator {

    public record AltarCheckResult(
            boolean valid,
            String errorMessage,
            BlockPos beaconPos,
            Container chestContainer,
            List<BlockPos> firePositions
    ) {}

    public static AltarCheckResult findAndValidateAltar(ServerLevel level, BlockPos playerPos) {
        BlockPos foundBeacon = null;
        double bestDist = Double.MAX_VALUE;

        for (int dx = -6; dx <= 6; dx++) {
            for (int dy = -4; dy <= 4; dy++) {
                for (int dz = -6; dz <= 6; dz++) {
                    BlockPos candidate = playerPos.offset(dx, dy, dz);
                    if (level.getBlockState(candidate).is(Blocks.BEACON)) {
                        double dist = candidate.distSqr(playerPos);
                        if (dist < bestDist) {
                            bestDist = dist;
                            foundBeacon = candidate;
                        }
                    }
                }
            }
        }

        if (foundBeacon == null) {
            return new AltarCheckResult(false, "§cРядом (в радиусе 6 блоков) не найден Маяк алтаря!", null, null, List.of());
        }

        int[][] corners = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
        for (int[] c : corners) {
            BlockPos goldPos = foundBeacon.offset(c[0], 0, c[1]);
            BlockPos torchPos = goldPos.above();

            if (!level.getBlockState(goldPos).is(Blocks.GOLD_BLOCK)) {
                return new AltarCheckResult(false, "§cНарушена структура алтаря: по углам вокруг маяка должны стоять 4 Золотых блока!", foundBeacon, null, List.of());
            }
            BlockState torchState = level.getBlockState(torchPos);
            if (!torchState.is(Blocks.REDSTONE_TORCH)) {
                return new AltarCheckResult(false, "§cНарушена структура алтаря: на каждом из 4 золотых блоков должен стоять Красный факел!", foundBeacon, null, List.of());
            }
        }

        int[][] sides = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        List<BlockPos> firePositions = new ArrayList<>();
        for (int[] s : sides) {
            BlockPos netherPos = foundBeacon.offset(s[0], 0, s[1]);
            BlockPos firePos = netherPos.above();

            if (!level.getBlockState(netherPos).is(Blocks.NETHERRACK)) {
                return new AltarCheckResult(false, "§cНарушена структура алтаря: вокруг маяка крестом должны лежать 4 блока Незерака!", foundBeacon, null, List.of());
            }
            BlockState fireState = level.getBlockState(firePos);
            if (!fireState.is(Blocks.FIRE) && !fireState.is(Blocks.SOUL_FIRE)) {
                return new AltarCheckResult(false, "§cАлтарь не зажжён! Подожги все 4 блока незерака вокруг маяка.", foundBeacon, null, List.of());
            }
            firePositions.add(firePos);
        }

        Container foundContainer = findAdjacentChest(level, foundBeacon);
        if (foundContainer == null) {
            return new AltarCheckResult(false, "§cНе найден сундук с подношениями рядом с алтарём!", foundBeacon, null, firePositions);
        }

        return new AltarCheckResult(true, "OK", foundBeacon, foundContainer, firePositions);
    }

    private static Container findAdjacentChest(ServerLevel level, BlockPos beacon) {
        for (int yOffset = 0; yOffset <= 1; yOffset++) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    if (Math.abs(x) < 2 && Math.abs(z) < 2) continue;
                    if (Math.abs(x) == 2 && Math.abs(z) == 2) continue;

                    BlockPos checkPos = beacon.offset(x, yOffset, z);
                    BlockState state = level.getBlockState(checkPos);
                    if (state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST)) {
                        BlockEntity be = level.getBlockEntity(checkPos);
                        if (be instanceof Container container) {
                            return container;
                        }
                    }
                }
            }
        }
        return null;
    }

    public static boolean hasAndConsumeItems(Container container, RevivePrices.PriceEntry price) {
        for (RevivePrices.ItemRequirement req : price.requirements()) {
            int found = 0;
            for (int i = 0; i < container.getContainerSize(); i++) {
                ItemStack stack = container.getItem(i);
                if (!stack.isEmpty() && stack.is(req.item())) {
                    found += stack.getCount();
                }
            }
            if (found < req.count()) {
                return false;
            }
        }

        for (RevivePrices.ItemRequirement req : price.requirements()) {
            int remaining = req.count();
            for (int i = 0; i < container.getContainerSize() && remaining > 0; i++) {
                ItemStack stack = container.getItem(i);
                if (!stack.isEmpty() && stack.is(req.item())) {
                    int take = Math.min(remaining, stack.getCount());
                    stack.shrink(take);
                    remaining -= take;
                    if (stack.isEmpty()) {
                        container.setItem(i, ItemStack.EMPTY);
                    }
                }
            }
        }
        container.setChanged();
        return true;
    }
}
