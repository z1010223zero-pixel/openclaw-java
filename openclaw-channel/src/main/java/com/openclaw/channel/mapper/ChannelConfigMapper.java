package com.openclaw.channel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openclaw.channel.entity.ChannelConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Optional;

/**
 * Channel Config Mapper
 */
@Mapper
public interface ChannelConfigMapper extends BaseMapper<ChannelConfig> {

    /**
     * Find config by channel ID and key
     */
    @Select("SELECT * FROM oc_channel_config WHERE channel_id = #{channelId} AND config_key = #{configKey} LIMIT 1")
    Optional<ChannelConfig> findByChannelIdAndKey(@Param("channelId") String channelId, 
                                                    @Param("configKey") String configKey);

    /**
     * Find all configs for a channel
     */
    @Select("SELECT * FROM oc_channel_config WHERE channel_id = #{channelId}")
    List<ChannelConfig> findByChannelId(@Param("channelId") String channelId);

    /**
     * Find configs by category
     */
    @Select("SELECT * FROM oc_channel_config WHERE channel_id = #{channelId} AND category = #{category}")
    List<ChannelConfig> findByChannelIdAndCategory(@Param("channelId") String channelId, 
                                                     @Param("category") String category);

    /**
     * Delete all configs for a channel
     */
    @Select("DELETE FROM oc_channel_config WHERE channel_id = #{channelId}")
    void deleteByChannelId(@Param("channelId") String channelId);
}
