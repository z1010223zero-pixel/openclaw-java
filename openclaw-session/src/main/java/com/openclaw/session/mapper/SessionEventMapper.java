package com.openclaw.session.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openclaw.session.entity.SessionEvent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Session Event Mapper
 */
@Mapper
public interface SessionEventMapper extends BaseMapper<SessionEvent> {

    /**
     * Find events by session ID
     */
    @Select("SELECT * FROM oc_session_event WHERE session_id = #{sessionId} ORDER BY created_at ASC")
    List<SessionEvent> findBySessionId(@Param("sessionId") String sessionId);

    /**
     * Find events by session ID with limit
     */
    @Select("""
        SELECT * FROM oc_session_event 
        WHERE session_id = #{sessionId} 
        ORDER BY created_at DESC 
        LIMIT #{limit}
        """)
    List<SessionEvent> findRecentBySession(@Param("sessionId") String sessionId, @Param("limit") int limit);

    /**
     * Find events by type
     */
    @Select("SELECT * FROM oc_session_event WHERE event_type = #{eventType} ORDER BY created_at DESC")
    List<SessionEvent> findByEventType(@Param("eventType") String eventType);

    /**
     * Find events in time range
     */
    @Select("""
        SELECT * FROM oc_session_event 
        WHERE created_at >= #{startTime} AND created_at < #{endTime}
        ORDER BY created_at DESC
        """)
    List<SessionEvent> findInTimeRange(@Param("startTime") LocalDateTime startTime, 
                                        @Param("endTime") LocalDateTime endTime);

    /**
     * Find event by correlation ID
     */
    @Select("SELECT * FROM oc_session_event WHERE correlation_id = #{correlationId} ORDER BY created_at ASC")
    List<SessionEvent> findByCorrelationId(@Param("correlationId") String correlationId);

    /**
     * Delete events by session ID
     */
    @Select("DELETE FROM oc_session_event WHERE session_id = #{sessionId}")
    void deleteBySessionId(@Param("sessionId") String sessionId);

    /**
     * Count events by session
     */
    @Select("SELECT COUNT(*) FROM oc_session_event WHERE session_id = #{sessionId}")
    long countBySession(@Param("sessionId") String sessionId);
}
