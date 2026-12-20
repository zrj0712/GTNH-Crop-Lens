package local.gtnh.cropinfo;

import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.gtnewhorizon.cropsnh.api.ICropStickTile;
import com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks;

import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.IWailaRegistrar;

public final class CropInfoProvider implements IWailaDataProvider {

    private static final String NAME = "gtnhcropinfo.cropName";
    private static final String STATS = "gtnhcropinfo.cropStats";

    public static void register(IWailaRegistrar registrar) {
        registrar.addConfig("GTNH Crop Lens", NAME, true);
        registrar.addConfig("GTNH Crop Lens", STATS, true);
        CropInfoProvider provider = new CropInfoProvider();
        registrar.registerHeadProvider(provider, TileEntityCropSticks.class);
        // Use the same registration target as Crops NH, after its native provider.
        registrar.registerBodyProvider(provider, TileEntityCropSticks.class);
    }

    private static CropDetails read(IWailaDataAccessor accessor) {
        TileEntity tile = accessor.getTileEntity();
        return tile instanceof ICropStickTile ? CropDetails.fromSticks((ICropStickTile) tile, accessor.getNBTData())
                : null;
    }

    @Override
    public List<String> getWailaHead(ItemStack stack, List<String> lines, IWailaDataAccessor accessor,
            IWailaConfigHandler config) {
        if (!config.getConfig(NAME, true)) {
            return lines;
        }
        CropDetails details = read(accessor);
        if (details == null) {
            return lines;
        }
        String name = details.name();
        String tier = details.tier();
        if (details.analyzed && !lines.isEmpty() && lines.get(0).contains(name)) {
            if (!lines.get(0).endsWith(tier)) {
                lines.set(0, lines.get(0) + tier);
            }
        } else {
            String row = details.analyzed ? name + tier : CropDetails.gold(name + tier);
            if (!lines.contains(row)) {
                lines.add(row);
            }
        }
        return lines;
    }

    @Override
    public List<String> getWailaBody(ItemStack stack, List<String> lines, IWailaDataAccessor accessor,
            IWailaConfigHandler config) {
        if (!config.getConfig(STATS, true)) {
            return lines;
        }
        CropDetails details = read(accessor);
        if (details == null) {
            return lines;
        }
        String nativeStats = StatCollector.translateToLocalFormatted(
                "cropsnh_tooltip.plantLens.stats",
                details.growth,
                details.gain,
                details.resistance);
        String row = nativeStats + "  "
                + StatCollector.translateToLocalFormatted("gtnhcropinfo.total", details.total());
        int index = lines.indexOf(nativeStats);
        if (index >= 0) {
            lines.set(index, row);
        } else if (!details.analyzed) {
            String gold = CropDetails.gold(row);
            int hint = lines.indexOf(CropDetails.scanHint());
            if (hint >= 0) {
                lines.set(hint, gold);
            } else if (!lines.contains(gold)) {
                lines.add(gold);
            }
        }
        return lines;
    }

    @Override
    public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
        return null;
    }

    @Override
    public List<String> getWailaTail(ItemStack stack, List<String> lines, IWailaDataAccessor accessor,
            IWailaConfigHandler config) {
        return lines;
    }

    @Override
    public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x,
            int y, int z) {
        return tag;
    }
}
