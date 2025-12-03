package com.github.mlwilli.featureflags;

import java.util.Objects;

/**
 * Result of a feature flag evaluation.
 */
public final class EvaluationResult {

    private final String flagKey;
    private final String variant;
    private final EvaluationReason reason;

    public EvaluationResult(String flagKey, String variant, EvaluationReason reason) {
        this.flagKey = Objects.requireNonNull(flagKey, "flagKey");
        this.variant = Objects.requireNonNull(variant, "variant");
        this.reason = Objects.requireNonNull(reason, "reason");
    }

    public String flagKey() {
        return flagKey;
    }

    public String variant() {
        return variant;
    }

    public EvaluationReason reason() {
        return reason;
    }

    public static EvaluationResult notFound(String flagKey) {
        return new EvaluationResult(flagKey, "control", EvaluationReason.FLAG_NOT_FOUND);
    }

    public static EvaluationResult disabled(String flagKey, String defaultVariant) {
        return new EvaluationResult(flagKey, defaultVariant, EvaluationReason.FLAG_DISABLED);
    }

    @Override
    public String toString() {
        return "EvaluationResult{" +
                "flagKey='" + flagKey + '\'' +
                ", variant='" + variant + '\'' +
                ", reason=" + reason +
                '}';
    }
}
