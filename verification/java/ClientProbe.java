package cropinfotest;

import java.io.PrintWriter;
import java.util.*;
import com.mojang.authlib.GameProfile;
import com.slprime.chromatictooltips.TooltipHandler;
import com.slprime.chromatictooltips.api.TooltipTarget;
import com.slprime.chromatictooltips.enricher.ItemInfoEnricher;
import net.minecraft.block.Block;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.Language;
import net.minecraft.client.resources.LanguageManager;
import net.minecraft.client.multiplayer.ChunkProviderClient;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.entity.Entity;
import net.minecraft.profiler.Profiler;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.*;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.SaveHandlerMP;
import mcp.mobius.waila.overlay.OverlayRenderer;
import mcp.mobius.waila.overlay.Tooltip;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import com.gtnewhorizon.cropsnh.api.*;
import com.gtnewhorizon.cropsnh.crops.CropMigrator;
import com.gtnewhorizon.cropsnh.farming.*;
import com.gtnewhorizon.cropsnh.init.CropsNHBlocks;
import com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.impl.*;
import mcp.mobius.waila.cbcore.Layout;
import local.gtnh.cropinfo.*;

@Mod(modid="cropinfotest", name="Isolated crop checks", version="1", dependencies="required-after:gtnhcropinfo")
public class ClientProbe {
    private boolean done;
    private int pass, fail;
    private PrintWriter log;
    private PreviewWorld world;
    private EntityOtherPlayerMP player;
    private static class PreviewWorld extends World {
        TileEntity tile;
        PreviewWorld() {
            super(new SaveHandlerMP(),"Preview",new WorldProviderSurface(),
                  new WorldSettings(2L,WorldSettings.GameType.SURVIVAL,false,false,WorldType.FLAT),new Profiler());
            isRemote=true;
            mapStorage=new MapStorage(null);
            finishSetup();
        }
        protected IChunkProvider createChunkProvider(){return new ChunkProviderClient(this);}
        protected int func_152379_p(){return 1;}
        public Entity getEntityByID(int id){return null;}
        public TileEntity getTileEntity(int x,int y,int z){return x==0 && y==0 && z==0?tile:null;}
        public Block getBlock(int x,int y,int z){return x==0 && y==0 && z==0?CropsNHBlocks.blockCropSticks:net.minecraft.init.Blocks.air;}
    }
    private void capture(String name) {
        Minecraft mc=Minecraft.getMinecraft();
        ScreenShotHelper.saveScreenshot(mc.mcDataDir,name+".png",mc.displayWidth,mc.displayHeight,mc.getFramebuffer());
    }
    @Mod.EventHandler
    public void ready(FMLLoadCompleteEvent event) {
        if (Boolean.getBoolean("cropinfo.test")) FMLCommonHandler.instance().bus().register(this);
    }
    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) throws Exception {
        if (done || event.phase != TickEvent.Phase.END) return;
        done = true;
        log = new PrintWriter("probe.log","UTF-8");
        try {
            check("Chinese language", "油菜".equals(StatCollector.translateToLocal(CropsNHCrops.Canola.getUnlocalizedName())));
            check("Waila options", ConfigHandler.instance().getConfigKeys("GTNH Crop Lens").size()==2);
            boolean found = false;
            for (KeyBinding key : Minecraft.getMinecraft().gameSettings.keyBindings) {
                if (key.getKeyDescription().equals("key.gtnhcropinfo.config")) {
                    log.println("Config key: "+key.getKeyCode());
                    found = key.getKeyCode()==67;
                }
            }
            check("config key registered",found);
            Minecraft mc=Minecraft.getMinecraft();
            mc.getFramebuffer().bindFramebuffer(true);
            mc.entityRenderer.setupOverlayRendering();
            ScaledResolution size=new ScaledResolution(mc,mc.displayWidth,mc.displayHeight);
            TotalConfigScreen screen = new TotalConfigScreen(null);
            screen.setWorldAndResolution(mc,size.getScaledWidth(),size.getScaledHeight());
            screen.drawScreen(1,1,0);
            capture("formula");
            screen.onGuiClosed();
            check("GUI initialized and rendered",true);
            if(mc.playerController==null) mc.playerController=new PlayerControllerMP(mc,null);
            world=new PreviewWorld();
            player=new EntityOtherPlayerMP(world,new GameProfile(UUID.randomUUID(),"CropInfoTest"));
            CropInfoConfig.saveFormula(CropInfoConfig.DEFAULT_FORMULA);
            for (boolean scanned : new boolean[]{false,true}) {
                try { seed(scanned); } catch(Throwable ex) { error(ex); }
                try { sticks(scanned); } catch(Throwable ex) { error(ex); }
            }
            CropInfoConfig.saveFormula("{gr}+{ga}*0.8|{re}");
            check("weighted seed",show(seedData(false).getStack()).contains("- 总值：9.8+7"));
            check("weighted stick",hud(tile(false,false),null).contains("总值：9.8+7"));
            CropInfoConfig.initialize(new java.io.File(mc.mcDataDir,"config/gtnhcropinfo.cfg"));
            check("persistence","9.8+7".equals(CropInfoConfig.formatTotal(5,6,7)));
            CropInfoConfig.saveFormula("{ga}/({gr}-1)");
            check("zero divisor fallback","7+7".equals(CropInfoConfig.formatTotal(1,6,7)));
            CropInfoConfig.saveFormula(CropInfoConfig.DEFAULT_FORMULA);
            ItemStack max=new SeedData(CropsNHCrops.Canola,new SeedStats((byte)31,(byte)31,(byte)31,false)).getStack();
            check("max seed",show(max).contains("- 总值：62+31"));
            ItemStack invalid=seedData(false).getStack();
            invalid.getTagCompound().setString("crop","cropsnh:nonexistent");
            check("unknown id",!show(invalid).contains("- 总值："));
            ItemStack weedSeed=new SeedData(CropsNHCrops.Weed,SeedStats.DEFAULT_ANALYZED).getStack();
            String weedLines=show(weedSeed);
            check("weed seed",!weedLines.contains("抗性：") && !weedLines.contains("- 总值："));
            check("weed",!hud(plant(new SeedData(CropsNHCrops.Weed,SeedStats.DEFAULT_ANALYZED)),null).contains("总值："));
            check("empty",!hud(new TileEntityCropSticks(),null).contains("总值："));
            TileEntityCropSticks cross=new TileEntityCropSticks();
            cross.setCrossCrop(true);
            check("cross",!hud(cross,null).contains("总值："));
            TileEntityCropSticks live=tile(false,false);
            NBTTagCompound tag=reply(live);
            tag.getCompoundTag("crop").setByte("ga",(byte)20);
            check("stale same crop",!hud(live,tag).contains("总值："));
            tag.setInteger("WailaX",9);
            check("different target",hud(live,tag).contains("总值：11+7"));
            tag=reply(live);
            tag.getCompoundTag("crop").removeTag("re");
            check("incomplete response",!hud(live,tag).contains("总值："));
            TileEntityCropSticks migrated=tile(false,true);
            tag=reply(migrated);
            tag.removeTag("extra");
            check("missing migration payload",!hud(migrated,tag).contains("总值："));
            live.setGrowthProgress(900);
            check("fully grown",hud(live,null).contains("总值：11+7"));
            ConfigHandler.instance().forcedConfigs.put("gtnhcropinfo.cropName",false);
            String noName=hud(live,null);
            check("hide name only",!noName.contains("油菜") && noName.contains("总值：11+7"));
            ConfigHandler.instance().forcedConfigs.put("gtnhcropinfo.cropName",true);
            ConfigHandler.instance().forcedConfigs.put("gtnhcropinfo.cropStats",false);
            String noStats=hud(live,null);
            check("hide stats only",noStats.contains("油菜") && !noStats.contains("总值："));
            ConfigHandler.instance().forcedConfigs.remove("gtnhcropinfo.cropName");
            ConfigHandler.instance().forcedConfigs.remove("gtnhcropinfo.cropStats");
            previews(mc,size,false);
            LanguageManager manager=mc.getLanguageManager();
            Language original=manager.getCurrentLanguage();
            try {
                for (Object lang : manager.getLanguages()) {
                    if ("en_US".equals(((Language)lang).getLanguageCode())) {
                        manager.setCurrentLanguage((Language)lang);
                        break;
                    }
                }
                manager.onResourceManagerReload(mc.getResourceManager());
                check("English resources","Canola".equals(StatCollector.translateToLocal(CropsNHCrops.Canola.getUnlocalizedName())));
                previews(mc,size,true);
            } finally {
                manager.setCurrentLanguage(original);
                manager.onResourceManagerReload(mc.getResourceManager());
            }
        } catch(Throwable ex) { error(ex); }
        finally {
            log.println("PASS="+pass+" FAIL="+fail);
            log.close();
            Minecraft.getMinecraft().shutdown();
        }
    }
    private void previews(Minecraft mc,ScaledResolution size,boolean english) throws Exception {
            for (boolean scanned:new boolean[]{true,false}) {
                GuiScreen preview=new GuiScreen();
                preview.setWorldAndResolution(mc,size.getScaledWidth(),size.getScaledHeight());
                preview.drawDefaultBackground();
                hud(tile(scanned,false),null);
                java.lang.reflect.Method draw=OverlayRenderer.class.getDeclaredMethod("doRenderOverlay",Tooltip.class);
                draw.setAccessible(true);
                draw.invoke(null,overlay);
                ItemStack seed=seedData(scanned).getStack();
                String enriched=ItemInfoEnricher.getItemInformation(TooltipTarget.ofItem(seed)).toString();
                log.println("CHROMATIC "+enriched);
                String total=english?"- Tt 11+7":"- 总值：11+7";
                String stats=english?"§6Canola (Tier 4)§r, §6- Growth: 5§r, §6- Gain: 6§r, §6- Resistance: 7§r":
                    "§6油菜 (等级 4)§r, §6- 生长速度：5§r, §6- 产量：6§r, §6- 抗性：7§r";
                String prior=scanned?(english?"- Resistance: 7§r":"- 抗性：7§r"):stats;
                check("Chromatic Tooltips "+scanned,enriched.contains(prior+", "+(scanned?"§7":"§6")+total+"§r"));
                TooltipHandler.createTooltipContext(TooltipHandler.builder().target(seed).position(32,65).build(),null).drawAt(32,65);
                capture((scanned?"analyzed":"unknown")+(english?"-en":""));
            }
            check("HUD and seed tooltip rendered",true);
    }
    private void error(Throwable ex) { ex.printStackTrace(log); fail++; log.flush(); }
    private void check(String name,boolean condition) {
        if(condition) pass++; else fail++;
        log.println((condition?"PASS ":"FAIL ")+name); log.flush();
    }
    private SeedData seedData(boolean scanned) {
        return new SeedData(CropsNHCrops.Canola,new SeedStats((byte)5,(byte)6,(byte)7,scanned));
    }
    private String show(ItemStack stack) {
        String text=stack.getTooltip(player,false).toString();
        log.println("SEED "+text); log.flush(); return text;
    }
    private void seed(boolean scanned) {
        ItemStack stack=seedData(scanned).getStack();
        NBTTagCompound before=(NBTTagCompound)stack.getTagCompound().copy();
        String text=show(stack);
        check("seed NBT unchanged",before.equals(stack.getTagCompound()));
        check("seed total once",text.contains("- 总值：11+7") && text.indexOf("- 总值：")==text.lastIndexOf("- 总值："));
        if(scanned) {
            check("native stats and Tt position",text.contains("抗性：7§r, §7- 总值：11+7") && !text.contains("Gr 5"));
        } else {
            check("unknown seed gold rows",text.contains("§6油菜 (等级 4)§r, §6- 生长速度：5§r, §6- 产量：6§r, §6- 抗性：7§r, §6- 总值：11+7§r"));
            stack.getTagCompound().removeTag("ga");
            check("missing seed field",!show(stack).contains("- 总值："));
        }
    }
    private TileEntityCropSticks plant(ISeedData data) {
        TileEntityCropSticks tile=new TileEntityCropSticks();
        tile.plantSeed(data); return tile;
    }
    private TileEntityCropSticks tile(boolean scanned,boolean migrated) {
        SeedData data=seedData(scanned);
        if(!migrated)return plant(data);
        TileEntityCropSticks tile=plant(new SeedData(CropsNHCrops.Migrator,data.getStats()));
        tile.setAdditionalCropData(new CropMigrator.AdditionalData(data));
        return tile;
    }
    private void sticks(boolean scanned) {
        for(boolean migrated:new boolean[]{false,true}){
            TileEntityCropSticks tile=tile(scanned,migrated);
            NBTTagCompound tag=reply(tile);
            tag.setBoolean("sick",true);
            NBTTagCompound before=(NBTTagCompound)tag.copy();
            String text=hud(tile,tag);
            check("stick NBT unchanged",before.equals(tag));
            check("name + tier",text.contains("油菜") && text.contains("等级 4"));
            check("total once",text.contains("总值：11+7") && text.indexOf("总值：")==text.lastIndexOf("总值："));
            check("gold only for unscanned",text.contains("§6状态")==!scanned);
            check("sickness and progress",text.contains(StatCollector.translateToLocal("cropsnh_tooltip.plantLens.isSick"))
                    && text.contains("waila.cropsnh.cropStick.progress"));
        }
    }
    private NBTTagCompound reply(TileEntityCropSticks tile) {
        NBTTagCompound tag=new NBTTagCompound();
        tile.writeToNBT(tag);
        for(String axis:new String[]{"X","Y","Z"})tag.setInteger("Waila"+axis,0);
        return tag;
    }
    private Tooltip overlay;
    private String hud(TileEntityCropSticks tile,NBTTagCompound tag) {
        DataAccessorCommon a=DataAccessorCommon.instance;
        tile.setWorldObj(world);
        world.tile=tile;
        a.set(world,player,new MovingObjectPosition(0,0,0,1,Vec3.createVectorHelper(0,0,0)));
        a.resetTimer();
        a.setNBTData(tag);
        ItemStack stack=new ItemStack(a.block);
        for (List<IWailaDataProvider> group:ModuleRegistrar.instance().getStackProviders(tile).values()) {
            for(IWailaDataProvider provider:group) {
                ItemStack suggested=provider.getWailaStack(a,ConfigHandler.instance());
                if(suggested!=null)stack=suggested;
            }
        }
        MetaDataProvider engine=new MetaDataProvider();
        List<String> head=engine.handleBlockTextData(stack,world,player,a.mop,a,new TipList<String,String>(),Layout.HEADER);
        List<String> body=engine.handleBlockTextData(stack,world,player,a.mop,a,new TipList<String,String>(),Layout.BODY);
        List<String> all=new ArrayList<>(head);
        all.addAll(body);
        all.addAll(engine.handleBlockTextData(stack,world,player,a.mop,a,new TipList<String,String>(),Layout.FOOTER));
        overlay=new Tooltip(all,stack);
        check("all Waila providers",!all.contains("<ERROR>"));
        String text=head.toString()+body;
        log.println("HUD "+text); log.flush(); return text;
    }
}
