package com.example.featuredemo.lc;

import com.example.featuredemo.feature.FeatureEvaluationService;
import com.example.featuredemo.feature.FeatureKey;
import com.example.featuredemo.feature.UserProfile;
import com.example.featuredemo.feature.UserProfiles;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class IssueLcController {
    private final FeatureEvaluationService features;

    public IssueLcController(FeatureEvaluationService features) { this.features = features; }

    @GetMapping("/users")
    public List<UserSummary> users() {
        return UserProfiles.all().stream().map(user -> new UserSummary(user.id(), user.name(), user.description())).toList();
    }

    @GetMapping("/users/{userId}/features")
    public UserFeatures userFeatures(@PathVariable String userId) {
        UserProfile user = requireUser(userId);
        return new UserFeatures(user, features.evaluateAll(user.id()));
    }

    @PostMapping("/letters-of-credit")
    public IssueLcResponse issue(@Valid @RequestBody IssueLcRequest request) {
        UserProfile user = requireUser(request.userId());
        if (!features.enabled(user.id(), FeatureKey.SWIFT)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "SWIFT feature is not enabled for this user");
        }
        return new IssueLcResponse("LC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
            "ISSUED", "Demo LC issued through the SWIFT-enabled flow", Instant.now());
    }

    private UserProfile requireUser(String userId) {
        UserProfile user = UserProfiles.find(userId);
        if (user == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown demo user: " + userId);
        return user;
    }

    public record UserSummary(String id, String name, String description) {}
    public record UserFeatures(UserProfile user, List<FeatureEvaluationService.FeatureState> features) {}
    public record IssueLcResponse(String reference, String status, String message, Instant issuedAt) {}
}
