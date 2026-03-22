package com.openclaw.agent.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclaw.agent.entity.Agent;
import com.openclaw.agent.entity.AgentConfig;
import com.openclaw.agent.entity.AgentTask;
import com.openclaw.agent.entity.AgentExecution;
import com.openclaw.agent.mapper.AgentConfigMapper;
import com.openclaw.agent.mapper.AgentExecutionMapper;
import com.openclaw.agent.mapper.AgentMapper;
import com.openclaw.agent.mapper.AgentTaskMapper;
import com.openclaw.agent.provider.AIProvider;
import com.openclaw.agent.provider.AIProviderFactory;
import com.openclaw.common.enums.AgentStatus;
import com.openclaw.common.enums.ResultCode;
import com.openclaw.common.exception.AgentException;
import com.openclaw.common.model.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Agent Service Implementation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentServiceImpl implements AgentService {

    private final AgentMapper agentMapper;
    private final AgentConfigMapper configMapper;
    private final AgentTaskMapper taskMapper;
    private final AgentExecutionMapper executionMapper;
    private final AIProviderFactory providerFactory;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    // ==================== Agent CRUD ====================

    @Override
    @Transactional
    public Result<Agent> createAgent(Agent agent) {
        try {
            agent.setStatus(AgentStatus.INITIALIZING);
            agent.setTotalSessions(0L);
            agent.setTotalMessages(0L);
            agent.setTotalTokenUsage(0L);
            agent.setCreatedAt(LocalDateTime.now());
            agent.setUpdatedAt(LocalDateTime.now());

            agentMapper.insert(agent);

            log.info("Created agent: {} ({})", agent.getName(), agent.getType());
            return Result.success(agent);

        } catch (Exception e) {
            log.error("Failed to create agent", e);
            throw new AgentException("Failed to create agent: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Agent> updateAgent(Agent agent) {
        Agent existing = agentMapper.findById(agent.getId()).orElse(null);
        if (existing == null) {
            return Result.fail(ResultCode.NOT_FOUND.getCode(), "Agent not found");
        }

        agent.setUpdatedAt(LocalDateTime.now());
        agentMapper.updateById(agent);

        log.info("Updated agent: {}", agent.getId());
        return Result.success(agent);
    }

    @Override
    @Transactional
    public Result<Void> deleteAgent(String agentId) {
        Agent agent = agentMapper.findById(agentId).orElse(null);
        if (agent == null) {
            return Result.fail(ResultCode.NOT_FOUND.getCode(), "Agent not found");
        }

        // Delete configs first
        configMapper.deleteByAgentId(agentId);

        // Delete agent
        agentMapper.deleteById(agentId);

        log.info("Deleted agent: {}", agentId);
        return Result.success();
    }

    @Override
    public Result<Agent> getAgent(String agentId) {
        Agent agent = agentMapper.findById(agentId).orElse(null);
        if (agent == null) {
            return Result.fail(ResultCode.NOT_FOUND.getCode(), "Agent not found");
        }
        return Result.success(agent);
    }

    @Override
    public Result<List<Agent>> listAgents(String userId) {
        List<Agent> agents;
        if (userId != null) {
            agents = agentMapper.findByOwner(userId);
        } else {
            agents = agentMapper.findPublicAgents();
        }
        return Result.success(agents);
    }

    @Override
    @Transactional
    public Result<Void> updateAgentStatus(String agentId, AgentStatus status) {
        Agent agent = agentMapper.findById(agentId).orElse(null);
        if (agent == null) {
            return Result.fail(ResultCode.NOT_FOUND.getCode(), "Agent not found");
        }

        agentMapper.updateStatus(agentId, status, LocalDateTime.now());
        log.info("Agent {} status changed to {}", agentId, status);
        return Result.success();
    }

    // ==================== Agent Execution ====================

    @Override
    public Result<String> processMessage(String agentId, String sessionId, String message) {
        try {
            Agent agent = agentMapper.findById(agentId).orElse(null);
            if (agent == null) {
                return Result.fail(ResultCode.NOT_FOUND.getCode(), "Agent not found");
            }

            if (!agent.getStatus().isAvailable()) {
                return Result.fail("Agent is not available: " + agent.getStatus());
            }

            // Create task
            AgentTask task = createTask(agent, sessionId, message);

            // Get AI provider
            AIProvider provider = getProviderForAgent(agent);

            // Build chat request
            List<AIProvider.ChatMessage> messages = new ArrayList<>();
            if (agent.getSystemPrompt() != null) {
                messages.add(new AIProvider.ChatMessage("system", agent.getSystemPrompt(), null, null, null));
            }
            messages.add(new AIProvider.ChatMessage("user", message, null, null, null));

            AIProvider.AIChatRequest request = new AIProvider.AIChatRequest(
                    agent.getModelName(),
                    messages,
                    agent.getSystemPrompt(),
                    agent.getTemperature(),
                    agent.getMaxTokens(),
                    null,
                    null
            );

            // Execute
            long startTime = System.currentTimeMillis();
            Result<AIProvider.AIResponse> response = provider.chat(request);
            long latency = System.currentTimeMillis() - startTime;

            if (!response.isSuccess()) {
                taskMapper.failTask(task.getId(), response.getMessage(), LocalDateTime.now());
                return Result.fail(response.getMessage());
            }

            AIProvider.AIResponse aiResponse = response.getData();

            // Complete task
            try {
                String resultJson = objectMapper.writeValueAsString(Map.of(
                        "content", aiResponse.content(),
                        "model", aiResponse.model(),
                        "tokens", aiResponse.totalTokens()
                ));
                taskMapper.completeTask(task.getId(), resultJson, LocalDateTime.now());
            } catch (JsonProcessingException e) {
                taskMapper.completeTask(task.getId(), aiResponse.content(), LocalDateTime.now());
            }

            // Record execution
            recordExecution(task, "COMPLETION", message, aiResponse.content(), aiResponse.totalTokens(), latency);

            // Update agent stats
            agentMapper.updateStats(agentId, 0, 1, aiResponse.totalTokens(), LocalDateTime.now());

            return Result.success(aiResponse.content());

        } catch (Exception e) {
            log.error("Failed to process message", e);
            throw new AgentException("Failed to process message: " + e.getMessage());
        }
    }

    @Override
    public Flux<String> streamMessage(String agentId, String sessionId, String message) {
        try {
            Agent agent = agentMapper.findById(agentId).orElse(null);
            if (agent == null) {
                return Flux.error(new AgentException("Agent not found"));
            }

            if (!agent.getStatus().isAvailable()) {
                return Flux.error(new AgentException("Agent is not available"));
            }

            AIProvider provider = getProviderForAgent(agent);

            List<AIProvider.ChatMessage> messages = new ArrayList<>();
            if (agent.getSystemPrompt() != null) {
                messages.add(new AIProvider.ChatMessage("system", agent.getSystemPrompt(), null, null, null));
            }
            messages.add(new AIProvider.ChatMessage("user", message, null, null, null));

            AIProvider.AIChatRequest request = new AIProvider.AIChatRequest(
                    agent.getModelName(),
                    messages,
                    agent.getSystemPrompt(),
                    agent.getTemperature(),
                    agent.getMaxTokens(),
                    null,
                    null
            );

            return provider.streamChat(request);

        } catch (Exception e) {
            log.error("Failed to stream message", e);
            return Flux.error(e);
        }
    }

    @Override
    public Result<AgentTask> createTask(Agent agent, String sessionId, String input) {
        AgentTask task = new AgentTask();
        task.setAgentId(agent.getId());
        task.setSessionId(sessionId);
        task.setTaskType("CHAT");
        task.setPriority(5);
        task.setStatus("PENDING");
        task.setInput(input);
        task.setRetryCount(0);
        task.setMaxRetries(3);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());

        taskMapper.insert(task);
        taskMapper.startTask(task.getId(), LocalDateTime.now());

        log.debug("Created task: {} for agent: {}", task.getId(), agent.getId());
        return Result.success(task);
    }

    @Override
    public Result<AgentTask> getTask(String taskId) {
        AgentTask task = taskMapper.findById(taskId).orElse(null);
        if (task == null) {
            return Result.fail(ResultCode.NOT_FOUND.getCode(), "Task not found");
        }
        return Result.success(task);
    }

    @Override
    public Result<List<AgentTask>> getTasksBySession(String sessionId) {
        List<AgentTask> tasks = taskMapper.findBySessionId(sessionId);
        return Result.success(tasks);
    }

    // ==================== Agent Config ====================

    @Override
    public Result<String> getConfig(String agentId, String key) {
        Optional<AgentConfig> config = configMapper.findByAgentIdAndKey(agentId, key);
        return config.map(c -> Result.<String>success(c.getConfigValue()))
                .orElse(Result.fail(ResultCode.NOT_FOUND.getCode(), "Config not found"));
    }

    @Override
    @Transactional
    public Result<Void> setConfig(String agentId, String key, String value) {
        Optional<AgentConfig> existing = configMapper.findByAgentIdAndKey(agentId, key);
        
        if (existing.isPresent()) {
            AgentConfig config = existing.get();
            config.setConfigValue(value);
            config.setUpdatedAt(LocalDateTime.now());
            configMapper.updateById(config);
        } else {
            AgentConfig config = new AgentConfig();
            config.setAgentId(agentId);
            config.setConfigKey(key);
            config.setConfigValue(value);
            config.setValueType("STRING");
            config.setCreatedAt(LocalDateTime.now());
            config.setUpdatedAt(LocalDateTime.now());
            configMapper.insert(config);
        }
        
        return Result.success();
    }

    @Override
    public Result<List<AgentConfig>> getConfigs(String agentId) {
        List<AgentConfig> configs = configMapper.findByAgentId(agentId);
        return Result.success(configs);
    }

    // ==================== Helper Methods ====================

    /**
     * Get AI provider for agent
     */
    private AIProvider getProviderForAgent(Agent agent) {
        String providerName = agent.getModelProvider();
        if (providerName != null && providerFactory.hasProvider(providerName)) {
            return providerFactory.getProvider(providerName);
        }
        return providerFactory.getDefaultProvider();
    }

    /**
     * Record execution step
     */
    private void recordExecution(AgentTask task, String stepType, String input, String output, int tokens, long latency) {
        AgentExecution execution = new AgentExecution();
        execution.setTaskId(task.getId());
        execution.setAgentId(task.getAgentId());
        execution.setSessionId(task.getSessionId());
        execution.setStep(stepType);
        execution.setStepType(stepType);
        execution.setStepOrder(1);
        execution.setInputJson(input);
        execution.setOutputJson(output);
        execution.setTokenUsage(tokens);
        execution.setLatencyMs(latency);
        execution.setSuccess(true);
        execution.setCreatedAt(LocalDateTime.now());

        executionMapper.insert(execution);
    }
}