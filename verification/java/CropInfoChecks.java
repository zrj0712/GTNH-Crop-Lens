package local.gtnh.cropinfo;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

import ic2.api.crops.ICropTile;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaRegistrar;

public class CropInfoChecks {
    private static final CropInfoProvider PROVIDER = new CropInfoProvider();
    private static final String NAME = "Brown Mushrooms (Tier 1)";
    private static final String NATIVE_STATS = "Stats -- Growth: 9  Gain: 7  Resistance: 5";
    private static final String STATS = NATIVE_STATS + "  Total: 16+5";
    private static int cases;

    public static void main(String[] args) throws Exception {
        CheckTile tile = new CheckTile();
        require(body(tile, tag(0)).get(0).equals(disclosed(NAME)), "gold name without a label");
        passed("gold disclosure without a label");

        List<String> registered = new ArrayList<String>();
        IWailaRegistrar registrar = (IWailaRegistrar) Proxy.newProxyInstance(
                CropInfoChecks.class.getClassLoader(), new Class<?>[] { IWailaRegistrar.class },
                (proxy, method, values) -> {
                    require(method.getName().equals("registerBodyProvider"), "unexpected registration");
                    require(values[0] instanceof CropInfoProvider, "provider type");
                    require(values[1] == ICropTile.class, "crop target type");
                    registered.add(method.getName());
                    return null;
                });
        CropInfoProvider.register(registrar);
        require(registered.size() == 1, "registration count");
        passed("WAILA body registration");

        List<String> tooltip = body(tile, tag(0));
        require(tooltip.equals(Arrays.asList(disclosed(NAME), disclosed(STATS))), "unscanned crop text");
        passed("unscanned name and GGR");

        NBTTagCompound example = tag(0);
        example.setByte("growth", (byte) 5);
        example.setByte("gain", (byte) 6);
        example.setByte("resistance", (byte) 7);
        require(body(tile, example).get(1).equals(disclosed("Stats -- Growth: 5  Gain: 6  Resistance: 7  Total: 11+7")), "requested 5/6/7 display");
        passed("growth plus gain and separate resistance");

        for (int scan = 1; scan <= 3; scan++) {
            tooltip = body(tile, tag(scan));
            require(tooltip.equals(Arrays.asList(disclosed(STATS))), "partially scanned GGR");
            passed("scan level " + scan);
        }

        tooltip = new ArrayList<String>(Arrays.asList(NAME + "  Max Size", NATIVE_STATS));
        PROVIDER.getWailaBody(null, tooltip, accessor(tile, tag(4)), config());
        require(tooltip.equals(Arrays.asList(NAME + "  Max Size", STATS)), "fully scanned total");
        PROVIDER.getWailaBody(null, tooltip, accessor(tile, tag(4)), config());
        require(tooltip.equals(Arrays.asList(NAME + "  Max Size", STATS)), "fully scanned repeated total");
        passed("fully scanned original tooltip");

        tooltip = new ArrayList<String>(Arrays.asList(NAME, NATIVE_STATS));
        PROVIDER.getWailaBody(null, tooltip, accessor(tile, tag(0)), config());
        require(tooltip.equals(Arrays.asList(disclosed(NAME), disclosed(STATS))), "replacement patch disclosure labels");
        passed("existing unscanned tooltip deduplication");
        PROVIDER.getWailaBody(null, tooltip, accessor(tile, tag(0)), config());
        require(tooltip.equals(Arrays.asList(disclosed(NAME), disclosed(STATS))), "repeated disclosure labels");
        passed("repeated disclosure deduplication");

        for (String field : Arrays.asList("growth", "gain", "resistance")) {
            NBTTagCompound data = tag(0);
            data.removeTag(field);
            require(body(tile, data).equals(Arrays.asList(disclosed(NAME))), "missing field " + field);
            passed("pending field " + field);
        }

        NBTTagCompound data = tag(0);
        data.setString("growth", "9");
        require(body(tile, data).equals(Arrays.asList(disclosed(NAME))), "nonnumeric GGR");
        passed("nonnumeric field");

        data = new NBTTagCompound();
        data.setByte("statGrowth", (byte) 9);
        data.setByte("statGain", (byte) 7);
        data.setByte("statResistance", (byte) 5);
        require(body(tile, data).equals(Arrays.asList(disclosed(NAME))), "client-only NBT fallback");
        passed("client fallback waits for server aliases");

        data = tag(0);
        data.setByte("growth", (byte) 0);
        data.setByte("gain", (byte) 0);
        data.setByte("resistance", (byte) 0);
        require(body(tile, data).get(1).equals(disclosed("Stats -- Growth: 0  Gain: 0  Resistance: 0  Total: 0+0")), "real zeros");
        passed("legitimate zero attributes");

        data = tag(0);
        data.setByte("growth", (byte) 24);
        require(body(tile, data).get(1).equals(disclosed("Stats -- Growth: 24  Gain: 7  Resistance: 5  Total: 31+5")), "entire disclosed line stays gold");
        passed("growth 24 disclosed line is entirely gold");

        tooltip = new ArrayList<String>(Arrays.asList(NAME, "Stats -- Growth: \u00a7c24\u00a7r  Gain: 7  Resistance: 5"));
        PROVIDER.getWailaBody(null, tooltip, accessor(tile, data), config());
        require(tooltip.equals(Arrays.asList(disclosed(NAME), disclosed("Stats -- Growth: 24  Gain: 7  Resistance: 5  Total: 31+5"))), "existing colored row recolor");
        passed("existing red row recolored without duplication");
        String knownStats = "Stats -- Growth: \u00a7c24\u00a7r  Gain: 7  Resistance: 5";
        tooltip = new ArrayList<String>(Arrays.asList(NAME, knownStats));
        NBTTagCompound knownTag = tag(4);
        knownTag.setByte("growth", (byte) 24);
        PROVIDER.getWailaBody(null, tooltip, accessor(tile, knownTag), config());
        require(tooltip.equals(Arrays.asList(NAME, knownStats + "  Total: 31+5")), "known attributes retain native colors");
        passed("known attribute colors");

        data.setByte("growth", (byte) 23);
        require(body(tile, data).get(1).equals(disclosed("Stats -- Growth: 23  Gain: 7  Resistance: 5  Total: 30+5")), "normal threshold");
        passed("growth 23 color");

        NBTTagCompound maximum = tag(0);
        maximum.setByte("growth", (byte) 31);
        maximum.setByte("gain", (byte) 31);
        maximum.setByte("resistance", (byte) 31);
        require(body(tile, maximum).get(1).equals(disclosed("Stats -- Growth: 31  Gain: 31  Resistance: 31  Total: 62+31")), "maximum total");
        passed("maximum GGR sum");

        require(body(tile, tag(0), "IC2Crops:cropName").equals(Arrays.asList(disclosed(STATS))), "name switch");
        passed("name switch");
        require(body(tile, tag(0), "IC2Crops:cropStats").equals(Arrays.asList(disclosed(NAME))), "stats switch");
        passed("stats switch");
        require(body(tile, tag(0), "IC2Crops").isEmpty(), "master switch");
        passed("master switch");

        CheckTile empty = new CheckTile();
        empty.crop = null;
        require(body(empty, tag(0)).isEmpty(), "empty crop");
        passed("empty and cross crop sticks");
        require(body(new TileEntity(), tag(0)).isEmpty(), "other tile");
        passed("noncrop target");
        require(body(tile, null).isEmpty(), "null NBT");
        passed("absent NBT");

        CheckTile weed = new CheckTile();
        weed.crop = CheckCard.createWeed();
        String warning = "\u00a7cWEED - [420 blaze it]\u00a7r";
        tooltip = new ArrayList<String>(Arrays.asList(warning));
        PROVIDER.getWailaBody(null, tooltip, accessor(weed, tag(0)), config());
        require(tooltip.equals(Arrays.asList(warning, disclosed("ic2.crop.weed (Tier 0)"))), "weed warning");
        passed("existing weed warning");

        for (int scan = 0; scan <= 4; scan++) {
            tooltip = new ArrayList<String>(Arrays.asList(warning, STATS, disclosed(STATS)));
            PROVIDER.getWailaBody(null, tooltip, accessor(weed, tag(scan)), config());
            require(tooltip.stream().noneMatch(line -> line.contains("Stats -- Growth: ")), "weed stats at scan " + scan);
            require(tooltip.contains(warning), "weed warning retained");
            passed("weed GGR suppression at scan " + scan);
        }

        CheckTile tierZeroCrop = new CheckTile();
        tierZeroCrop.crop = CheckCard.create("Other tier zero crop", 0);
        require(body(tierZeroCrop, tag(0)).contains(disclosed(STATS)), "unrelated tier zero crop");
        passed("weed identification uses the actual crop type");

        tooltip = new ArrayList<String>();
        require(PROVIDER.getWailaHead(null, tooltip, accessor(tile, tag(0)), config()) == tooltip, "head contract");
        require(PROVIDER.getWailaTail(null, tooltip, accessor(tile, tag(0)), config()) == tooltip, "tail contract");
        require(PROVIDER.getWailaStack(accessor(tile, tag(0)), config()) == null, "stack contract");
        data = tag(0);
        require(PROVIDER.getNBTData(null, tile, data, null, 0, 0, 0) == data, "NBT contract");
        passed("provider pass-through contracts");

        System.out.println("PASS " + cases + " behavior checks on the real Minecraft/WAILA/IC2 API classpath");
    }

