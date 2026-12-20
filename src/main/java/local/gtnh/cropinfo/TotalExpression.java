package local.gtnh.cropinfo;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Locale;

/** Evaluates arithmetic segments separated by a displayed plus sign. */
public final class TotalExpression {

    private static final int MAX_LENGTH = 256;
    private static final MathContext PRECISION = MathContext.DECIMAL64;

    private final String expression;
    private final int growth;
    private final int gain;
    private final int resistance;
    private int position;

    private TotalExpression(String expression, int growth, int gain, int resistance) {
        this.expression = expression;
        this.growth = growth;
        this.gain = gain;
        this.resistance = resistance;
    }

    public static String format(String expression, int growth, int gain, int resistance) {
        if (expression == null || expression.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Formula is missing or too long");
        }
        TotalExpression parser = new TotalExpression(expression, growth, gain, resistance);
        StringBuilder result = new StringBuilder();
        do {
            if (result.length() > 0) {
                result.append('+');
            }
            BigDecimal value = parser.addition();
            result.append(value.setScale(3, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString());
        } while (parser.take('|'));
        parser.skipSpaces();
        if (parser.position != expression.length()) {
            throw new IllegalArgumentException("Unexpected character in formula");
        }
        return result.toString();
    }

    private BigDecimal addition() {
        BigDecimal value = multiplication();
        while (true) {
            if (take('+')) {
                value = value.add(multiplication(), PRECISION);
            } else if (take('-')) {
                value = value.subtract(multiplication(), PRECISION);
            } else {
                return value;
            }
        }
    }

    private BigDecimal multiplication() {
        BigDecimal value = operand();
        while (true) {
            if (take('*')) {
                value = value.multiply(operand(), PRECISION);
            } else if (take('/')) {
                value = value.divide(operand(), PRECISION);
            } else {
                return value;
            }
        }
    }

    private BigDecimal operand() {
        if (take('+')) {
            return operand();
        }
        if (take('-')) {
            return operand().negate();
        }
        if (take('(')) {
            BigDecimal value = addition();
            if (!take(')')) {
                throw new IllegalArgumentException("Missing closing parenthesis");
            }
            return value;
        }
        if (take('{')) {
            int start = position;
            while (position < expression.length() && Character.isLetter(expression.charAt(position))) {
                position++;
            }
            String name = expression.substring(start, position).toLowerCase(Locale.ROOT);
            if (!take('}')) {
                throw new IllegalArgumentException("Missing closing brace");
            }
            switch (name) {
                case "gr":
                    return BigDecimal.valueOf(growth);
                case "ga":
                    return BigDecimal.valueOf(gain);
                case "re":
                    return BigDecimal.valueOf(resistance);
                default:
                    throw new IllegalArgumentException("Unknown variable");
            }
        }
        skipSpaces();
        int start = position;
        while (position < expression.length()) {
            char c = expression.charAt(position);
            if ((c >= '0' && c <= '9') || c == '.') {
                position++;
            } else {
                break;
            }
        }
        if (start == position) {
            throw new IllegalArgumentException("Expected a number or variable");
        }
        return new BigDecimal(expression.substring(start, position), PRECISION);
    }

    private boolean take(char c) {
        skipSpaces();
        if (position < expression.length() && expression.charAt(position) == c) {
            position++;
            return true;
        }
        return false;
    }

    private void skipSpaces() {
        while (position < expression.length() && Character.isWhitespace(expression.charAt(position))) {
            position++;
        }
    }
}
