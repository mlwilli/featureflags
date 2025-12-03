package com.github.mlwilli.featureflags;

import java.util.Collection;
import java.util.Optional;

/**
 * Abstraction for flag storage.
 * Backed by in-memory implementation here but can be replaced by DB/config, etc.
 */
public interface FlagStore {

    Optional<FeatureFlag> getFlag(String key);

    Collection<FeatureFlag> getAllFlags();
}
