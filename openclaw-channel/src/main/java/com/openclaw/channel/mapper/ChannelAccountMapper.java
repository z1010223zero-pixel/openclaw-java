package com.openclaw.channel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openclaw.channel.entity.ChannelAccount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Channel Account Mapper
 */
@Mapper
public interface ChannelAccountMapper extends BaseMapper<ChannelAccount> {

    /**
     * Find account by channel ID and account identifier
     */
    @Select("SELECT * FROM oc_channel_account WHERE channel_id = #{channelId} AND account_identifier = #{identifier} LIMIT 1")
    Optional<ChannelAccount> findByChannelAndIdentifier(@Param("channelId") String channelId, 
                                                         @Param("identifier") String identifier);

    /**
     * Find all accounts for a channel
     */
    @Select("SELECT * FROM oc_channel_account WHERE channel_id = #{channelId} AND active = true")
    List<ChannelAccount> findActiveByChannel(@Param("channelId") String channelId);

    /**
     * Find accounts by user ID
     */
    @Select("SELECT * FROM oc_channel_account WHERE user_id = #{userId} AND active = true")
    List<ChannelAccount> findByUserId(@Param("userId") String userId);

    /**
     * Find account by ID
     */
    @Select("SELECT * FROM oc_channel_account WHERE id = #{id}")
    Optional<ChannelAccount> findById(@Param("id") String id);

    /**
     * Update last message time
     */
    @Update("UPDATE oc_channel_account SET last_message_at = #{lastMessageAt}, message_count = message_count + 1 WHERE id = #{id}")
    void updateLastMessageTime(@Param("id") String id, @Param("lastMessageAt") LocalDateTime lastMessageAt);
}
