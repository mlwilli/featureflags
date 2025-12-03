package com.github.mlwilli.featureflags;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable evaluation context (target) for feature flags.
 * Example attributes: userId, tenantId, country, plan, etc.
 */
public final class TargetContext {

    private final String stableId;
    private final Map<String, Object> attributes;

    private TargetContext(Builder builder) {
        this.stableId = builder.stableId;
        this.attributes = Map.copyOf(builder.attributes);
    }

    /**
     * Stable identifier used for consistent percentage rollouts.
     */
    public String stableId() {
        return stableId;
    }

    public Optional<Object> attribute(String key) {
        return Optional.ofNullable(attributes.get(key));
    }

    public Map<String, Object> attributes() {
        return Collections.unmodifiableMap(attributes);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String stableId;
        private final Map<String, Object> attributes = new HashMap<>();

        private Builder() {
        }

        /**
         * A non-changing identifier (e.g. user id, device id).
         */
        public Builder stableId(String stableId) {
            this.stableId = stableId;
            return this;
        }

        public Builder attribute(String key, Object value) {
            attributes.put(Objects.requireNonNull(key, "key"), value);
            return this;
        }

        public TargetContext build() {
            return new TargetContext(this);
        }
    }

    @Override
    public String toString() {
        return "TargetContext{" +
                "stableId='" + stableId + '\'' +
                ", attributes=" + attributes +
                '}';
    }
}
