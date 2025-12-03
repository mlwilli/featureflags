package com.github.mlwilli.featureflags;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe in-memory flag store.
 */
public final class InMemoryFlagStore implements FlagStore {

    private final Map<String, FeatureFlag> flagsByKey = new ConcurrentHashMap<>();

    public InMemoryFlagStore() {
    }

    public InMemoryFlagStore(Collection<FeatureFlag> initialFlags) {
        Objects.requireNonNull(initialFlags, "initialFlags");
        for (FeatureFlag flag : initialFlags) {
            flagsByKey.put(flag.key(), flag);
        }
    }

    @Override
    public Optional<FeatureFlag> getFlag(String key) {
        Objects.requireNonNull(key, "key");
        return Optional.ofNullable(flagsByKey.get(key));
    }

    @Override
    public Collection<FeatureFlag> getAllFlags() {
        return Collections.unmodifiableCollection(flagsByKey.values());
    }

    /**
     * Replaces or adds a flag definition.
     */
    public void upsert(FeatureFlag flag) {
        Objects.requireNonNull(flag, "flag");
        flagsByKey.put(flag.key(), flag);
    }

    /**
     * Removes a flag if present.
     */
    public void remove(String key) {
        Objects.requireNonNull(key, "key");
        flagsByKey.remove(key);
    }
}
