package com.example.featuredemo.feature;

import java.util.Set;

public record UserProfile(String id, String name, String description, Set<FeatureKey> enabledFeatures) {
    public boolean has(FeatureKey feature) {
        return enabledFeatures.contains(feature);
    }
}
