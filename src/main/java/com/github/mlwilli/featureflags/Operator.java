package com.github.mlwilli.featureflags;

/**
 * Supported condition operators.
 */
public enum Operator {
    EXISTS,
    NOT_EXISTS,
    EQ,
    NEQ,
    IN,
    NOT_IN,
    GT,
    GTE,
    LT,
    LTE,
    MATCHES_REGEX
}
