package local.gtnh.cropinfo;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ic2.api.crops.Crops;
import ic2.core.item.ItemCropSeed;

public class SeedTooltipChecks {
    private static final SeedTooltipHandler HANDLER = new SeedTooltipHandler();
    private static final Item SEEDS = allocate(ItemCropSeed.class);
    private static int cases;

    public static void main(String[] args) throws Exception {
        Crops previous = Crops.instance;
        Crops.instance = new CheckCrops();
        try {
            require(SeedTooltipHandler.class.getMethod("onItemTooltip", ItemTooltipEvent.class)
                    .isAnnotationPresent(SubscribeEvent.class), "Forge subscriber annotation");
            passed("Forge tooltip subscription");

            for (int scan = 0; scan < 4; scan++) {
                NBTTagCompound data = tag(scan);
                NBTTagCompound before = (NBTTagCompound) data.copy();
                List<String> lines = hover(SEEDS, data);
                require(lines.equals(expected(scan, 9, 7, 5)), "seed scan " + scan);
                require(data.equals(before), "seed NBT mutation");
                passed("seed scan " + scan + " name, four rows and NBT integrity");
            }

            List<String> lines = new ArrayList<String>(Arrays.asList("Known Seeds", "\u00a72Gr\u00a779", "\u00a76Ga\u00a777", "\u00a73Re\u00a775"));
            NBTTagCompound knownData = tag(4);
            ItemTooltipEvent knownEvent = event(SEEDS, knownData, lines);
            HANDLER.onItemTooltip(knownEvent);
            List<String> knownExpected = Arrays.asList("Known Seeds", "\u00a72Gr\u00a779", "\u00a76Ga\u00a777", "\u00a73Re\u00a775", "\u00a77Tt 16+5\u00a7r");
            require(lines.equals(knownExpected), "known seed total and native colors");
            HANDLER.onItemTooltip(knownEvent);
            require(lines.equals(knownExpected), "known seed repeated total");
            passed("scan 4 native attributes with a separate idempotent Tt row");
            knownData.setByte("growth", (byte) 12);
            HANDLER.onItemTooltip(knownEvent);
            require(lines.get(4).equals("\u00a77Tt 19+5\u00a7r"), "existing total update");
            passed("known seed total refresh");

            lines = new ArrayList<String>(Arrays.asList("Known Seeds", "\u00a72Gr\u00a779", "\u00a76Ga\u00a777", "\u00a73Re\u00a775", "Other details"));
            HANDLER.onItemTooltip(event(SEEDS, tag(4), lines));
            require(lines.get(4).equals("\u00a77Tt 16+5\u00a7r") && lines.get(5).equals("Other details"), "Tt immediately after native Re");
            passed("scan 4 Tt placement before other details");

            lines = new ArrayList<String>(Arrays.asList("Known Seeds", "\u00a72Gr \u00a779", "\u00a76Ga \u00a777", "\u00a73Re \u00a775", "Other details"));
            HANDLER.onItemTooltip(event(SEEDS, tag(4), lines));
            require(lines.get(4).equals("\u00a77Tt 16+5\u00a7r") && lines.get(5).equals("Other details"), "Tt after spaced native Re");
            passed("Tt placement after native attributes with spaces");

            lines = new ArrayList<String>(Arrays.asList("Known Seeds", "\u00a73Re \u00a775", "\u00a77Tt21\u00a7r"));
            HANDLER.onItemTooltip(event(SEEDS, tag(4), lines));
            require(lines.equals(Arrays.asList("Known Seeds", "\u00a73Re \u00a775", "\u00a77Tt 16+5\u00a7r")), "legacy Tt spacing update");
            passed("legacy unspaced Tt updated without duplication");

            lines = hover(SEEDS, tag(0));
            HANDLER.onItemTooltip(event(SEEDS, tag(0), lines));
            require(lines.equals(expected(0, 9, 7, 5)), "repeated event");
            passed("repeated tooltip name and values deduplication");
            lines = new ArrayList<String>(Arrays.asList("Unknown Seeds", "Other details"));
            HANDLER.onItemTooltip(event(SEEDS, tag(0), lines));
            require(lines.get(1).equals(gold("Brown Mushrooms")), "name directly under title");
            require(lines.get(2).equals("Other details"), "other tooltip details");
            passed("unknown seed name placement");

            for (String field : Arrays.asList("scan", "growth", "gain", "resistance")) {
                NBTTagCompound data = tag(0);
                data.removeTag(field);
                List<String> missingExpected = field.equals("scan") ? Arrays.asList("Unknown Seeds")
                        : Arrays.asList("Unknown Seeds", gold("Brown Mushrooms"));
                require(hover(SEEDS, data).equals(missingExpected), "missing seed field " + field);
                passed("missing seed field " + field);
                data.setString(field, "9");
                require(hover(SEEDS, data).equals(missingExpected), "nonnumeric seed field " + field);
                passed("nonnumeric seed field " + field);
            }

            NBTTagCompound data = tag(0);
            data.setByte("growth", (byte) 0);
            data.setByte("gain", (byte) 0);
            data.setByte("resistance", (byte) 0);
            require(hover(SEEDS, data).equals(expected(0, 0, 0, 0)), "zero seed GGR and total");
            passed("legitimate zero seed attributes and total");
            data = tag(0);
            data.setByte("growth", (byte) 31);
            data.setByte("gain", (byte) 31);
            data.setByte("resistance", (byte) 31);
            require(hover(SEEDS, data).equals(expected(0, 31, 31, 31)), "maximum seed GGR and total");
            passed("maximum seed attributes and total 93 stay gold");

            data = tag(-1);
            require(hover(SEEDS, data).size() == 1, "negative scan");
            passed("invalid scan level");
            data = tag(0);
            data.setString("name", "missing crop");
            require(hover(SEEDS, data).size() == 1, "unregistered crop");
            passed("unregistered seed identity");
            data = tag(0);
            data.removeTag("owner");
            require(hover(SEEDS, data).size() == 1, "missing owner");
            passed("missing seed identity");
            data = tag(0);
            data.removeTag("owner");
            data.removeTag("name");
            data.setShort("id", (short) 0);
            require(hover(SEEDS, data).equals(expected(0, 9, 7, 5)), "legacy crop identity");
            passed("legacy numeric seed identity");

            require(hover(SEEDS, null).size() == 1, "missing NBT");
            passed("missing seed NBT");
            require(hover(allocate(Item.class), tag(0)).size() == 1, "unrelated item");
            passed("nonseed item");
            lines = new ArrayList<String>(Arrays.asList("Empty"));
            HANDLER.onItemTooltip(new ItemTooltipEvent(null, null, lines, false));
            require(lines.equals(Arrays.asList("Empty")), "null stack");
            passed("empty item stack");

            for (int scan = 0; scan <= 4; scan++) {
                data = tag(scan);
                data.setString("name", "weed");
                lines = new ArrayList<String>(Arrays.asList("Weed Seeds", "\u00a72Gr\u00a779", "\u00a76Ga\u00a777", "\u00a73Re\u00a775  Total: 21", gold("Tt21"), gold("GGR 9 / 7 / 5"), "Other details"));
                HANDLER.onItemTooltip(event(SEEDS, data, lines));
                List<String> weedExpected = scan == 0 ? Arrays.asList("Weed Seeds", gold("ic2.crop.weed"), "Other details")
                        : Arrays.asList("Weed Seeds", "Other details");
                require(lines.equals(weedExpected), "weed seed attributes at scan " + scan);
                passed("weed seed suppression at scan " + scan);
            }

            data = tag(4);
            data.setString("name", "weed");
            lines = new ArrayList<String>(Arrays.asList("Weed Seeds", gold("Gr 9"), gold("Ga 7"), gold("Re 5"), gold("Tt 21"), "Other details"));
            HANDLER.onItemTooltip(event(SEEDS, data, lines));
            require(lines.equals(Arrays.asList("Weed Seeds", "Other details")), "spaced weed seed attributes");
            passed("weed seed suppression with spaced attributes");

            Crops.instance = null;
            require(hover(SEEDS, tag(0)).size() == 1, "registry unavailable");
            passed("crop registry initialization boundary");
        } finally {
            Crops.instance = previous;
        }
        System.out.println("PASS " + cases + " seed tooltip checks on the real Forge/IC2 API classpath");
    }

