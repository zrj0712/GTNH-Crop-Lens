package local.gtnh.cropinfo;

import java.util.List;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public final class SeedTooltipHandler {

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onItemTooltip(ItemTooltipEvent event) {
        CropDetails seed = CropDetails.fromStack(event.itemStack);
        if (seed == null) {
            return;
        }
        List<String> lines = event.toolTip;
        if (seed.isWeed()) {
            lines.remove(stat("growth", seed.growth));
            lines.remove(stat("gain", seed.gain));
            lines.remove(stat("resistance", seed.resistance));
            return;
        }
        String total = StatCollector.translateToLocalFormatted("gtnhcropinfo.seedTotal", seed.total());
        if (seed.analyzed) {
            String row = EnumChatFormatting.GRAY + total + EnumChatFormatting.RESET;
            if (!lines.contains(row)) {
                int resistance = lines.indexOf(stat("resistance", seed.resistance));
                lines.add(resistance < 0 ? lines.size() : resistance + 1, row);
            }
        } else {
            lines.remove(CropDetails.scanHint());
            int index = Math.min(1, lines.size());
            for (String text : new String[] { seed.name() + seed.tier(), stat("growth", seed.growth),
                    stat("gain", seed.gain), stat("resistance", seed.resistance), total }) {
                String row = CropDetails.gold(text);
                if (!lines.contains(row)) {
                    lines.add(index, row);
                }
                index++;
            }
        }
    }

    private static String stat(String name, int value) {
        return StatCollector.translateToLocalFormatted("cropsnh_tooltip.genericSeed." + name, Integer.toString(value));
    }
}
