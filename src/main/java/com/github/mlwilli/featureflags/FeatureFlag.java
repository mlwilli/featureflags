package com.github.mlwilli.featureflags;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable feature flag definition.
 */
public final class FeatureFlag {

    private final String key;
    private final boolean enabled;
    private final String defaultVariant;
    private final List<FlagRule> rules;

    public FeatureFlag(String key, boolean enabled, String defaultVariant, List<FlagRule> rules) {
        this.key = Objects.requireNonNull(key, "key");
        this.enabled = enabled;
        this.defaultVariant = Objects.requireNonNull(defaultVariant, "defaultVariant");
        this.rules = List.copyOf(Objects.requireNonNull(rules, "rules"));
    }

    public String key() {
        return key;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String defaultVariant() {
        return defaultVariant;
    }

    public List<FlagRule> rules() {
        return Collections.unmodifiableList(rules);
    }

    @Override
    public String toString() {
        return "FeatureFlag{" +
                "key='" + key + '\'' +
                ", enabled=" + enabled +
                ", defaultVariant='" + defaultVariant + '\'' +
                ", rules=" + rules +
                '}';
    }
}
