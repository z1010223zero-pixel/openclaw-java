package com.openclaw.agent.provider;

import com.openclaw.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * OpenAI Provider Implementation
 */
@Slf4j
@Component
public class OpenAIProvider implements AIProvider {

    private final OpenAiChatModel chatModel;
    private final ChatClient chatClient;

    // Available models
    private static final Map<String, ModelInfo> MODELS = Map.of(
            "gpt-4o", new ModelInfo("gpt-4o", "GPT-4o", "openai", 128000, 4096, 0.005, 0.015, true, true, true),
            "gpt-4o-mini", new ModelInfo("gpt-4o-mini", "GPT-4o Mini", "openai", 128000, 4096, 0.00015, 0.0006, true, true, true),
            "gpt-4-turbo", new ModelInfo("gpt-4-turbo", "GPT-4 Turbo", "openai", 128000, 4096, 0.01, 0.03, true, true, true),
            "gpt-3.5-turbo", new ModelInfo("gpt-3.5-turbo", "GPT-3.5 Turbo", "openai", 16385, 4096, 0.0005, 0.0015, true, true, false)
    );

    public OpenAIProvider(OpenAiChatModel chatModel) {
        this.chatModel = chatModel;
        this.chatClient = ChatClient.builder(chatModel).build();
    }

    @Override
    public String getName() {
        return "openai";
    }

    @Override
    public boolean isAvailable() {
        try {
            // Simple availability check
            return chatModel != null;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Result<AIResponse> complete(AIRequest request) {
        try {
            Instant start = Instant.now();

            OpenAiChatOptions options = buildOptions(request.model(), request.temperature(), request.maxTokens());

            Prompt prompt = new Prompt(request.prompt(), options);
            ChatResponse response = chatModel.call(prompt);

            Generation generation = response.getResult();
            String content = generation.getOutput().getContent();

            long latency = Duration.between(start, Instant.now()).toMillis();

            AIResponse aiResponse = new AIResponse(
                    content,
                    request.model() != null ? request.model() : "gpt-4o-mini",
                    extractPromptTokens(response),
                    extractCompletionTokens(response),
                    extractTotalTokens(response),
                    latency,
                    generation.getMetadata().getFinishReason(),
                    null
            );

            return Result.success(aiResponse);

        } catch (Exception e) {
            log.error("OpenAI completion failed", e);
            return Result.fail("OpenAI completion failed: " + e.getMessage());
        }
    }

    @Override
    public Flux<String> streamComplete(AIRequest request) {
        try {
            OpenAiChatOptions options = buildOptions(request.model(), request.temperature(), request.maxTokens());
            Prompt prompt = new Prompt(request.prompt(), options);

            return chatModel.stream(prompt)
                    .map(response -> response.getResult().getOutput().getContent())
                    .filter(Objects::nonNull);

        } catch (Exception e) {
            log.error("OpenAI streaming failed", e);
            return Flux.error(e);
        }
    }

    @Override
    public Result<AIResponse> chat(AIChatRequest request) {
        try {
            Instant start = Instant.now();

            List<Message> messages = new ArrayList<>();

            // Add system prompt
            if (request.systemPrompt() != null && !request.systemPrompt().isEmpty()) {
                messages.add(new SystemMessage(request.systemPrompt()));
            }

            // Add conversation messages
            for (ChatMessage msg : request.messages()) {
                switch (msg.role().toLowerCase()) {
                    case "system" -> messages.add(new SystemMessage(msg.content()));
                    case "user" -> messages.add(new UserMessage(msg.content()));
                    case "assistant" -> messages.add(new org.springframework.ai.chat.messages.AssistantMessage(msg.content()));
                }
            }

            OpenAiChatOptions options = buildOptions(request.model(), request.temperature(), request.maxTokens());

            Prompt prompt = new Prompt(messages, options);
            ChatResponse response = chatModel.call(prompt);

            Generation generation = response.getResult();
            String content = generation.getOutput().getContent();

            long latency = Duration.between(start, Instant.now()).toMillis();

            AIResponse aiResponse = new AIResponse(
                    content,
                    request.model() != null ? request.model() : "gpt-4o-mini",
                    extractPromptTokens(response),
                    extractCompletionTokens(response),
                    extractTotalTokens(response),
                    latency,
                    generation.getMetadata().getFinishReason(),
                    null
            );

            return Result.success(aiResponse);

        } catch (Exception e) {
            log.error("OpenAI chat failed", e);
            return Result.fail("OpenAI chat failed: " + e.getMessage());
        }
    }

    @Override
    public Flux<String> streamChat(AIChatRequest request) {
        try {
            List<Message> messages = new ArrayList<>();

            if (request.systemPrompt() != null && !request.systemPrompt().isEmpty()) {
                messages.add(new SystemMessage(request.systemPrompt()));
            }

            for (ChatMessage msg : request.messages()) {
                switch (msg.role().toLowerCase()) {
                    case "system" -> messages.add(new SystemMessage(msg.content()));
                    case "user" -> messages.add(new UserMessage(msg.content()));
                    case "assistant" -> messages.add(new org.springframework.ai.chat.messages.AssistantMessage(msg.content()));
                }
            }

            OpenAiChatOptions options = buildOptions(request.model(), request.temperature(), request.maxTokens());
            Prompt prompt = new Prompt(messages, options);

            return chatModel.stream(prompt)
                    .map(response -> response.getResult().getOutput().getContent())
                    .filter(Objects::nonNull);

        } catch (Exception e) {
            log.error("OpenAI streaming chat failed", e);
            return Flux.error(e);
        }
    }

    @Override
    public int countTokens(String text) {
        // Rough estimation: ~4 characters per token
        return text != null ? text.length() / 4 : 0;
    }

    @Override
    public int countTokens(List<ChatMessage> messages) {
        return messages.stream()
                .mapToInt(msg -> countTokens(msg.content()))
                .sum();
    }

    @Override
    public List<ModelInfo> getAvailableModels() {
        return new ArrayList<>(MODELS.values());
    }

    @Override
    public boolean isModelAvailable(String modelName) {
        return MODELS.containsKey(modelName);
    }

    @Override
    public ModelInfo getModelInfo(String modelName) {
        return MODELS.get(modelName);
    }

    // ==================== Helper Methods ====================

    private OpenAiChatOptions buildOptions(String model, Double temperature, Integer maxTokens) {
        OpenAiChatOptions.Builder builder = OpenAiChatOptions.builder();

        if (model != null) {
            builder.withModel(model);
        }
        if (temperature != null) {
            builder.withTemperature(temperature);
        }
        if (maxTokens != null) {
            builder.withMaxTokens(maxTokens);
        }

        return builder.build();
    }

    private int extractPromptTokens(ChatResponse response) {
        try {
            return response.getMetadata().getUsage().getPromptTokens().intValue();
        } catch (Exception e) {
            return 0;
        }
    }

    private int extractCompletionTokens(ChatResponse response) {
        try {
            return response.getMetadata().getUsage().getGenerationTokens().intValue();
        } catch (Exception e) {
            return 0;
        }
    }

    private int extractTotalTokens(ChatResponse response) {
        try {
            return response.getMetadata().getUsage().getTotalTokens().intValue();
        } catch (Exception e) {
            return 0;
        }
    }
}