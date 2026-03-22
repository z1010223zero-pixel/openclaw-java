package com.openclaw.session.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openclaw.session.entity.Session;
import com.openclaw.common.enums.SessionStatus;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.session.RowBounds;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Session Mapper
 */
@Mapper
public interface SessionMapper extends BaseMapper<Session> {

    /**
     * Find active session for user and channel
     */
    @Select("""
        SELECT * FROM oc_session 
        WHERE user_id = #{userId} AND channel_id = #{channelId} 
        AND status IN ('ACTIVE', 'IDLE') 
        ORDER BY last_activity_at DESC 
        LIMIT 1
        """)
    Optional<Session> findActiveSession(@Param("userId") String userId, @Param("channelId") String channelId);

    /**
     * Find session by ID
     */
    @Select("SELECT * FROM oc_session WHERE id = #{id}")
    Optional<Session> findById(@Param("id") String id);

    /**
     * Find sessions by user ID
     */
    @Select("SELECT * FROM oc_session WHERE user_id = #{userId} ORDER BY last_activity_at DESC")
    List<Session> findByUserId(@Param("userId") String userId);

    /**
     * Find expired sessions
     */
    @Select("""
        SELECT * FROM oc_session 
        WHERE status IN ('ACTIVE', 'IDLE') 
        AND expires_at < #{now}
        """)
    List<Session> findExpiredSessions(@Param("now") LocalDateTime now);

    /**
     * Update session status
     */
    @Update("UPDATE oc_session SET status = #{status}, updated_at = #{now} WHERE id = #{id}")
    void updateStatus(@Param("id") String id, @Param("status") SessionStatus status, @Param("now") LocalDateTime now);

    /**
     * Update last activity time
     */
    @Update("UPDATE oc_session SET last_activity_at = #{now}, updated_at = #{now} WHERE id = #{id}")
    void updateLastActivity(@Param("id") String id, @Param("now") LocalDateTime now);

    /**
     * Increment message count
     */
    @Update("""
        UPDATE oc_session 
        SET message_count = message_count + 1, 
            token_usage = token_usage + #{tokens},
            last_activity_at = #{now},
            updated_at = #{now} 
        WHERE id = #{id}
        """)
    void incrementStats(@Param("id") String id, @Param("tokens") long tokens, @Param("now") LocalDateTime now);

    /**
     * Find sessions by status
     */
    @Select("SELECT * FROM oc_session WHERE status = #{status}")
    List<Session> findByStatus(@Param("status") SessionStatus status);

    /**
     * Count active sessions
     */
    @Select("SELECT COUNT(*) FROM oc_session WHERE status IN ('ACTIVE', 'IDLE')")
    long countActiveSessions();

    /**
     * Get recent sessions for user
     */
    @Select("""
        SELECT * FROM oc_session 
        WHERE user_id = #{userId} 
        ORDER BY last_activity_at DESC 
        LIMIT #{limit}
        """)
    List<Session> findRecentByUser(@Param("userId") String userId, @Param("limit") int limit);

    /**
     * Delete session by ID
     */
    @Delete("DELETE FROM oc_session WHERE id = #{id}")
    void deleteById(@Param("id") String id);
}
