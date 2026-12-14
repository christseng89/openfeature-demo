package com.example.featuredemo.feature;

import dev.openfeature.sdk.ImmutableContext;
import dev.openfeature.sdk.OpenFeatureAPI;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class FeatureEvaluationService {
    private final OpenFeatureAPI openFeature;

    public FeatureEvaluationService(OpenFeatureAPI openFeature) { this.openFeature = openFeature; }

    public List<FeatureState> evaluateAll(String userId) {
        var client = openFeature.getClient("issue-lc-demo");
        var context = new ImmutableContext(userId);
        return Arrays.stream(FeatureKey.values())
            .map(feature -> new FeatureState(feature.key(), feature.label(),
                client.getBooleanValue(feature.key(), false, context)))
            .toList();
    }

    public boolean enabled(String userId, FeatureKey feature) {
        return evaluateAll(userId).stream().anyMatch(state -> state.key().equals(feature.key()) && state.enabled());
    }

    public record FeatureState(String key, String label, boolean enabled) {}
}
