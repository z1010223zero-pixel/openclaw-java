package com.openclaw.channel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openclaw.channel.entity.MessageLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Message Log Mapper
 */
@Mapper
public interface MessageLogMapper extends BaseMapper<MessageLog> {

    /**
     * Find messages by session ID
     */
    @Select("SELECT * FROM oc_message_log WHERE session_id = #{sessionId} ORDER BY created_at ASC")
    List<MessageLog> findBySessionId(@Param("sessionId") String sessionId);

    /**
     * Find messages by channel ID
     */
    @Select("SELECT * FROM oc_message_log WHERE channel_id = #{channelId} ORDER BY created_at DESC LIMIT #{limit}")
    List<MessageLog> findByChannelId(@Param("channelId") String channelId, @Param("limit") int limit);

    /**
     * Find message by external message ID (correlation ID)
     */
    @Select("SELECT * FROM oc_message_log WHERE correlation_id = #{correlationId} LIMIT 1")
    Optional<MessageLog> findByCorrelationId(@Param("correlationId") String correlationId);

    /**
     * Find failed messages
     */
    @Select("SELECT * FROM oc_message_log WHERE processed = false ORDER BY created_at DESC LIMIT #{limit}")
    List<MessageLog> findFailedMessages(@Param("limit") int limit);

    /**
     * Update message processing status
     */
    @Update("UPDATE oc_message_log SET processed = #{processed}, error_message = #{errorMessage}, processing_latency = #{latency} WHERE id = #{id}")
    void updateProcessingStatus(@Param("id") String id, 
                                @Param("processed") boolean processed, 
                                @Param("errorMessage") String errorMessage, 
                                @Param("latency") long latency);

    /**
     * Count messages by channel in time range
     */
    @Select("SELECT COUNT(*) FROM oc_message_log WHERE channel_id = #{channelId} AND created_at >= #{startTime} AND created_at < #{endTime}")
    long countByChannelInRange(@Param("channelId") String channelId, 
                                @Param("startTime") LocalDateTime startTime, 
                                @Param("endTime") LocalDateTime endTime);

    /**
     * Find recent messages for an account
     */
    @Select("SELECT * FROM oc_message_log WHERE account_id = #{accountId} ORDER BY created_at DESC LIMIT #{limit}")
    List<MessageLog> findRecentByAccount(@Param("accountId") String accountId, @Param("limit") int limit);
}
