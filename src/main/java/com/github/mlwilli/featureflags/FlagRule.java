package com.github.mlwilli.featureflags;

import java.util.List;
import java.util.Objects;

/**
 * Rule within a feature flag.
 * All conditions must match, and optional percentage rollout must pass.
 */
public final class FlagRule {

    private final String name;
    private final List<Condition> conditions;
    private final String variant;
    private final Double percentageRollout; // 0..100, null means 100%

    public FlagRule(String name, List<Condition> conditions, String variant, Double percentageRollout) {
        this.name = Objects.requireNonNull(name, "name");
        this.conditions = List.copyOf(Objects.requireNonNull(conditions, "conditions"));
        this.variant = Objects.requireNonNull(variant, "variant");

        if (percentageRollout != null) {
            if (percentageRollout < 0.0 || percentageRollout > 100.0) {
                throw new IllegalArgumentException("percentageRollout must be between 0 and 100");
            }
        }
        this.percentageRollout = percentageRollout;
    }

    public String name() {
        return name;
    }

    public List<Condition> conditions() {
        return conditions;
    }

    public String variant() {
        return variant;
    }

    public Double percentageRollout() {
        return percentageRollout;
    }

    public boolean matches(TargetContext context) {
        for (Condition condition : conditions) {
            if (!condition.matches(context)) {
                return false;
            }
        }
        return true;
    }

    public boolean passesRollout(String flagKey, TargetContext context) {
        if (percentageRollout == null || percentageRollout >= 100.0) {
            return true;
        }
        String stableId = context.stableId();
        if (stableId == null || stableId.isBlank()) {
            // Without a stable id, rollout cannot be consistent; treat as not eligible.
            return false;
        }
        double bucket = Hashing.bucketPercentage(flagKey, stableId);
        return bucket < percentageRollout;
    }

    @Override
    public String toString() {
        return "FlagRule{" +
                "name='" + name + '\'' +
                ", conditions=" + conditions +
                ", variant='" + variant + '\'' +
                ", percentageRollout=" + percentageRollout +
                '}';
    }
}
