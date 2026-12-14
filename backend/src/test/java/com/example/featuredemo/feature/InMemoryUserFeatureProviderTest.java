package com.example.featuredemo.feature;

import dev.openfeature.sdk.ImmutableContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryUserFeatureProviderTest {
    private final InMemoryUserFeatureProvider provider = new InMemoryUserFeatureProvider();

    @Test
    void evaluatesTheDemoUserMatrix() {
        assertTrue(enabled("A", FeatureKey.SWIFT));
        assertFalse(enabled("A", FeatureKey.DOCUMENT_CHECKING));
        assertTrue(enabled("B", FeatureKey.DOCUMENT_CHECKING));
        assertFalse(enabled("B", FeatureKey.SWIFT));
        assertTrue(enabled("C", FeatureKey.SWIFT));
        assertTrue(enabled("C", FeatureKey.DOCUMENT_CHECKING));
        assertTrue(enabled("C", FeatureKey.EXTRACT_DOCUMENT_TEXTS));
        assertTrue(enabled("D", FeatureKey.SWIFT));
        assertTrue(enabled("D", FeatureKey.EXTRACT_DOCUMENT_TEXTS));
        assertFalse(enabled("D", FeatureKey.DOCUMENT_CHECKING));
    }

    @Test
    void unknownUsersUseTheDefaultValue() {
        var evaluation = provider.getBooleanEvaluation("swift", false, new ImmutableContext("unknown"));
        assertFalse(evaluation.getValue());
    }

    private boolean enabled(String userId, FeatureKey feature) {
        return provider.getBooleanEvaluation(feature.key(), false, new ImmutableContext(userId)).getValue();
    }
}
