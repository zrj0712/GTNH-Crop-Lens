package local.gtnh.cropinfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import cpw.mods.fml.common.Mod;
import ic2.api.crops.Crops;
import ic2.core.item.ItemCropSeed;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;

public class TotalConfigChecks {
    private static int cases;

    public static void main(String[] args) throws Exception {
        check("{gr}+{ga}|{re}", 5, 6, 7, "11+7");
        check("{gr}+{ga}*0.8|{re}", 5, 6, 7, "9.8+7");
        check("({gr}+{ga})*0.8|{re}", 5, 6, 7, "8.8+7");
        check("{gr}+{ga}+{re}", 5, 6, 7, "18");
        check("{GR}|{Ga}|{RE}", 5, 6, 7, "5+6+7");
        check("({gr}-{ga})/3|-.8", 5, 6, 7, "-0.333+-0.8");
        check("1/6|2/3", 5, 6, 7, "0.167+0.667");
        check("0|0", 0, 0, 0, "0+0");
        check("{gr}+{ga}|{re}", 31, 31, 31, "62+31");

        for (String formula : Arrays.asList("", "1|", "|1", "1||2", "{ge}", "{gr", "(1+2", "1..2", "1/0", "1+'+'+2")) {
            try {
                TotalExpression.format(formula, 5, 6, 7);
                throw new AssertionError("invalid formula was accepted: " + formula);
            } catch (IllegalArgumentException | ArithmeticException expected) {
                pass("invalid formula rejected: " + formula);
            }
        }
        try {
            char[] input = new char[257];
            Arrays.fill(input, '1');
            TotalExpression.format(new String(input), 5, 6, 7);
            throw new AssertionError("oversized formula was accepted");
        } catch (IllegalArgumentException expected) {
            pass("oversized formula rejected");
        }

        Mod metadata = CropInfoAddon.class.getAnnotation(Mod.class);
        require(metadata.guiFactory().equals(CropInfoGuiFactory.class.getName()), "Forge config factory metadata");
        require(new CropInfoGuiFactory().mainConfigGuiClass() == TotalConfigScreen.class, "Forge config screen");
        pass("Forge mod config entry points");

        try (java.io.InputStream language = TotalConfigChecks.class.getResourceAsStream(
                "/assets/gtnhcropinfo/lang/en_US.lang")) {
            require(language != null, "English configuration labels");
            net.minecraft.util.StringTranslate.inject(language);
        }
        TotalConfigScreen screen = new TotalConfigScreen(null);
        FakeField input = new FakeField();
        net.minecraft.client.gui.GuiButton save = new net.minecraft.client.gui.GuiButton(0, 0, 0, "Save");
        setField(screen, "formulaField", input);
        setField(screen, "saveButton", save);
        Method updatePreview = TotalConfigScreen.class.getDeclaredMethod("updatePreview");
        updatePreview.setAccessible(true);
        input.setText("{gr}+{ga}*0.8|{re}");
        updatePreview.invoke(screen);
        require(save.enabled && getField(screen, "preview").toString().endsWith("9.8+7"), "weighted GUI preview");
        pass("configuration screen shows weighted preview");
        input.setText("{gr}+|{re}");
        updatePreview.invoke(screen);
        require(!save.enabled, "invalid formula save button");
        pass("configuration screen disables invalid save");
        screen.actionPerformed(new net.minecraft.client.gui.GuiButton(2, 0, 0, "Default"));
        require(save.enabled && input.getText().equals(CropInfoConfig.DEFAULT_FORMULA), "default preset");
        screen.actionPerformed(new net.minecraft.client.gui.GuiButton(3, 0, 0, "Sum"));
        require(save.enabled && input.getText().equals(CropInfoConfig.SUM_FORMULA), "sum preset");
        require(getField(screen, "preview").toString().endsWith("18"), "sum preset preview");
        pass("configuration screen presets and preview");

        Path directory = Files.createTempDirectory("crop-info-config-check-");
        Path configPath = directory.resolve("gtnhcropinfo.cfg");
        Field minecraftHome = cpw.mods.fml.relauncher.FMLInjectionData.class.getDeclaredField("minecraftHome");
        minecraftHome.setAccessible(true);
        minecraftHome.set(null, directory.toFile());
        Crops previous = Crops.instance;
        try {
            CropInfoConfig.initialize(configPath.toFile());
            require(CropInfoConfig.getFormula().equals(CropInfoConfig.DEFAULT_FORMULA), "default formula");
            require(CropInfoConfig.formatTotal(5, 6, 7).equals("11+7"), "default output");
            pass("default configuration and output");

            String weighted = "{gr}+{ga}*0.8|{re}";
            CropInfoConfig.saveFormula(weighted);
            CropInfoConfig.initialize(configPath.toFile());
            require(CropInfoConfig.getFormula().equals(weighted), "persisted formula");
            require(CropInfoConfig.formatTotal(5, 6, 7).equals("9.8+7"), "persisted output");
            pass("save and reload formula");

            try {
                CropInfoConfig.saveFormula("{gr}+|{re}");
                throw new AssertionError("invalid configuration accepted");
            } catch (IllegalArgumentException expected) {
                require(CropInfoConfig.getFormula().equals(weighted), "invalid save changed active formula");
                CropInfoConfig.initialize(configPath.toFile());
                require(CropInfoConfig.getFormula().equals(weighted), "invalid save changed saved formula");
                pass("invalid save preserves active and saved formula");
            }

            CropInfoConfig.saveFormula("1/({gr}-1)|{re}");
            require(CropInfoConfig.formatTotal(5, 6, 7).equals("0.25+7"), "division on nonzero input");
            require(CropInfoConfig.formatTotal(1, 6, 7).equals("7+7"), "division by zero fallback");
            pass("per-crop division by zero uses default");

            String text = new String(Files.readAllBytes(configPath), StandardCharsets.UTF_8);
            text = text.replace("1/({gr}-1)|{re}", "{gr}+|{re}");
            Files.write(configPath, text.getBytes(StandardCharsets.UTF_8));
            CropInfoConfig.initialize(configPath.toFile());
            require(CropInfoConfig.getFormula().equals("{gr}+|{re}"), "invalid file retained for editing");
            require(CropInfoConfig.formatTotal(5, 6, 7).equals("11+7"), "invalid file fallback");
            pass("invalid external configuration falls back and stays editable");

            CropInfoConfig.saveFormula(weighted);
            Crops.instance = new CheckCrops();
            ItemCropSeed item = allocate(ItemCropSeed.class);
            Field delegate = Item.class.getField("delegate");
            delegate.setAccessible(true);
            delegate.set(item, new cpw.mods.fml.common.registry.RegistryDelegate.Delegate<Item>(item, Item.class));
            ItemStack seed = seed(item, 0);
            List<String> lines = new ArrayList<String>(Arrays.asList("Unknown Seeds"));
            SeedTooltipHandler handler = new SeedTooltipHandler();
            ItemTooltipEvent event = new ItemTooltipEvent(seed, null, lines, false);
            handler.onItemTooltip(event);
            require(lines.get(5).equals(gold("Tt 9.8+7")), "unknown seed configured total");
            handler.onItemTooltip(event);
            require(lines.size() == 6, "unknown seed total duplicated");
            pass("unknown seed weighted formula and repeat");

            CheckTile tile = new CheckTile();
            NBTTagCompound tag = seed.getTagCompound();
            List<String> worldTooltip = new ArrayList<String>();
            CropInfoProvider provider = new CropInfoProvider();
            provider.getWailaBody(null, worldTooltip, accessor(tile, tag), config());
            require(worldTooltip.get(1).contains("Total: 9.8+7"), "WAILA configured total");
            pass("WAILA uses the same weighted formula");

            ItemStack scanned = seed(item, 4);
            List<String> scannedLines = new ArrayList<String>(Arrays.asList("Known Seeds", "\u00a73Re \u00a777", "Other"));
            ItemTooltipEvent scannedEvent = new ItemTooltipEvent(scanned, null, scannedLines, false);
            handler.onItemTooltip(scannedEvent);
            require(scannedLines.get(2).equals("\u00a77Tt 9.8+7\u00a7r"), "scanned weighted total");
            require(scannedLines.get(3).equals("Other"), "scanned total location");
            pass("scanned seed uses the same weighted formula");

            CropInfoConfig.saveFormula(CropInfoConfig.SUM_FORMULA);
            handler.onItemTooltip(event);
            handler.onItemTooltip(scannedEvent);
            require(lines.get(5).equals(gold("Tt 18")) && lines.size() == 6, "unknown seed formula refresh");
            require(scannedLines.get(2).equals("\u00a77Tt 18\u00a7r") && scannedLines.size() == 4, "scanned seed formula refresh");
            worldTooltip.clear();
            provider.getWailaBody(null, worldTooltip, accessor(tile, tag), config());
            require(worldTooltip.get(1).contains("Total: 18"), "WAILA formula refresh");
            pass("new settings apply immediately without duplicate totals");

            NBTTagCompound weedTag = seed(item, 4).getTagCompound();
            weedTag.setString("name", "weed");
            ItemStack weed = new ItemStack(item);
            weed.setTagCompound(weedTag);
            List<String> weedLines = new ArrayList<String>(Arrays.asList("Weed", gold("Tt 9.8+7"), "Other"));
            handler.onItemTooltip(new ItemTooltipEvent(weed, null, weedLines, false));
            require(weedLines.equals(Arrays.asList("Weed", "Other")), "formatted weed total removed");
            pass("weed suppresses fractional and split total");
        } finally {
            Crops.instance = previous;
            Files.deleteIfExists(configPath);
            Files.deleteIfExists(directory);
        }
        System.out.println("PASS " + cases + " formula and configuration checks");
    }

