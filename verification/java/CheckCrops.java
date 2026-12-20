package local.gtnh.cropinfo;

class CheckCrops extends ic2.api.crops.Crops {
    private final ic2.api.crops.CropCard crop = CheckCard.create("Brown Mushrooms", 1);
    private final ic2.api.crops.CropCard weed = CheckCard.createWeed();
    @Override
    public void addBiomenutrientsBonus(net.minecraftforge.common.BiomeDictionary.Type arg0, int arg1) {

    }
    @Override
    public void addBiomehumidityBonus(net.minecraftforge.common.BiomeDictionary.Type arg0, int arg1) {

    }
    @Override
    public int getHumidityBiomeBonus(net.minecraft.world.biome.BiomeGenBase arg0) {
        return 0;
    }
    @Override
    public int getNutrientBiomeBonus(net.minecraft.world.biome.BiomeGenBase arg0) {
        return 0;
    }
    @Override
    public ic2.api.crops.CropCard getCropCard(java.lang.String arg0, java.lang.String arg1) {
        if ("test".equals(arg0) && "brown".equals(arg1)) { return crop; }
        if ("test".equals(arg0) && "weed".equals(arg1)) { return weed; }
        return null;
    }
    @Override
    public ic2.api.crops.CropCard getCropCard(net.minecraft.item.ItemStack arg0) {
        net.minecraft.nbt.NBTTagCompound tag = arg0.getTagCompound();
        if (tag == null) { return null; }
        if (tag.hasKey("owner") && tag.hasKey("name")) {
            return getCropCard(tag.getString("owner"), tag.getString("name"));
        }
        return tag.hasKey("id") && tag.getShort("id") == 0 ? crop : null;
    }
    @Override
    public java.util.Collection<ic2.api.crops.CropCard> getCrops() {
        return null;
    }
    @Override
    public ic2.api.crops.CropCard[] getCropList() {
        return null;
    }
    @Override
    public short registerCrop(ic2.api.crops.CropCard arg0) {
        return 0;
    }
    @Override
    public boolean registerCrop(ic2.api.crops.CropCard arg0, int arg1) {
        return false;
    }
    @Override
    public boolean registerBaseSeed(net.minecraft.item.ItemStack arg0, int arg1, int arg2, int arg3, int arg4, int arg5) {
        return false;
    }
    @Override
    public boolean registerBaseSeed(net.minecraft.item.ItemStack arg0, ic2.api.crops.CropCard arg1, int arg2, int arg3, int arg4, int arg5) {
        return false;
    }
    @Override
    public ic2.api.crops.BaseSeed getBaseSeed(net.minecraft.item.ItemStack arg0) {
        return null;
    }
    @Override
    public void startSpriteRegistration(net.minecraft.client.renderer.texture.IIconRegister arg0) {

    }
    @Override
    public int getIdFor(ic2.api.crops.CropCard arg0) {
        return 0;
    }
}
