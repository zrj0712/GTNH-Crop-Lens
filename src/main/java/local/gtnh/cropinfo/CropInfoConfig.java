package local.gtnh.cropinfo;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public final class CropInfoConfig {

    public static final String DEFAULT_FORMULA = "{gr}+{ga}|{re}";
    public static final String SUM_FORMULA = "{gr}+{ga}+{re}";

    private static final String CATEGORY = "general";
    private static final String KEY = "totalFormula";
    private static final String COMMENT = "Arithmetic: + - * / and parentheses. Variables: {gr}, {ga}, {re}. "
            + "Use | to display a plus sign between separately calculated parts. Results use up to 3 decimal places. "
            + "Invalid expressions or division by zero use the default for that crop.";

    private static Configuration config;
    private static String formula = DEFAULT_FORMULA;

    private CropInfoConfig() {}

    public static void initialize(File file) {
        config = new Configuration(file);
        formula = config.getString(KEY, CATEGORY, DEFAULT_FORMULA, COMMENT);
        if (config.hasChanged()) {
            config.save();
        }
    }

    public static String getFormula() {
        return formula;
    }

    public static void saveFormula(String value) {
        TotalExpression.format(value, 5, 6, 7);
        if (config == null) {
            throw new IllegalStateException("Configuration has not been initialized");
        }
        config.get(CATEGORY, KEY, DEFAULT_FORMULA, COMMENT).set(value);
        config.save();
        formula = value;
    }

    public static String formatTotal(int growth, int gain, int resistance) {
        try {
            return TotalExpression.format(formula, growth, gain, resistance);
        } catch (IllegalArgumentException | ArithmeticException exception) {
            return TotalExpression.format(DEFAULT_FORMULA, growth, gain, resistance);
        }
    }
}