    private static ItemStack seed(ItemCropSeed item, int scan) {
        ItemStack stack = new ItemStack(item);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("owner", "test");
        tag.setString("name", "brown");
        tag.setByte("scan", (byte) scan);
        tag.setByte("scanLevel", (byte) scan);
        tag.setByte("growth", (byte) 5);
        tag.setByte("gain", (byte) 6);
        tag.setByte("resistance", (byte) 7);
        stack.setTagCompound(tag);
        return stack;
    }

    private static IWailaDataAccessor accessor(TileEntity tile, NBTTagCompound tag) throws Exception {
        Method method = CropInfoChecks.class.getDeclaredMethod("accessor", TileEntity.class, NBTTagCompound.class);
        method.setAccessible(true);
        return (IWailaDataAccessor) method.invoke(null, tile, tag);
    }

    private static IWailaConfigHandler config() throws Exception {
        Method method = CropInfoChecks.class.getDeclaredMethod("config", String[].class);
        method.setAccessible(true);
        return (IWailaConfigHandler) method.invoke(null, (Object) new String[0]);
    }

    private static <T> T allocate(Class<T> type) throws Exception {
        Field field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        field.setAccessible(true);
        return type.cast(((sun.misc.Unsafe) field.get(null)).allocateInstance(type));
    }

    private static void setField(Object instance, String name, Object value) throws Exception {
        Field field = instance.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(instance, value);
    }

    private static Object getField(Object instance, String name) throws Exception {
        Field field = instance.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(instance);
    }

    private static class FakeField extends net.minecraft.client.gui.GuiTextField {
        private String text = "";

        FakeField() {
            super(null, 0, 0, 280, 20);
        }

        @Override
        public void setText(String value) {
            text = value;
        }

        @Override
        public String getText() {
            return text;
        }
    }

    private static void check(String expression, int growth, int gain, int resistance, String expected) {
        require(TotalExpression.format(expression, growth, gain, resistance).equals(expected), "formula " + expression);
        pass("formula " + expression);
    }

    private static String gold(String text) {
        return "\u00a76" + text + "\u00a7r";
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void pass(String message) {
        cases++;
        System.out.println("PASS " + message);
    }
}
