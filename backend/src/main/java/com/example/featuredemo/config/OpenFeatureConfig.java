package com.example.featuredemo.config;

import com.example.featuredemo.feature.InMemoryUserFeatureProvider;
import dev.openfeature.sdk.OpenFeatureAPI;
import dev.openfeature.sdk.exceptions.OpenFeatureError;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenFeatureConfig {
    @Bean
    public OpenFeatureAPI openFeatureAPI() {
        OpenFeatureAPI api = OpenFeatureAPI.createIsolated();
        try {
            api.setProviderAndWait(new InMemoryUserFeatureProvider());
        } catch (OpenFeatureError error) {
            throw new IllegalStateException("Unable to initialize OpenFeature provider", error);
        }
        return api;
    }
}
