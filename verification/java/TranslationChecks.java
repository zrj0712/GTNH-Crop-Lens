package local.gtnh.cropinfo;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StringTranslate;
import net.minecraft.util.StatCollector;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import ic2.api.crops.CropCard;
import ic2.api.crops.Crops;
import ic2.core.item.ItemCropSeed;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;

public class TranslationChecks {
    private static CropCard currentCrop;
    private static int cases;
    private static final CropInfoProvider PROVIDER = new CropInfoProvider();
    private static final SeedTooltipHandler SEEDS = new SeedTooltipHandler();

    public static void main(String[] args) throws Exception {
        Map<String, String> translations;
        try (InputStream stream = TranslationChecks.class.getResourceAsStream(
                "/assets/gtnhcropinfo/lang/zh_CN.lang")) {
            require(stream != null, "bundled zh_CN resource");
            translations = StringTranslate.parseLangFile(stream);
        }
        require(translations.keySet().stream().filter(key -> !key.startsWith("key.") && !key.startsWith("gtnhcropinfo.")).count() == 79, "79 distinct supplementary keys");
        pass("79 bundled supplementary keys parsed by Minecraft");
        try (InputStream stream = Files.newInputStream(Paths.get(args[0], "baseline-zh.lang"))) {
            translations.putAll(StringTranslate.parseLangFile(stream));
        }
        StringTranslate.replaceWith(translations);
        Crops previous = Crops.instance;
        Crops.instance = new CheckCrops() {
            @Override
            public CropCard getCropCard(ItemStack stack) {
                return currentCrop;
            }
        };
        ItemCropSeed item = allocate(ItemCropSeed.class);
        Field delegate = net.minecraft.item.Item.class.getField("delegate");
        delegate.setAccessible(true);
        delegate.set(item, new cpw.mods.fml.common.registry.RegistryDelegate.Delegate<net.minecraft.item.Item>(
                item, net.minecraft.item.Item.class));
        try {
            for (String line : Files.readAllLines(Paths.get(args[0], "translation-cases.tsv"), StandardCharsets.UTF_8)) {
                String[] columns = line.split("\t", -1);
                CropCard crop = (CropCard) allocate(Class.forName(columns[3]));
                if (!columns[4].isEmpty()) {
                    Field field = crop.getClass().getDeclaredField(columns[4]);
                    field.setAccessible(true);
                    field.set(crop, columns[5]);
                }
                require(crop.name().equals(columns[0]), "actual registry name for " + columns[0] + ", got " + crop.name());
                require(StatCollector.translateToLocal(crop.displayName()).equals(columns[2]), "display name for " + columns[0]);
                pass("actual crop name and translated display " + columns[0]);
                currentCrop = crop;
                ItemStack stack = stack(item, 4);
                require(item.getItemStackDisplayName(stack).equals(columns[2] + "种子"), "native known seed title " + columns[0]);
                pass("native scanned seed title " + columns[0]);
                stack = stack(item, 0);
                require(item.getItemStackDisplayName(stack).equals("未知种子"), "native unknown title");
                List<String> tooltip = new ArrayList<String>(Arrays.asList(item.getItemStackDisplayName(stack)));
                NBTTagCompound before = (NBTTagCompound) stack.getTagCompound().copy();
                require(stack.getItem() instanceof ItemCropSeed, "seed item type");
                require(Crops.instance.getCropCard(stack) == crop, "fixture seed lookup");
                require(stack.getTagCompound().hasKey("scan", 99), "numeric scan fixture");
                SEEDS.onItemTooltip(new ItemTooltipEvent(stack, null, tooltip, false));
                require(tooltip.get(1).equals(gold(columns[2])), "gold translated disclosure " + columns[0]);
                require(tooltip.get(5).equals(gold("Tt 16+5")), "seed total preserved");
                require(before.equals(stack.getTagCompound()), "seed NBT integrity");
                pass("unknown seed gold disclosure and NBT " + columns[0]);
                CheckTile tile = new CheckTile();
                tile.crop = crop;
                tooltip = body(tile, new ArrayList<String>(), 0);
                require(tooltip.get(0).equals(gold(columns[2] + " (Tier " + crop.tier() + ")")), "WAILA disclosure " + columns[0]);
                pass("WAILA translated disclosure " + columns[0]);
            }

            // Match GTBaseCrop's verified displayName contract without running its Forge-dependent initializer.
            currentCrop = allocate(PretranslatedCard.class);
            require(currentCrop.displayName().equals("棕蘑菇"), "GT pretranslated name contract");
            require(item.getItemStackDisplayName(stack(item, 4)).equals("棕蘑菇种子"), "native GT title");
            pass("GT already-translated display names");

            CheckTile tile = new CheckTile();
            tile.crop = currentCrop;
            int tier = currentCrop.tier();
            String original = "Brown Mushrooms (Tier " + tier + ")";
            String localized = "棕蘑菇 (Tier " + tier + ")";
            String suffix = "  \u00a7aMax Size\u00a7r  \u00a7aOptimal Harvest\u00a7r";
            for (int scan = 1; scan <= 4; scan++) {
                List<String> tooltip = new ArrayList<String>(Arrays.asList(original + suffix, "Other details"));
                body(tile, tooltip, scan);
                require(tooltip.get(0).equals(localized + suffix), "scanned WAILA suffix and colors at " + scan);
                require(tooltip.get(1).equals("Other details"), "other lines preserved");
                body(tile, tooltip, scan);
                require(tooltip.stream().filter(s -> s.contains(localized)).count() == 1, "scanned duplicate prevention");
                pass("scanned WAILA localization, colors and dedup at scan " + scan);
            }
            List<String> tooltip = new ArrayList<String>(Arrays.asList(gold(original)));
            body(tile, tooltip, 0);
            require(tooltip.get(0).equals(gold(localized)), "old raw gold row migrated");
            require(tooltip.stream().filter(s -> s.contains(localized)).count() == 1, "old gold row not duplicated");
            pass("previous gold name row localized once");
            tooltip = new ArrayList<String>(Arrays.asList(original + suffix));
            PROVIDER.getWailaBody(null, tooltip, accessor(tile, data(4)), config("IC2Crops:cropName"));
            require(tooltip.get(0).equals(original + suffix), "name setting respected");
            pass("WAILA cropName toggle respected");

            currentCrop = CheckCard.createWeed();
            tile.crop = currentCrop;
            tooltip = body(tile, new ArrayList<String>(), 0);
            require(tooltip.equals(Arrays.asList(gold("杂草 (Tier 0)"))), "translated weed without attributes");
            pass("Chinese weed name preserves GGR suppression");

            currentCrop = CheckCard.create("Strawberry", 1);
            StringTranslate.replaceWith(new HashMap<String, String>());
            tooltip = new ArrayList<String>(Arrays.asList("Unknown Seeds"));
            SEEDS.onItemTooltip(new ItemTooltipEvent(stack(item, 0), null, tooltip, false));
            require(tooltip.get(1).equals(gold("Strawberry")), "English fallback");
            pass("language reload retains English raw name");
            StringTranslate.replaceWith(translations);
            tooltip = new ArrayList<String>(Arrays.asList("未知种子"));
            SEEDS.onItemTooltip(new ItemTooltipEvent(stack(item, 0), null, tooltip, false));
            require(tooltip.get(1).equals(gold("草莓")), "Chinese reload");
            pass("language reload picks up Chinese without a cached name");
        } finally {
            Crops.instance = previous;
        }
        System.out.println("PASS " + cases + " translation checks with actual installed crop classes");
    }

