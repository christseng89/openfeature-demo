package com.example.featuredemo.feature;

import dev.openfeature.sdk.EvaluationContext;
import dev.openfeature.sdk.FeatureProvider;
import dev.openfeature.sdk.Metadata;
import dev.openfeature.sdk.ProviderEvaluation;
import dev.openfeature.sdk.Value;

public final class InMemoryUserFeatureProvider implements FeatureProvider {
    @Override
    public Metadata getMetadata() { return () -> "InMemoryUserProfileProvider"; }

    @Override
    public ProviderEvaluation<Boolean> getBooleanEvaluation(String flagKey, Boolean defaultValue, EvaluationContext context) {
        UserProfile user = context == null ? null : UserProfiles.find(context.getTargetingKey());
        boolean enabled = user != null && user.enabledFeatures().stream().anyMatch(f -> f.key().equals(flagKey));
        String reason = user == null ? "UNKNOWN_USER" : "STATIC_USER_PROFILE";
        return ProviderEvaluation.<Boolean>builder()
            .value(user == null ? defaultValue : enabled)
            .variant(enabled ? "on" : "off")
            .reason(reason)
            .build();
    }

    @Override
    public ProviderEvaluation<String> getStringEvaluation(String key, String value, EvaluationContext context) {
        return defaultEvaluation(value);
    }

    @Override
    public ProviderEvaluation<Integer> getIntegerEvaluation(String key, Integer value, EvaluationContext context) {
        return defaultEvaluation(value);
    }

    @Override
    public ProviderEvaluation<Double> getDoubleEvaluation(String key, Double value, EvaluationContext context) {
        return defaultEvaluation(value);
    }

    @Override
    public ProviderEvaluation<Value> getObjectEvaluation(String key, Value value, EvaluationContext context) {
        return defaultEvaluation(value);
    }

    private <T> ProviderEvaluation<T> defaultEvaluation(T value) {
        return ProviderEvaluation.<T>builder().value(value).variant("default").reason("DEFAULT").build();
    }
}
