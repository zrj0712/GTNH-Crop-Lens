package local.gtnh.cropinfo;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.gtnewhorizon.cropsnh.api.ICropCard;
import com.gtnewhorizon.cropsnh.api.ICropStickTile;
import com.gtnewhorizon.cropsnh.api.ISeedData;
import com.gtnewhorizon.cropsnh.api.ISeedStats;
import com.gtnewhorizon.cropsnh.crops.CropMigrator;
import com.gtnewhorizon.cropsnh.crops.CropWeed;
import com.gtnewhorizon.cropsnh.farming.registries.CropRegistry;
import com.gtnewhorizon.cropsnh.items.ItemGenericSeed;

/**
 * A read-only view of a real Crops NH seed. Never construct SeedData from incomplete NBT: Crops NH would substitute a
 * carrot and default missing attributes to 1.
 */
final class CropDetails {

    private final ICropCard crop;
    final int growth;
    final int gain;
    final int resistance;
    final boolean analyzed;

    private CropDetails(ICropCard crop, NBTTagCompound tag) {
        this.crop = crop;
        growth = tag.getByte("gr");
        gain = tag.getByte("ga");
        resistance = tag.getByte("re");
        analyzed = tag.getBoolean("scan");
    }

    static CropDetails fromStack(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof ItemGenericSeed)) {
            return null;
        }
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null || !tag.hasKey("crop", 8)) {
            return null;
        }
        return read(CropRegistry.instance.get(tag.getString("crop")), tag);
    }

    static CropDetails fromSticks(ICropStickTile sticks, NBTTagCompound tag) {
        if (tag == null || sticks.isCrossCrop()
                || !sticks.hasCrop()
                || sticks.hasWeed()
                || tag.getBoolean("crossCrop")
                || !tag.hasKey("crop", 10)) {
            return null;
        }
        ISeedData live = sticks.getSeed();
        NBTTagCompound seed = tag.getCompoundTag("crop");
        if (live == null || !live.getCrop().getId().equals(seed.getString("crop"))) {
            return null;
        }
        // A plant on incompatible soil wraps the recoverable seed in a separate compound.
        if (live.getCrop() instanceof CropMigrator) {
            if (!(sticks.getAdditionalCropData() instanceof CropMigrator.AdditionalData) || !tag.hasKey("extra", 10)) {
                return null;
            }
            live = ((CropMigrator.AdditionalData) sticks.getAdditionalCropData()).seed;
            seed = tag.getCompoundTag("extra");
        }
        CropDetails details = read(live.getCrop(), seed);
        if (details == null || details.isWeed()) {
            return null;
        }
        // A stale Waila reply can still point to the same coordinates and the same species after replanting.
        ISeedStats current = live.getStats();
        if (current == null || details.growth != current.getGrowth()
                || details.gain != current.getGain()
                || details.resistance != current.getResistance()) {
            return null;
        }
        return details;
    }

    private static CropDetails read(ICropCard crop, NBTTagCompound tag) {
        if (crop == null || crop instanceof CropMigrator
                || !crop.getId().equals(tag.getString("crop"))
                || !tag.hasKey("scan", 1)
                || !validStat(tag, "gr")
                || !validStat(tag, "ga")
                || !validStat(tag, "re")) {
            return null;
        }
        return new CropDetails(crop, tag);
    }

    private static boolean validStat(NBTTagCompound tag, String key) {
        return tag.hasKey(key, 1) && tag.getByte(key) >= 1 && tag.getByte(key) <= 31;
    }

    boolean isWeed() {
        return crop instanceof CropWeed;
    }

    String name() {
        return StatCollector.translateToLocal(crop.getUnlocalizedName());
    }

    String tier() {
        return " (" + StatCollector.translateToLocalFormatted("gtnhcropinfo.tier", crop.getTier()) + ")";
    }

    String total() {
        return CropInfoConfig.formatTotal(growth, gain, resistance);
    }

    static String gold(String text) {
        return EnumChatFormatting.GOLD + EnumChatFormatting.getTextWithoutFormattingCodes(text)
                + EnumChatFormatting.RESET;
    }

    static String scanHint() {
        return StatCollector.translateToLocal("cropsnh_tooltip.genericSeed.scanToViewStats");
    }
}
