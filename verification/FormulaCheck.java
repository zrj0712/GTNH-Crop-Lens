import local.gtnh.cropinfo.TotalExpression;
import java.math.BigDecimal;

/** Standalone arithmetic regression check for the complete Crops NH stat range. */
public final class FormulaCheck {
    public static void main(String[] args) {
        int triples = 0;
        for (int gr = 1; gr <= 31; gr++) {
            for (int ga = 1; ga <= 31; ga++) {
                for (int re = 1; re <= 31; re++) {
                    verify("{gr}+{ga}|{re}", gr, ga, re, gr + ga + "+" + re);
                    verify("{gr}+{ga}+{re}", gr, ga, re, Integer.toString(gr + ga + re));
                    String weighted = BigDecimal.valueOf(10 * gr + 8 * ga, 1).stripTrailingZeros().toPlainString();
                    verify("{gr}+{ga}*0.8|{re}", gr, ga, re, weighted + "+" + re);
                    triples++;
                }
            }
        }
        verify("({GR} + {GA}) / 3 | {RE}", 5, 6, 7, "3.667+7");
        for (String invalid : new String[] { "", "|", "1|", "{ge}", "({gr}", "1/0", "1/(5-{gr})", "1..2" }) {
            try {
                TotalExpression.format(invalid, 5, 6, 7);
                throw new AssertionError(invalid);
            } catch (IllegalArgumentException | ArithmeticException expected) {}
        }
        System.out.println("PASS: " + triples + " triples x 3 formulas, rounding, 8 invalid expressions");
    }

    private static void verify(String expression, int gr, int ga, int re, String expected) {
        String result = TotalExpression.format(expression, gr, ga, re);
        if (!expected.equals(result)) throw new AssertionError(expected + " vs " + result);
    }
}
