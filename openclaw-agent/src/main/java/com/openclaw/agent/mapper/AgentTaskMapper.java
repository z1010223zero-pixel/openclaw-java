package com.openclaw.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openclaw.agent.entity.AgentTask;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Agent Task Mapper
 */
@Mapper
public interface AgentTaskMapper extends BaseMapper<AgentTask> {

    /**
     * Find task by ID
     */
    @Select("SELECT * FROM oc_agent_task WHERE id = #{id}")
    Optional<AgentTask> findById(@Param("id") String id);

    /**
     * Find tasks by session ID
     */
    @Select("SELECT * FROM oc_agent_task WHERE session_id = #{sessionId} ORDER BY created_at DESC")
    List<AgentTask> findBySessionId(@Param("sessionId") String sessionId);

    /**
     * Find tasks by agent ID
     */
    @Select("SELECT * FROM oc_agent_task WHERE agent_id = #{agentId} ORDER BY created_at DESC LIMIT #{limit}")
    List<AgentTask> findByAgentId(@Param("agentId") String agentId, @Param("limit") int limit);

    /**
     * Find pending tasks
     */
    @Select("SELECT * FROM oc_agent_task WHERE status = 'PENDING' ORDER BY priority DESC, created_at ASC")
    List<AgentTask> findPendingTasks();

    /**
     * Find running tasks
     */
    @Select("SELECT * FROM oc_agent_task WHERE status = 'RUNNING'")
    List<AgentTask> findRunningTasks();

    /**
     * Find tasks by status
     */
    @Select("SELECT * FROM oc_agent_task WHERE agent_id = #{agentId} AND status = #{status} ORDER BY created_at DESC")
    List<AgentTask> findByAgentIdAndStatus(@Param("agentId") String agentId, @Param("status") String status);

    /**
     * Update task status
     */
    @Update("UPDATE oc_agent_task SET status = #{status}, updated_at = #{now} WHERE id = #{id}")
    void updateStatus(@Param("id") String id, @Param("status") String status, @Param("now") LocalDateTime now);

    /**
     * Start task
     */
    @Update("UPDATE oc_agent_task SET status = 'RUNNING', started_at = #{now}, updated_at = #{now} WHERE id = #{id}")
    void startTask(@Param("id") String id, @Param("now") LocalDateTime now);

    /**
     * Complete task
     */
    @Update("""
        UPDATE oc_agent_task 
        SET status = 'COMPLETED', result = #{result}, completed_at = #{now}, updated_at = #{now}
        WHERE id = #{id}
        """)
    void completeTask(@Param("id") String id, @Param("result") String result, @Param("now") LocalDateTime now);

    /**
     * Fail task
     */
    @Update("""
        UPDATE oc_agent_task 
        SET status = 'FAILED', error_message = #{error}, completed_at = #{now}, updated_at = #{now}
        WHERE id = #{id}
        """)
    void failTask(@Param("id") String id, @Param("error") String error, @Param("now") LocalDateTime now);

    /**
     * Increment retry count
     */
    @Update("UPDATE oc_agent_task SET retry_count = retry_count + 1, updated_at = #{now} WHERE id = #{id}")
    void incrementRetryCount(@Param("id") String id, @Param("now") LocalDateTime now);

    /**
     * Find tasks by correlation ID
     */
    @Select("SELECT * FROM oc_agent_task WHERE correlation_id = #{correlationId}")
    List<AgentTask> findByCorrelationId(@Param("correlationId") String correlationId);

    /**
     * Count tasks by session
     */
    @Select("SELECT COUNT(*) FROM oc_agent_task WHERE session_id = #{sessionId}")
    long countBySession(@Param("sessionId") String sessionId);
}