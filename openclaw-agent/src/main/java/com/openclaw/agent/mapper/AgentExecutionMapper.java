package com.openclaw.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openclaw.agent.entity.AgentExecution;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * Agent Execution Mapper
 */
@Mapper
public interface AgentExecutionMapper extends BaseMapper<AgentExecution> {

    /**
     * Find executions by task ID
     */
    @Select("SELECT * FROM oc_agent_execution WHERE task_id = #{taskId} ORDER BY step_order")
    List<AgentExecution> findByTaskId(@Param("taskId") String taskId);

    /**
     * Find executions by session ID
     */
    @Select("SELECT * FROM oc_agent_execution WHERE session_id = #{sessionId} ORDER BY created_at DESC")
    List<AgentExecution> findBySessionId(@Param("sessionId") String sessionId);

    /**
     * Find executions by step type
     */
    @Select("SELECT * FROM oc_agent_execution WHERE task_id = #{taskId} AND step_type = #{stepType} ORDER BY step_order")
    List<AgentExecution> findByTaskIdAndStepType(@Param("taskId") String taskId, @Param("stepType") String stepType);

    /**
     * Delete executions by task ID
     */
    @Delete("DELETE FROM oc_agent_execution WHERE task_id = #{taskId}")
    void deleteByTaskId(@Param("taskId") String taskId);

    /**
     * Count executions by task
     */
    @Select("SELECT COUNT(*) FROM oc_agent_execution WHERE task_id = #{taskId}")
    long countByTask(@Param("taskId") String taskId);

    /**
     * Get total token usage for task
     */
    @Select("SELECT COALESCE(SUM(token_usage), 0) FROM oc_agent_execution WHERE task_id = #{taskId}")
    long getTotalTokenUsage(@Param("taskId") String taskId);

    /**
     * Get total latency for task
     */
    @Select("SELECT COALESCE(SUM(latency_ms), 0) FROM oc_agent_execution WHERE task_id = #{taskId}")
    long getTotalLatency(@Param("taskId") String taskId);
}