package com.github.mlwilli.featureflags;

/**
 * Reason why a particular variant was returned.
 */
public enum EvaluationReason {
    MATCHED_RULE,
    DEFAULTED,
    FLAG_DISABLED,
    FLAG_NOT_FOUND
}
