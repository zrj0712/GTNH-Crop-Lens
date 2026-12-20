package local.gtnh.cropinfo;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ic2.api.crops.CropCard;
import ic2.api.crops.Crops;
import ic2.core.crop.CropWeed;
import ic2.core.item.ItemCropSeed;

public class SeedTooltipHandler {

    private static final String TOTAL_ROW = "Tt\\s*-?\\d+(?:\\.\\d+)?(?:\\+-?\\d+(?:\\.\\d+)?)*";

    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.itemStack;
        if (stack == null || !(stack.getItem() instanceof ItemCropSeed)) {
            return;
        }

        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null || Crops.instance == null) {
            return;
        }
        CropCard crop = Crops.instance.getCropCard(stack);
        if (crop == null) {
            return;
        }

        int scan = tag.hasKey("scan", 99) ? tag.getByte("scan") : -1;
        if (scan == 0) {
            String name = EnumChatFormatting.GOLD + StatCollector.translateToLocal(crop.displayName())
                    + EnumChatFormatting.RESET;
            if (!event.toolTip.contains(name)) {
                event.toolTip.add(Math.min(1, event.toolTip.size()), name);
            }
        }

        if (crop instanceof CropWeed) {
            event.toolTip.removeIf(line -> {
                String plain = EnumChatFormatting.getTextWithoutFormattingCodes(line);
                return plain.matches("(Gr|Ga|Re)\\s*-?\\d+(?:  Total: .*)?")
                        || plain.matches(TOTAL_ROW + "(?:  Total: .*)?")
                        || plain.startsWith("GGR ");
            });
            return;
        }

        if (scan >= 0 && tag.hasKey("growth", 99) && tag.hasKey("gain", 99) && tag.hasKey("resistance", 99)) {
            int growth = tag.getByte("growth");
            int gain = tag.getByte("gain");
            int resistance = tag.getByte("resistance");
            String total = "Tt " + CropInfoConfig.formatTotal(growth, gain, resistance);
            if (scan < 4) {
                addDisclosedLine(event.toolTip, "Gr " + growth);
                addDisclosedLine(event.toolTip, "Ga " + gain);
                addDisclosedLine(event.toolTip, "Re " + resistance);
                addDisclosedTotal(event.toolTip, total);
            } else {
                String totalLine = EnumChatFormatting.GRAY + total + EnumChatFormatting.RESET;
                int insertionIndex = event.toolTip.size();
                for (int index = 0; index < event.toolTip.size(); index++) {
                    String plain = EnumChatFormatting.getTextWithoutFormattingCodes(event.toolTip.get(index));
                    if (plain.matches(TOTAL_ROW)) {
                        event.toolTip.set(index, totalLine);
                        return;
                    }
                    if (plain.matches("Re\\s*" + resistance)) {
                        insertionIndex = index + 1;
                    }
                }
                event.toolTip.add(insertionIndex, totalLine);
            }
        }
    }

    private static void addDisclosedTotal(List<String> tooltip, String total) {
        String disclosed = EnumChatFormatting.GOLD + total + EnumChatFormatting.RESET;
        for (int index = 0; index < tooltip.size(); index++) {
            String plain = EnumChatFormatting.getTextWithoutFormattingCodes(tooltip.get(index));
            if (plain.matches(TOTAL_ROW)) {
                tooltip.set(index, disclosed);
                return;
            }
        }
        tooltip.add(disclosed);
    }

    private static void addDisclosedLine(List<String> tooltip, String text) {
        String disclosed = EnumChatFormatting.GOLD + text + EnumChatFormatting.RESET;
        if (!tooltip.contains(disclosed)) {
            tooltip.add(disclosed);
        }
    }
}
