package com.github.mlwilli.featureflags;

import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Single condition within a rule.
 */
public final class Condition {

    private final String attributeKey;
    private final Operator operator;
    private final String comparisonValue;

    private final Pattern compiledPattern; // only for MATCHES_REGEX
    private final Set<String> comparisonSet; // only for IN / NOT_IN

    public Condition(String attributeKey, Operator operator, String comparisonValue) {
        this.attributeKey = Objects.requireNonNull(attributeKey, "attributeKey");
        this.operator = Objects.requireNonNull(operator, "operator");
        this.comparisonValue = Objects.requireNonNull(comparisonValue, "comparisonValue");

        if (operator == Operator.MATCHES_REGEX) {
            this.compiledPattern = Pattern.compile(comparisonValue);
        } else {
            this.compiledPattern = null;
        }

        if (operator == Operator.IN || operator == Operator.NOT_IN) {
            this.comparisonSet = Set.of(comparisonValue.split(","));
        } else {
            this.comparisonSet = null;
        }
    }

    public String attributeKey() {
        return attributeKey;
    }

    public Operator operator() {
        return operator;
    }

    public String comparisonValue() {
        return comparisonValue;
    }

    public boolean matches(TargetContext context) {
        Object raw = context.attribute(attributeKey).orElse(null);
        String value = raw != null ? raw.toString() : null;

        return switch (operator) {
            case EXISTS -> value != null;
            case NOT_EXISTS -> value == null;
            case EQ -> value != null && value.equals(comparisonValue);
            case NEQ -> value == null || !value.equals(comparisonValue);
            case IN -> value != null && comparisonSet.contains(value);
            case NOT_IN -> value == null || !comparisonSet.contains(value);
            case GT, GTE, LT, LTE -> compareNumeric(value);
            case MATCHES_REGEX -> value != null && compiledPattern.matcher(value).matches();
        };
    }

    private boolean compareNumeric(String value) {
        if (value == null) {
            return false;
        }
        try {
            double actual = Double.parseDouble(value);
            double expected = Double.parseDouble(comparisonValue);
            return switch (operator) {
                case GT -> actual > expected;
                case GTE -> actual >= expected;
                case LT -> actual < expected;
                case LTE -> actual <= expected;
                default -> false;
            };
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public String toString() {
        return "Condition{" +
                "attributeKey='" + attributeKey + '\'' +
                ", operator=" + operator +
                ", comparisonValue='" + comparisonValue + '\'' +
                '}';
    }
}
