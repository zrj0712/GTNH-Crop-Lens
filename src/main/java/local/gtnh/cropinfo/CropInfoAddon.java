package local.gtnh.cropinfo;

import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(
        modid = "gtnhcropinfo",
        name = "GTNH Crop Lens",
        version = "GRADLETOKEN_VERSION",
        guiFactory = "local.gtnh.cropinfo.CropInfoGuiFactory",
        dependencies = "required-after:Waila;required-after:IC2;required-after:wailaplugins@[0.6.0]",
        acceptedMinecraftVersions = "[1.7.10]",
        acceptableRemoteVersions = "*")
public class CropInfoAddon {

    @EventHandler
    public void preInitialize(FMLPreInitializationEvent event) {
        if (event.getSide().isClient()) {
            CropInfoConfig.initialize(event.getSuggestedConfigurationFile());
        }
    }

    @EventHandler
    public void initialize(FMLInitializationEvent event) {
        if (event.getSide().isClient()) {
            FMLInterModComms.sendMessage("Waila", "register", "local.gtnh.cropinfo.CropInfoProvider.register");
            MinecraftForge.EVENT_BUS.register(new SeedTooltipHandler());
            FMLCommonHandler.instance().bus().register(new ConfigKeyHandler());
        }
    }
}
