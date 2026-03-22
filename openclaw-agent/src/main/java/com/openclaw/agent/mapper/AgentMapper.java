package com.openclaw.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openclaw.agent.entity.Agent;
import com.openclaw.common.enums.AgentStatus;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * Agent Mapper
 */
@Mapper
public interface AgentMapper extends BaseMapper<Agent> {

    /**
     * Find agent by ID
     */
    @Select("SELECT * FROM oc_agent WHERE id = #{id}")
    Optional<Agent> findById(@Param("id") String id);

    /**
     * Find agents by owner
     */
    @Select("SELECT * FROM oc_agent WHERE owner_id = #{ownerId} ORDER BY created_at DESC")
    List<Agent> findByOwner(@Param("ownerId") String ownerId);

    /**
     * Find public agents
     */
    @Select("SELECT * FROM oc_agent WHERE is_public = true AND status = 'ACTIVE' ORDER BY created_at DESC")
    List<Agent> findPublicAgents();

    /**
     * Find default agents
     */
    @Select("SELECT * FROM oc_agent WHERE is_default = true AND status = 'ACTIVE'")
    List<Agent> findDefaultAgents();

    /**
     * Find agents by status
     */
    @Select("SELECT * FROM oc_agent WHERE status = #{status}")
    List<Agent> findByStatus(@Param("status") AgentStatus status);

    /**
     * Find agents by type
     */
    @Select("SELECT * FROM oc_agent WHERE type = #{type} AND status = 'ACTIVE'")
    List<Agent> findByType(@Param("type") String type);

    /**
     * Find agent by name
     */
    @Select("SELECT * FROM oc_agent WHERE name = #{name} LIMIT 1")
    Optional<Agent> findByName(@Param("name") String name);

    /**
     * Update agent status
     */
    @Update("UPDATE oc_agent SET status = #{status}, updated_at = #{now} WHERE id = #{id}")
    void updateStatus(@Param("id") String id, @Param("status") AgentStatus status, @Param("now") java.time.LocalDateTime now);

    /**
     * Update usage statistics
     */
    @Update("""
        UPDATE oc_agent 
        SET total_sessions = total_sessions + #{sessions},
            total_messages = total_messages + #{messages},
            total_token_usage = total_token_usage + #{tokens},
            last_used_at = #{now},
            updated_at = #{now}
        WHERE id = #{id}
        """)
    void updateStats(@Param("id") String id, 
                     @Param("sessions") int sessions, 
                     @Param("messages") int messages, 
                     @Param("tokens") long tokens, 
                     @Param("now") java.time.LocalDateTime now);

    /**
     * Count agents by owner
     */
    @Select("SELECT COUNT(*) FROM oc_agent WHERE owner_id = #{ownerId}")
    long countByOwner(@Param("ownerId") String ownerId);

    /**
     * Search agents by name or description
     */
    @Select("""
        SELECT * FROM oc_agent 
        WHERE (name LIKE CONCAT('%', #{query}, '%') OR description LIKE CONCAT('%', #{query}, '%'))
        AND (is_public = true OR owner_id = #{userId})
        AND status = 'ACTIVE'
        ORDER BY created_at DESC
        LIMIT #{limit}
        """)
    List<Agent> search(@Param("query") String query, @Param("userId") String userId, @Param("limit") int limit);
}