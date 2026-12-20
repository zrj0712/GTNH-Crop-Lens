package local.gtnh.cropinfo;

class CheckCard extends ic2.api.crops.CropCard {
    private String cropName;
    private int cropTier;
    CheckCard(String name, int tier) {
        cropName = name;
        cropTier = tier;
    }
    static CheckCard create(String name, int tier) {
        try {
            java.lang.reflect.Field field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            sun.misc.Unsafe allocator = (sun.misc.Unsafe) field.get(null);
            CheckCard card = (CheckCard) allocator.allocateInstance(CheckCard.class);
            card.cropName = name;
            card.cropTier = tier;
            return card;
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }
    static ic2.api.crops.CropCard createWeed() {
        try {
            java.lang.reflect.Field field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            sun.misc.Unsafe allocator = (sun.misc.Unsafe) field.get(null);
            return (ic2.api.crops.CropCard) allocator.allocateInstance(ic2.core.crop.CropWeed.class);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }
    @Override
    public java.lang.String name() {
        return cropName;
    }

    @Override
    public int tier() {
        return cropTier;
    }

    @Override
    public int stat(int arg0) {
        return 0;
    }

    @Override
    public java.lang.String[] attributes() {
        return new String[0];
    }

    @Override
    public int maxSize() {
        return 3;
    }

    @Override
    public boolean canGrow(ic2.api.crops.ICropTile arg0) {
        return false;
    }

    @Override
    public int getOptimalHavestSize(ic2.api.crops.ICropTile arg0) {
        return 0;
    }

    @Override
    public boolean canBeHarvested(ic2.api.crops.ICropTile arg0) {
        return false;
    }

    @Override
    public net.minecraft.item.ItemStack getGain(ic2.api.crops.ICropTile arg0) {
        return null;
    }
}