    private static String gold(String text) {
        return "\u00a76" + text + "\u00a7r";
    }

    private static List<String> expected(int scan, int growth, int gain, int resistance) {
        List<String> lines = new ArrayList<String>(Arrays.asList("Unknown Seeds"));
        if (scan == 0) {
            lines.add(gold("Brown Mushrooms"));
        }
        lines.add(gold("Gr " + growth));
        lines.add(gold("Ga " + gain));
        lines.add(gold("Re " + resistance));
        lines.add(gold("Tt " + (growth + gain) + "+" + resistance));
        return lines;
    }

    private static List<String> hover(Item item, NBTTagCompound data) {
        List<String> lines = new ArrayList<String>(Arrays.asList("Unknown Seeds"));
        HANDLER.onItemTooltip(event(item, data, lines));
        return lines;
    }

    private static ItemTooltipEvent event(Item item, NBTTagCompound data, List<String> lines) {
        ItemStack stack = new ItemStack(item);
        stack.setTagCompound(data);
        return new ItemTooltipEvent(stack, null, lines, false);
    }

    private static NBTTagCompound tag(int scan) {
        NBTTagCompound data = new NBTTagCompound();
        data.setString("owner", "test");
        data.setString("name", "brown");
        data.setByte("scan", (byte) scan);
        data.setByte("growth", (byte) 9);
        data.setByte("gain", (byte) 7);
        data.setByte("resistance", (byte) 5);
        return data;
    }

    private static <T> T allocate(Class<T> type) {
        try {
            Field field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            sun.misc.Unsafe allocator = (sun.misc.Unsafe) field.get(null);
            T value = type.cast(allocator.allocateInstance(type));
            if (value instanceof Item) {
                Field delegate = Item.class.getField("delegate");
                delegate.setAccessible(true);
                delegate.set(value, new cpw.mods.fml.common.registry.RegistryDelegate.Delegate<Item>((Item) value, Item.class));
            }
            return value;
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void passed(String name) {
        cases++;
        System.out.println("PASS " + name);
    }
}
