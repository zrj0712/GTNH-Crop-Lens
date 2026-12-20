package local.gtnh.cropinfo;

class CheckTile extends net.minecraft.tileentity.TileEntity implements ic2.api.crops.ICropTile {
    ic2.api.crops.CropCard crop = CheckCard.create("Brown Mushrooms", 1);
    @Override
    public ic2.api.crops.CropCard getCrop() {
        return crop;
    }

    @Override
    public void setCrop(ic2.api.crops.CropCard arg0) {

    }

    @Override
    public short getID() {
        return 0;
    }

    @Override
    public void setID(short arg0) {

    }

    @Override
    public byte getSize() {
        return 0;
    }

    @Override
    public void setSize(byte arg0) {

    }

    @Override
    public byte getGrowth() {
        return 0;
    }

    @Override
    public void setGrowth(byte arg0) {

    }

    @Override
    public byte getGain() {
        return 0;
    }

    @Override
    public void setGain(byte arg0) {

    }

    @Override
    public byte getResistance() {
        return 0;
    }

    @Override
    public void setResistance(byte arg0) {

    }

    @Override
    public byte getScanLevel() {
        return 0;
    }

    @Override
    public void setScanLevel(byte arg0) {

    }

    @Override
    public net.minecraft.nbt.NBTTagCompound getCustomData() {
        return null;
    }

    @Override
    public int getNutrientStorage() {
        return 0;
    }

    @Override
    public void setNutrientStorage(int arg0) {

    }

    @Override
    public int getHydrationStorage() {
        return 0;
    }

    @Override
    public void setHydrationStorage(int arg0) {

    }

    @Override
    public int getWeedExStorage() {
        return 0;
    }

    @Override
    public void setWeedExStorage(int arg0) {

    }

    @Override
    public byte getHumidity() {
        return 0;
    }

    @Override
    public byte getNutrients() {
        return 0;
    }

    @Override
    public byte getAirQuality() {
        return 0;
    }

    @Override
    public net.minecraft.world.World getWorld() {
        return null;
    }

    @Override
    public net.minecraft.util.ChunkCoordinates getLocation() {
        return null;
    }

    @Override
    public int getLightLevel() {
        return 0;
    }

    @Override
    public boolean pick(boolean arg0) {
        return false;
    }

    @Override
    public boolean harvest(boolean arg0) {
        return false;
    }

    @Override
    public net.minecraft.item.ItemStack[] harvest_automated(boolean arg0) {
        return null;
    }

    @Override
    public void reset() {

    }

    @Override
    public void updateState() {

    }

    @Override
    public boolean isBlockBelow(net.minecraft.block.Block arg0) {
        return false;
    }

    @Override
    public boolean isBlockBelow(java.lang.String arg0) {
        return false;
    }

    @Override
    public net.minecraft.item.ItemStack generateSeeds(ic2.api.crops.CropCard arg0, byte arg1, byte arg2, byte arg3, byte arg4) {
        return null;
    }

    @Override
    public net.minecraft.item.ItemStack generateSeeds(short arg0, byte arg1, byte arg2, byte arg3, byte arg4) {
        return null;
    }
}
