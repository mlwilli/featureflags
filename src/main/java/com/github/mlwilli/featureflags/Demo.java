package com.github.mlwilli.featureflags;

import java.util.List;

/**
 * Minimal demonstration of the feature flag engine.
 */
public final class Demo {

    public static void main(String[] args) {
        // Define a couple of flags
        FeatureFlag darkModeFlag = buildDarkModeFlag();
        FeatureFlag newCheckoutFlag = buildNewCheckoutFlag();

        InMemoryFlagStore store = new InMemoryFlagStore(List.of(darkModeFlag, newCheckoutFlag));
        FeatureFlagEngine engine = new FeatureFlagEngine(store);

        TargetContext freeUser = TargetContext.builder()
                .stableId("user-free-001")
                .attribute("plan", "free")
                .attribute("country", "US")
                .build();

        TargetContext premiumUser = TargetContext.builder()
                .stableId("user-premium-123")
                .attribute("plan", "premium")
                .attribute("country", "DE")
                .build();

        TargetContext betaUser = TargetContext.builder()
                .stableId("user-beta-999")
                .attribute("plan", "premium")
                .attribute("country", "US")
                .attribute("beta", true)
                .build();

        System.out.println("Evaluations:");
        System.out.println(engine.evaluate("dark-mode", freeUser));
        System.out.println(engine.evaluate("dark-mode", premiumUser));
        System.out.println(engine.evaluate("dark-mode", betaUser));

        System.out.println(engine.evaluate("new-checkout", freeUser));
        System.out.println(engine.evaluate("new-checkout", premiumUser));
        System.out.println(engine.evaluate("new-checkout", betaUser));

        System.out.println(engine.evaluate("non-existent-flag", freeUser));
    }

    private static FeatureFlag buildDarkModeFlag() {
        // premium users get dark mode "on" variant; others default "off"
        Condition planIsPremium = new Condition("plan", Operator.EQ, "premium");
        FlagRule premiumRule = new FlagRule(
                "premium-users",
                List.of(planIsPremium),
                "on",
                null // 100% of matching users
        );

        return new FeatureFlag("dark-mode", true, "off", List.of(premiumRule));
    }

    private static FeatureFlag buildNewCheckoutFlag() {
        // Beta premium users in US get "v2" with 50% rollout
        Condition planIsPremium = new Condition("plan", Operator.EQ, "premium");
        Condition countryIsUS = new Condition("country", Operator.EQ, "US");
        Condition betaFlag = new Condition("beta", Operator.EQ, "true"); // boolean will stringify to "true"

        FlagRule betaPremiumUsRule = new FlagRule(
                "beta-premium-us",
                List.of(planIsPremium, countryIsUS, betaFlag),
                "v2",
                50.0 // 50% rollout
        );

        return new FeatureFlag("new-checkout", true, "v1", List.of(betaPremiumUsRule));
    }

    private Demo() {
        // utility
    }
}
