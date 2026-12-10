package com.server.altarrevive;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class RevivePrices {

    public record ItemRequirement(Item item, int count) {}

    public record PriceEntry(String description, List<ItemRequirement> requirements) {
        public PriceEntry(String description, ItemRequirement... reqs) {
            this(description, List.of(reqs));
        }
    }

    private static ItemRequirement item(Item item, int count) {
        return new ItemRequirement(item, count);
    }

    // 100 различных дорогих цен, колеблющихся по составу и редкости
    public static final List<PriceEntry> ALL_PRICES = List.of(
        new PriceEntry("1 Незеритовый слиток + 8 Алмазов", item(Items.NETHERITE_INGOT, 1), item(Items.DIAMOND, 8)),
        new PriceEntry("2 Алмазных блока + 24 Изумруда", item(Items.DIAMOND_BLOCK, 2), item(Items.EMERALD, 24)),
        new PriceEntry("16 Алмазов + 16 Стержней вихря", item(Items.DIAMOND, 16), item(Items.BREEZE_ROD, 16)),
        new PriceEntry("1 Тотем бессмертия + 16 Плачущего обсидиана", item(Items.TOTEM_OF_UNDYING, 1), item(Items.CRYING_OBSIDIAN, 16)),
        new PriceEntry("4 Золотых блока + 8 Осколков эха", item(Items.GOLD_BLOCK, 4), item(Items.ECHO_SHARD, 8)),
        new PriceEntry("3 Изумрудных блока + 2 Кристалла Энда", item(Items.EMERALD_BLOCK, 3), item(Items.END_CRYSTAL, 2)),
        new PriceEntry("4 Незеритовых лома + 4 Дыхания дракона", item(Items.NETHERITE_SCRAP, 4), item(Items.DRAGON_BREATH, 4)),
        new PriceEntry("1 Зачарованное золотое яблоко + 8 Золотых яблок", item(Items.ENCHANTED_GOLDEN_APPLE, 1), item(Items.GOLDEN_APPLE, 8)),
        new PriceEntry("1 Звезда Незера + 32 Обсидиана", item(Items.NETHER_STAR, 1), item(Items.OBSIDIAN, 32)),
        new PriceEntry("3 Древних обломка + 16 Эндер-жемчугов", item(Items.ANCIENT_DEBRIS, 3), item(Items.ENDER_PEARL, 16)),
        new PriceEntry("20 Алмазов + 6 Ока Эндера", item(Items.DIAMOND, 20), item(Items.ENDER_EYE, 6)),
        new PriceEntry("5 Золотых блоков + 12 Огненных стержней", item(Items.GOLD_BLOCK, 5), item(Items.BLAZE_ROD, 12)),
        new PriceEntry("2 Панциря шалкера + 1 Алмазный блок", item(Items.SHULKER_SHELL, 2), item(Items.DIAMOND_BLOCK, 1)),
        new PriceEntry("1 Голова визер-скелета + 4 Слёзы гаста", item(Items.WITHER_SKELETON_SKULL, 1), item(Items.GHAST_TEAR, 4)),
        new PriceEntry("1 Сердце моря + 2 Золотых блока", item(Items.HEART_OF_THE_SEA, 1), item(Items.GOLD_BLOCK, 2)),
        new PriceEntry("1 Незеритовый слиток + 4 Слёзы гаста", item(Items.NETHERITE_INGOT, 1), item(Items.GHAST_TEAR, 4)),
        new PriceEntry("2 Алмазных блока + 2 Золотых блока", item(Items.DIAMOND_BLOCK, 2), item(Items.GOLD_BLOCK, 2)),
        new PriceEntry("16 Алмазов + 8 Алмазов", item(Items.DIAMOND, 16), item(Items.DIAMOND, 8)),
        new PriceEntry("1 Тотем бессмертия + 24 Изумруда", item(Items.TOTEM_OF_UNDYING, 1), item(Items.EMERALD, 24)),
        new PriceEntry("4 Золотых блока + 16 Стержней вихря", item(Items.GOLD_BLOCK, 4), item(Items.BREEZE_ROD, 16)),
        new PriceEntry("3 Изумрудных блока + 16 Плачущего обсидиана", item(Items.EMERALD_BLOCK, 3), item(Items.CRYING_OBSIDIAN, 16)),
        new PriceEntry("4 Незеритовых лома + 8 Осколков эха", item(Items.NETHERITE_SCRAP, 4), item(Items.ECHO_SHARD, 8)),
        new PriceEntry("1 Зачарованное золотое яблоко + 2 Кристалла Энда", item(Items.ENCHANTED_GOLDEN_APPLE, 1), item(Items.END_CRYSTAL, 2)),
        new PriceEntry("1 Звезда Незера + 4 Дыхания дракона", item(Items.NETHER_STAR, 1), item(Items.DRAGON_BREATH, 4)),
        new PriceEntry("3 Древних обломка + 8 Золотых яблок", item(Items.ANCIENT_DEBRIS, 3), item(Items.GOLDEN_APPLE, 8)),
        new PriceEntry("20 Алмазов + 32 Обсидиана + 4 Алмаза", item(Items.DIAMOND, 20), item(Items.OBSIDIAN, 32), item(Items.DIAMOND, 4)),
        new PriceEntry("5 Золотых блоков + 16 Эндер-жемчугов + 4 Алмаза", item(Items.GOLD_BLOCK, 5), item(Items.ENDER_PEARL, 16), item(Items.DIAMOND, 4)),
        new PriceEntry("2 Панциря шалкера + 6 Ока Эндера + 4 Алмаза", item(Items.SHULKER_SHELL, 2), item(Items.ENDER_EYE, 6), item(Items.DIAMOND, 4)),
        new PriceEntry("1 Голова визер-скелета + 12 Огненных стержней + 4 Алмаза", item(Items.WITHER_SKELETON_SKULL, 1), item(Items.BLAZE_ROD, 12), item(Items.DIAMOND, 4)),
        new PriceEntry("1 Сердце моря + 1 Алмазный блок + 4 Алмаза", item(Items.HEART_OF_THE_SEA, 1), item(Items.DIAMOND_BLOCK, 1), item(Items.DIAMOND, 4)),
        new PriceEntry("1 Незеритовый слиток + 12 Огненных стержней + 4 Алмаза", item(Items.NETHERITE_INGOT, 1), item(Items.BLAZE_ROD, 12), item(Items.DIAMOND, 4)),
        new PriceEntry("2 Алмазных блока + 1 Алмазный блок + 4 Алмаза", item(Items.DIAMOND_BLOCK, 2), item(Items.DIAMOND_BLOCK, 1), item(Items.DIAMOND, 4)),
        new PriceEntry("16 Алмазов + 4 Слёзы гаста + 4 Алмаза", item(Items.DIAMOND, 16), item(Items.GHAST_TEAR, 4), item(Items.DIAMOND, 4)),
        new PriceEntry("1 Тотем бессмертия + 2 Золотых блока + 4 Алмаза", item(Items.TOTEM_OF_UNDYING, 1), item(Items.GOLD_BLOCK, 2), item(Items.DIAMOND, 4)),
        new PriceEntry("4 Золотых блока + 8 Алмазов + 4 Алмаза", item(Items.GOLD_BLOCK, 4), item(Items.DIAMOND, 8), item(Items.DIAMOND, 4)),
        new PriceEntry("3 Изумрудных блока + 24 Изумруда + 4 Алмаза", item(Items.EMERALD_BLOCK, 3), item(Items.EMERALD, 24), item(Items.DIAMOND, 4)),
        new PriceEntry("4 Незеритовых лома + 16 Стержней вихря + 4 Алмаза", item(Items.NETHERITE_SCRAP, 4), item(Items.BREEZE_ROD, 16), item(Items.DIAMOND, 4)),
        new PriceEntry("1 Зачарованное золотое яблоко + 16 Плачущего обсидиана + 4 Алмаза", item(Items.ENCHANTED_GOLDEN_APPLE, 1), item(Items.CRYING_OBSIDIAN, 16), item(Items.DIAMOND, 4)),
        new PriceEntry("1 Звезда Незера + 8 Осколков эха + 4 Алмаза", item(Items.NETHER_STAR, 1), item(Items.ECHO_SHARD, 8), item(Items.DIAMOND, 4)),
        new PriceEntry("3 Древних обломка + 2 Кристалла Энда + 4 Алмаза", item(Items.ANCIENT_DEBRIS, 3), item(Items.END_CRYSTAL, 2), item(Items.DIAMOND, 4)),
        new PriceEntry("20 Алмазов + 4 Дыхания дракона + 4 Алмаза", item(Items.DIAMOND, 20), item(Items.DRAGON_BREATH, 4), item(Items.DIAMOND, 4)),
        new PriceEntry("5 Золотых блоков + 8 Золотых яблок + 4 Алмаза", item(Items.GOLD_BLOCK, 5), item(Items.GOLDEN_APPLE, 8), item(Items.DIAMOND, 4)),
        new PriceEntry("2 Панциря шалкера + 32 Обсидиана + 4 Алмаза", item(Items.SHULKER_SHELL, 2), item(Items.OBSIDIAN, 32), item(Items.DIAMOND, 4)),
        new PriceEntry("1 Голова визер-скелета + 16 Эндер-жемчугов + 4 Алмаза", item(Items.WITHER_SKELETON_SKULL, 1), item(Items.ENDER_PEARL, 16), item(Items.DIAMOND, 4)),
        new PriceEntry("1 Сердце моря + 6 Ока Эндера + 4 Алмаза", item(Items.HEART_OF_THE_SEA, 1), item(Items.ENDER_EYE, 6), item(Items.DIAMOND, 4)),
        new PriceEntry("1 Незеритовый слиток + 16 Эндер-жемчугов + 4 Алмаза", item(Items.NETHERITE_INGOT, 1), item(Items.ENDER_PEARL, 16), item(Items.DIAMOND, 4)),
        new PriceEntry("2 Алмазных блока + 6 Ока Эндера + 4 Алмаза", item(Items.DIAMOND_BLOCK, 2), item(Items.ENDER_EYE, 6), item(Items.DIAMOND, 4)),
        new PriceEntry("16 Алмазов + 12 Огненных стержней + 4 Алмаза", item(Items.DIAMOND, 16), item(Items.BLAZE_ROD, 12), item(Items.DIAMOND, 4)),
        new PriceEntry("1 Тотем бессмертия + 1 Алмазный блок + 4 Алмаза", item(Items.TOTEM_OF_UNDYING, 1), item(Items.DIAMOND_BLOCK, 1), item(Items.DIAMOND, 4)),
        new PriceEntry("4 Золотых блока + 4 Слёзы гаста + 4 Алмаза", item(Items.GOLD_BLOCK, 4), item(Items.GHAST_TEAR, 4), item(Items.DIAMOND, 4)),
        new PriceEntry("3 Изумрудных блока + 2 Золотых блока + 1 Золотой блок", item(Items.EMERALD_BLOCK, 3), item(Items.GOLD_BLOCK, 2), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("4 Незеритовых лома + 8 Алмазов + 1 Золотой блок", item(Items.NETHERITE_SCRAP, 4), item(Items.DIAMOND, 8), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("1 Зачарованное золотое яблоко + 24 Изумруда + 1 Золотой блок", item(Items.ENCHANTED_GOLDEN_APPLE, 1), item(Items.EMERALD, 24), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("1 Звезда Незера + 16 Стержней вихря + 1 Золотой блок", item(Items.NETHER_STAR, 1), item(Items.BREEZE_ROD, 16), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("3 Древних обломка + 16 Плачущего обсидиана + 1 Золотой блок", item(Items.ANCIENT_DEBRIS, 3), item(Items.CRYING_OBSIDIAN, 16), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("20 Алмазов + 8 Осколков эха + 1 Золотой блок", item(Items.DIAMOND, 20), item(Items.ECHO_SHARD, 8), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("5 Золотых блоков + 2 Кристалла Энда + 1 Золотой блок", item(Items.GOLD_BLOCK, 5), item(Items.END_CRYSTAL, 2), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("2 Панциря шалкера + 4 Дыхания дракона + 1 Золотой блок", item(Items.SHULKER_SHELL, 2), item(Items.DRAGON_BREATH, 4), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("1 Голова визер-скелета + 8 Золотых яблок + 1 Золотой блок", item(Items.WITHER_SKELETON_SKULL, 1), item(Items.GOLDEN_APPLE, 8), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("1 Сердце моря + 32 Обсидиана + 1 Золотой блок", item(Items.HEART_OF_THE_SEA, 1), item(Items.OBSIDIAN, 32), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("1 Незеритовый слиток + 8 Золотых яблок + 1 Золотой блок", item(Items.NETHERITE_INGOT, 1), item(Items.GOLDEN_APPLE, 8), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("2 Алмазных блока + 32 Обсидиана + 1 Золотой блок", item(Items.DIAMOND_BLOCK, 2), item(Items.OBSIDIAN, 32), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("16 Алмазов + 16 Эндер-жемчугов + 1 Золотой блок", item(Items.DIAMOND, 16), item(Items.ENDER_PEARL, 16), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("1 Тотем бессмертия + 6 Ока Эндера + 1 Золотой блок", item(Items.TOTEM_OF_UNDYING, 1), item(Items.ENDER_EYE, 6), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("4 Золотых блока + 12 Огненных стержней + 1 Золотой блок", item(Items.GOLD_BLOCK, 4), item(Items.BLAZE_ROD, 12), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("3 Изумрудных блока + 1 Алмазный блок + 1 Золотой блок", item(Items.EMERALD_BLOCK, 3), item(Items.DIAMOND_BLOCK, 1), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("4 Незеритовых лома + 4 Слёзы гаста + 1 Золотой блок", item(Items.NETHERITE_SCRAP, 4), item(Items.GHAST_TEAR, 4), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("1 Зачарованное золотое яблоко + 2 Золотых блока + 1 Золотой блок", item(Items.ENCHANTED_GOLDEN_APPLE, 1), item(Items.GOLD_BLOCK, 2), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("1 Звезда Незера + 8 Алмазов + 1 Золотой блок", item(Items.NETHER_STAR, 1), item(Items.DIAMOND, 8), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("3 Древних обломка + 24 Изумруда + 1 Золотой блок", item(Items.ANCIENT_DEBRIS, 3), item(Items.EMERALD, 24), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("20 Алмазов + 16 Стержней вихря + 1 Золотой блок", item(Items.DIAMOND, 20), item(Items.BREEZE_ROD, 16), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("5 Золотых блоков + 16 Плачущего обсидиана + 1 Золотой блок", item(Items.GOLD_BLOCK, 5), item(Items.CRYING_OBSIDIAN, 16), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("2 Панциря шалкера + 8 Осколков эха + 1 Золотой блок", item(Items.SHULKER_SHELL, 2), item(Items.ECHO_SHARD, 8), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("1 Голова визер-скелета + 2 Кристалла Энда + 1 Золотой блок", item(Items.WITHER_SKELETON_SKULL, 1), item(Items.END_CRYSTAL, 2), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("1 Сердце моря + 4 Дыхания дракона + 1 Золотой блок", item(Items.HEART_OF_THE_SEA, 1), item(Items.DRAGON_BREATH, 4), item(Items.GOLD_BLOCK, 1)),
        new PriceEntry("1 Незеритовый слиток + 2 Кристалла Энда + 8 Изумрудов", item(Items.NETHERITE_INGOT, 1), item(Items.END_CRYSTAL, 2), item(Items.EMERALD, 8)),
        new PriceEntry("2 Алмазных блока + 4 Дыхания дракона + 8 Изумрудов", item(Items.DIAMOND_BLOCK, 2), item(Items.DRAGON_BREATH, 4), item(Items.EMERALD, 8)),
        new PriceEntry("16 Алмазов + 8 Золотых яблок + 8 Изумрудов", item(Items.DIAMOND, 16), item(Items.GOLDEN_APPLE, 8), item(Items.EMERALD, 8)),
        new PriceEntry("1 Тотем бессмертия + 32 Обсидиана + 8 Изумрудов", item(Items.TOTEM_OF_UNDYING, 1), item(Items.OBSIDIAN, 32), item(Items.EMERALD, 8)),
        new PriceEntry("4 Золотых блока + 16 Эндер-жемчугов + 8 Изумрудов", item(Items.GOLD_BLOCK, 4), item(Items.ENDER_PEARL, 16), item(Items.EMERALD, 8)),
        new PriceEntry("3 Изумрудных блока + 6 Ока Эндера + 8 Изумрудов", item(Items.EMERALD_BLOCK, 3), item(Items.ENDER_EYE, 6), item(Items.EMERALD, 8)),
        new PriceEntry("4 Незеритовых лома + 12 Огненных стержней + 8 Изумрудов", item(Items.NETHERITE_SCRAP, 4), item(Items.BLAZE_ROD, 12), item(Items.EMERALD, 8)),
        new PriceEntry("1 Зачарованное золотое яблоко + 1 Алмазный блок + 8 Изумрудов", item(Items.ENCHANTED_GOLDEN_APPLE, 1), item(Items.DIAMOND_BLOCK, 1), item(Items.EMERALD, 8)),
        new PriceEntry("1 Звезда Незера + 4 Слёзы гаста + 8 Изумрудов", item(Items.NETHER_STAR, 1), item(Items.GHAST_TEAR, 4), item(Items.EMERALD, 8)),
        new PriceEntry("3 Древних обломка + 2 Золотых блока + 8 Изумрудов", item(Items.ANCIENT_DEBRIS, 3), item(Items.GOLD_BLOCK, 2), item(Items.EMERALD, 8)),
        new PriceEntry("20 Алмазов + 8 Алмазов + 8 Изумрудов", item(Items.DIAMOND, 20), item(Items.DIAMOND, 8), item(Items.EMERALD, 8)),
        new PriceEntry("5 Золотых блоков + 24 Изумруда + 8 Изумрудов", item(Items.GOLD_BLOCK, 5), item(Items.EMERALD, 24), item(Items.EMERALD, 8)),
        new PriceEntry("2 Панциря шалкера + 16 Стержней вихря + 8 Изумрудов", item(Items.SHULKER_SHELL, 2), item(Items.BREEZE_ROD, 16), item(Items.EMERALD, 8)),
        new PriceEntry("1 Голова визер-скелета + 16 Плачущего обсидиана + 8 Изумрудов", item(Items.WITHER_SKELETON_SKULL, 1), item(Items.CRYING_OBSIDIAN, 16), item(Items.EMERALD, 8)),
        new PriceEntry("1 Сердце моря + 8 Осколков эха + 8 Изумрудов", item(Items.HEART_OF_THE_SEA, 1), item(Items.ECHO_SHARD, 8), item(Items.EMERALD, 8)),
        new PriceEntry("1 Незеритовый слиток + 16 Плачущего обсидиана + 8 Изумрудов", item(Items.NETHERITE_INGOT, 1), item(Items.CRYING_OBSIDIAN, 16), item(Items.EMERALD, 8)),
        new PriceEntry("2 Алмазных блока + 8 Осколков эха + 8 Изумрудов", item(Items.DIAMOND_BLOCK, 2), item(Items.ECHO_SHARD, 8), item(Items.EMERALD, 8)),
        new PriceEntry("16 Алмазов + 2 Кристалла Энда + 8 Изумрудов", item(Items.DIAMOND, 16), item(Items.END_CRYSTAL, 2), item(Items.EMERALD, 8)),
        new PriceEntry("1 Тотем бессмертия + 4 Дыхания дракона + 8 Изумрудов", item(Items.TOTEM_OF_UNDYING, 1), item(Items.DRAGON_BREATH, 4), item(Items.EMERALD, 8)),
        new PriceEntry("4 Золотых блока + 8 Золотых яблок + 8 Изумрудов", item(Items.GOLD_BLOCK, 4), item(Items.GOLDEN_APPLE, 8), item(Items.EMERALD, 8)),
        new PriceEntry("3 Изумрудных блока + 32 Обсидиана + 8 Изумрудов", item(Items.EMERALD_BLOCK, 3), item(Items.OBSIDIAN, 32), item(Items.EMERALD, 8)),
        new PriceEntry("4 Незеритовых лома + 16 Эндер-жемчугов + 8 Изумрудов", item(Items.NETHERITE_SCRAP, 4), item(Items.ENDER_PEARL, 16), item(Items.EMERALD, 8)),
        new PriceEntry("1 Зачарованное золотое яблоко + 6 Ока Эндера + 8 Изумрудов", item(Items.ENCHANTED_GOLDEN_APPLE, 1), item(Items.ENDER_EYE, 6), item(Items.EMERALD, 8)),
        new PriceEntry("1 Звезда Незера + 12 Огненных стержней + 8 Изумрудов", item(Items.NETHER_STAR, 1), item(Items.BLAZE_ROD, 12), item(Items.EMERALD, 8)),
        new PriceEntry("3 Древних обломка + 1 Алмазный блок + 8 Изумрудов", item(Items.ANCIENT_DEBRIS, 3), item(Items.DIAMOND_BLOCK, 1), item(Items.EMERALD, 8))
    );

    // Фиксирует выбранный случайный прайс за конкретным игроком до его воскрешения
    private static final Map<UUID, Integer> ASSIGNED_PRICE_INDEX = new ConcurrentHashMap<>();

    public static int getOrAssignPriceIndex(UUID playerUuid) {
        return ASSIGNED_PRICE_INDEX.computeIfAbsent(playerUuid,
                uuid -> ThreadLocalRandom.current().nextInt(ALL_PRICES.size()));
    }

    public static PriceEntry getPriceFor(UUID playerUuid) {
        int index = getOrAssignPriceIndex(playerUuid);
        return ALL_PRICES.get(index);
    }

    public static void clearPrice(UUID playerUuid) {
        ASSIGNED_PRICE_INDEX.remove(playerUuid);
    }
}