    private static String disclosed(String text) {
        return "\u00a76" + text + "\u00a7r";
    }

    private static List<String> body(TileEntity tile, NBTTagCompound data, String... disabled) {
        List<String> tooltip = new ArrayList<String>();
        return PROVIDER.getWailaBody(null, tooltip, accessor(tile, data), config(disabled));
    }

    private static NBTTagCompound tag(int scan) {
        NBTTagCompound data = new NBTTagCompound();
        data.setByte("scanLevel", (byte) scan);
        data.setByte("growth", (byte) 9);
        data.setByte("gain", (byte) 7);
        data.setByte("resistance", (byte) 5);
        return data;
    }

    private static IWailaDataAccessor accessor(TileEntity tile, NBTTagCompound data) {
        return (IWailaDataAccessor) Proxy.newProxyInstance(
                CropInfoChecks.class.getClassLoader(), new Class<?>[] { IWailaDataAccessor.class },
                (proxy, method, args) -> {
                    if (method.getName().equals("getTileEntity")) {
                        return tile;
                    }
                    if (method.getName().equals("getNBTData")) {
                        return data;
                    }
                    throw new AssertionError("unexpected accessor call " + method.getName());
                });
    }

    private static IWailaConfigHandler config(String... disabled) {
        Set<String> disabledKeys = new HashSet<String>(Arrays.asList(disabled));
        return (IWailaConfigHandler) Proxy.newProxyInstance(
                CropInfoChecks.class.getClassLoader(), new Class<?>[] { IWailaConfigHandler.class },
                (proxy, method, args) -> {
                    require(method.getName().equals("getConfig"), "unexpected config call");
                    return !disabledKeys.contains(args[0]);
                });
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
