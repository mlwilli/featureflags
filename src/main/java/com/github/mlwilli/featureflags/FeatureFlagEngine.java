package com.github.mlwilli.featureflags;

import java.util.Objects;
import java.util.Optional;

/**
 * Entry point for feature flag evaluation.
 */
public final class FeatureFlagEngine {

    private final FlagStore flagStore;

    public FeatureFlagEngine(FlagStore flagStore) {
        this.flagStore = Objects.requireNonNull(flagStore, "flagStore");
    }

    /**
     * Evaluates a feature flag for a given target context.
     *
     * @param flagKey      logical key of the flag
     * @param targetContext target attributes (user id, tenant id, custom attributes)
     * @return evaluation result with selected variant and reason
     */
    public EvaluationResult evaluate(String flagKey, TargetContext targetContext) {
        Objects.requireNonNull(flagKey, "flagKey");
        Objects.requireNonNull(targetContext, "targetContext");

        Optional<FeatureFlag> flagOpt = flagStore.getFlag(flagKey);
        if (flagOpt.isEmpty()) {
            return EvaluationResult.notFound(flagKey);
        }

        FeatureFlag flag = flagOpt.get();
        if (!flag.isEnabled()) {
            return EvaluationResult.disabled(flagKey, flag.defaultVariant());
        }

        String variant = flag.defaultVariant();
        EvaluationReason reason = EvaluationReason.DEFAULTED;

        for (FlagRule rule : flag.rules()) {
            if (!rule.matches(targetContext)) {
                continue;
            }

            if (!rule.passesRollout(flagKey, targetContext)) {
                continue;
            }

            variant = rule.variant();
            reason = EvaluationReason.MATCHED_RULE;
            break;
        }

        return new EvaluationResult(flagKey, variant, reason);
    }
}
