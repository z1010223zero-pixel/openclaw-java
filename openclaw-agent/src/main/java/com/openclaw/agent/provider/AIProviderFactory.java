package com.openclaw.agent.provider;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI Provider Factory - manages and provides access to AI providers
 */
@Slf4j
@Component
public class AIProviderFactory {

    private final Map<String, AIProvider> providers = new ConcurrentHashMap<>();

    /**
     * Register a provider
     */
    public void registerProvider(AIProvider provider) {
        providers.put(provider.getName(), provider);
        log.info("Registered AI provider: {}", provider.getName());
    }

    /**
     * Get provider by name
     */
    public AIProvider getProvider(String name) {
        AIProvider provider = providers.get(name);
        if (provider == null) {
            throw new IllegalArgumentException("Unknown AI provider: " + name);
        }
        return provider;
    }

    /**
     * Get default provider
     */
    public AIProvider getDefaultProvider() {
        // Prefer OpenAI, then any available
        if (providers.containsKey("openai")) {
            return providers.get("openai");
        }
        return providers.values().stream()
                .filter(AIProvider::isAvailable)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No AI provider available"));
    }

    /**
     * Get all registered providers
     */
    public List<AIProvider> getAllProviders() {
        return List.copyOf(providers.values());
    }

    /**
     * Get available providers
     */
    public List<AIProvider> getAvailableProviders() {
        return providers.values().stream()
                .filter(AIProvider::isAvailable)
                .toList();
    }

    /**
     * Check if provider is registered
     */
    public boolean hasProvider(String name) {
        return providers.containsKey(name);
    }

    /**
     * Check if any provider is available
     */
    public boolean hasAvailableProvider() {
        return providers.values().stream().anyMatch(AIProvider::isAvailable);
    }
}