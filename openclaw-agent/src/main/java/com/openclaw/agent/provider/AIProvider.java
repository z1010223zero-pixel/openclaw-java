package com.openclaw.agent.provider;

import com.openclaw.common.model.Result;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * AI Provider Interface - abstraction for different LLM providers
 */
public interface AIProvider {

    /**
     * Get provider name
     */
    String getName();

    /**
     * Check if provider is available
     */
    boolean isAvailable();

    /**
     * Generate completion for a single prompt
     */
    Result<AIResponse> complete(AIRequest request);

    /**
     * Stream completion for a single prompt
     */
    Flux<String> streamComplete(AIRequest request);

    /**
     * Generate chat completion with conversation history
     */
    Result<AIResponse> chat(AIChatRequest request);

    /**
     * Stream chat completion
     */
    Flux<String> streamChat(AIChatRequest request);

    /**
     * Count tokens in text
     */
    int countTokens(String text);

    /**
     * Count tokens in messages
     */
    int countTokens(List<ChatMessage> messages);

    /**
     * Get available models
     */
    List<ModelInfo> getAvailableModels();

    /**
     * Check model availability
     */
    boolean isModelAvailable(String modelName);

    /**
     * Get model info
     */
    ModelInfo getModelInfo(String modelName);

    // ==================== Request/Response DTOs ====================

    /**
     * AI Request
     */
    record AIRequest(
            String prompt,
            String model,
            Double temperature,
            Integer maxTokens,
            Map<String, Object> options
    ) {}

    /**
     * AI Response
     */
    record AIResponse(
            String content,
            String model,
            int promptTokens,
            int completionTokens,
            int totalTokens,
            Long latencyMs,
            String finishReason,
            Map<String, Object> metadata
    ) {}

    /**
     * Chat Request
     */
    record AIChatRequest(
            String model,
            List<ChatMessage> messages,
            String systemPrompt,
            Double temperature,
            Integer maxTokens,
            List<String> stopSequences,
            Map<String, Object> options
    ) {}

    /**
     * Chat Message
     */
    record ChatMessage(
            String role,  // system, user, assistant, tool
            String content,
            String name,  // optional name
            List<ToolCall> toolCalls,
            String toolCallId
    ) {}

    /**
     * Tool Call
     */
    record ToolCall(
            String id,
            String type,  // function
            String name,
            String arguments
    ) {}

    /**
     * Model Info
     */
    record ModelInfo(
            String name,
            String displayName,
            String provider,
            int maxContextLength,
            int maxOutputTokens,
            double costPerInputToken,
            double costPerOutputToken,
            boolean supportsStreaming,
            boolean supportsTools,
            boolean supportsVision
    ) {}
}