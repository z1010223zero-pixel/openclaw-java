package com.openclaw.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openclaw.agent.entity.AgentConfig;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * Agent Config Mapper
 */
@Mapper
public interface AgentConfigMapper extends BaseMapper<AgentConfig> {

    /**
     * Find config by agent ID and key
     */
    @Select("SELECT * FROM oc_agent_config WHERE agent_id = #{agentId} AND config_key = #{configKey} LIMIT 1")
    Optional<AgentConfig> findByAgentIdAndKey(@Param("agentId") String agentId, @Param("configKey") String configKey);

    /**
     * Find all configs for an agent
     */
    @Select("SELECT * FROM oc_agent_config WHERE agent_id = #{agentId} ORDER BY sort_order")
    List<AgentConfig> findByAgentId(@Param("agentId") String agentId);

    /**
     * Find configs by category
     */
    @Select("SELECT * FROM oc_agent_config WHERE agent_id = #{agentId} AND category = #{category} ORDER BY sort_order")
    List<AgentConfig> findByAgentIdAndCategory(@Param("agentId") String agentId, @Param("category") String category);

    /**
     * Delete all configs for an agent
     */
    @Delete("DELETE FROM oc_agent_config WHERE agent_id = #{agentId}")
    void deleteByAgentId(@Param("agentId") String agentId);

    /**
     * Delete config by key
     */
    @Delete("DELETE FROM oc_agent_config WHERE agent_id = #{agentId} AND config_key = #{configKey}")
    void deleteByAgentIdAndKey(@Param("agentId") String agentId, @Param("configKey") String configKey);
}