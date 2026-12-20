package local.gtnh.cropinfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

import org.lwjgl.input.Keyboard;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ConfigKeyHandler {

    private final KeyBinding openConfig = new KeyBinding(
            "key.gtnhcropinfo.config",
            Keyboard.KEY_F9,
            "key.categories.gtnhcropinfo");

    public ConfigKeyHandler() {
        ClientRegistry.registerKeyBinding(openConfig);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !openConfig.isPressed()) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.theWorld != null && minecraft.currentScreen == null) {
            minecraft.displayGuiScreen(new TotalConfigScreen(null));
        }
    }
}
