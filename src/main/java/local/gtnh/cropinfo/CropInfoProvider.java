package local.gtnh.cropinfo;

import static mcp.mobius.waila.api.SpecialChars.GOLD;
import static mcp.mobius.waila.api.SpecialChars.RESET;

import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ic2.api.crops.CropCard;
import ic2.api.crops.ICropTile;
import ic2.core.crop.CropWeed;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.IWailaRegistrar;

@SideOnly(Side.CLIENT)
public class CropInfoProvider implements IWailaDataProvider {

    private static final String STATS_PREFIX = "Stats -- Growth: ";

    public static void register(IWailaRegistrar registrar) {
        registrar.registerBodyProvider(new CropInfoProvider(), ICropTile.class);
    }

    @Override
    public List<String> getWailaBody(ItemStack stack, List<String> tooltip, IWailaDataAccessor accessor,
            IWailaConfigHandler config) {
        TileEntity tile = accessor.getTileEntity();
        if (!(tile instanceof ICropTile) || !config.getConfig("IC2Crops", true)) {
            return tooltip;
        }

        CropCard crop = ((ICropTile) tile).getCrop();
        NBTTagCompound tag = accessor.getNBTData();
        if (crop == null || tag == null) {
            return tooltip;
        }

        int scanLevel = tag.getByte("scanLevel");
        if (config.getConfig("IC2Crops:cropName", true)) {
            String originalName = String.format("%s (Tier %d)", crop.name(), crop.tier());
            String name = String
                    .format("%s (Tier %d)", StatCollector.translateToLocal(crop.displayName()), crop.tier());
            for (int index = 0; index < tooltip.size(); index++) {
                String line = tooltip.get(index);
                if (EnumChatFormatting.getTextWithoutFormattingCodes(line).startsWith(originalName)) {
                    int nameIndex = line.indexOf(originalName);
                    if (nameIndex >= 0) {
                        tooltip.set(
                                index,
                                line.substring(0, nameIndex) + name
                                        + line.substring(nameIndex + originalName.length()));
                    }
                }
            }
            if (scanLevel <= 0) {
                addDisclosedLine(tooltip, name);
            }
        }

        if (crop instanceof CropWeed) {
            tooltip.removeIf(line -> line.contains(STATS_PREFIX));
            return tooltip;
        }

        if (config.getConfig("IC2Crops:cropStats", true) && tag.hasKey("growth", 99)
                && tag.hasKey("gain", 99)
                && tag.hasKey("resistance", 99)) {
            int growth = tag.getByte("growth");
            int gain = tag.getByte("gain");
            int resistance = tag.getByte("resistance");
            String total = "  Total: " + CropInfoConfig.formatTotal(growth, gain, resistance);
            if (scanLevel < 4) {
                String stats = STATS_PREFIX + growth + "  Gain: " + gain + "  Resistance: " + resistance + total;
                addDisclosedLine(tooltip, stats);
            } else {
                for (int index = 0; index < tooltip.size(); index++) {
                    String line = tooltip.get(index);
                    if (EnumChatFormatting.getTextWithoutFormattingCodes(line).startsWith(STATS_PREFIX)) {
                        int totalIndex = line.indexOf("  Total: ");
                        String nativeLine = totalIndex < 0 ? line : line.substring(0, totalIndex);
                        tooltip.set(index, nativeLine + total);
                        break;
                    }
                }
            }
        }
        return tooltip;
    }

    private static void addDisclosedLine(List<String> tooltip, String text) {
        String disclosed = GOLD + text + RESET;
        for (int index = 0; index < tooltip.size(); index++) {
            String plain = EnumChatFormatting.getTextWithoutFormattingCodes(tooltip.get(index));
            if (text.equals(plain) || text.startsWith(STATS_PREFIX) && plain.startsWith(STATS_PREFIX)) {
                tooltip.set(index, disclosed);
                return;
            }
        }
        tooltip.add(disclosed);
    }

    @Override
    public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
        return null;
    }

    @Override
    public List<String> getWailaHead(ItemStack stack, List<String> tooltip, IWailaDataAccessor accessor,
            IWailaConfigHandler config) {
        return tooltip;
    }

    @Override
    public List<String> getWailaTail(ItemStack stack, List<String> tooltip, IWailaDataAccessor accessor,
            IWailaConfigHandler config) {
        return tooltip;
    }

    @Override
    public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x,
            int y, int z) {
        return tag;
    }
}
