package com.example.featuredemo.feature;

import java.util.List;
import java.util.Map;
import java.util.Set;

public final class UserProfiles {
    private static final Map<String, UserProfile> USERS = Map.of(
        "A", new UserProfile("A", "User A", "SWIFT only", Set.of(FeatureKey.SWIFT)),
        "B", new UserProfile("B", "User B", "Document Checking only", Set.of(FeatureKey.DOCUMENT_CHECKING)),
        "C", new UserProfile("C", "User C", "All features", Set.of(FeatureKey.values())),
        "D", new UserProfile("D", "User D", "Extract texts + SWIFT", Set.of(FeatureKey.SWIFT, FeatureKey.EXTRACT_DOCUMENT_TEXTS))
    );

    private UserProfiles() {}
    public static List<UserProfile> all() { return List.copyOf(USERS.values()); }
    public static UserProfile find(String id) { return id == null ? null : USERS.get(id.toUpperCase()); }
}
