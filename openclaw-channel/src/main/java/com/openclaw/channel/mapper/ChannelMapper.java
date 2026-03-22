package com.openclaw.channel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openclaw.channel.entity.Channel;
import com.openclaw.common.enums.ChannelType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * Channel Mapper
 */
@Mapper
public interface ChannelMapper extends BaseMapper<Channel> {

    /**
     * Find channels by type
     */
    @Select("SELECT * FROM oc_channel WHERE type = #{type} AND enabled = true ORDER BY priority DESC")
    List<Channel> findByType(@Param("type") ChannelType type);

    /**
     * Find enabled channels
     */
    @Select("SELECT * FROM oc_channel WHERE enabled = true ORDER BY priority DESC")
    List<Channel> findEnabledChannels();

    /**
     * Find channels by owner
     */
    @Select("SELECT * FROM oc_channel WHERE owner_id = #{ownerId}")
    List<Channel> findByOwner(@Param("ownerId") String ownerId);

    /**
     * Find channels with their accounts count
     */
    @Select("""
        SELECT c.*, COUNT(ca.id) as account_count 
        FROM oc_channel c 
        LEFT JOIN oc_channel_account ca ON c.id = ca.channel_id AND ca.active = true 
        WHERE c.enabled = true 
        GROUP BY c.id 
        ORDER BY c.priority DESC
        """)
    List<Channel> findChannelsWithAccountCount();
}