    private static ItemStack stack(ItemCropSeed item, int scan) {
        ItemStack stack = new ItemStack(item);
        NBTTagCompound tag = data(scan);
        tag.setByte("scan", (byte) scan);
        stack.setTagCompound(tag);
        return stack;
    }

    private static NBTTagCompound data(int scan) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setByte("scanLevel", (byte) scan);
        tag.setByte("growth", (byte) 9);
        tag.setByte("gain", (byte) 7);
        tag.setByte("resistance", (byte) 5);
        return tag;
    }

    private static List<String> body(CheckTile tile, List<String> tooltip, int scan) throws Exception {
        return PROVIDER.getWailaBody(null, tooltip, accessor(tile, data(scan)), config());
    }

    private static IWailaDataAccessor accessor(TileEntity tile, NBTTagCompound tag) throws Exception {
        Method method = CropInfoChecks.class.getDeclaredMethod("accessor", TileEntity.class, NBTTagCompound.class);
        method.setAccessible(true);
        return (IWailaDataAccessor) method.invoke(null, tile, tag);
    }

    private static IWailaConfigHandler config(String... disabled) throws Exception {
        Method method = CropInfoChecks.class.getDeclaredMethod("config", String[].class);
        method.setAccessible(true);
        return (IWailaConfigHandler) method.invoke(null, (Object) disabled);
    }

    private static class PretranslatedCard extends CheckCard {
        PretranslatedCard() {
            super("Brown Mushrooms", 1);
        }

        @Override
        public String name() {
            return "Brown Mushrooms";
        }

        @Override
        public int tier() {
            return 1;
        }

        @Override
        public String displayName() {
            return StatCollector.translateToLocal("gt.crop.brown_mushrooms.name");
        }
    }

    private static <T> T allocate(Class<T> type) throws Exception {
        Field field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        field.setAccessible(true);
        sun.misc.Unsafe allocator = (sun.misc.Unsafe) field.get(null);
        return type.cast(allocator.allocateInstance(type));
    }

    private static String gold(String text) {
        return "\u00a76" + text + "\u00a7r";
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void pass(String message) {
        cases++;
        System.out.println("PASS " + message);
    }
}
