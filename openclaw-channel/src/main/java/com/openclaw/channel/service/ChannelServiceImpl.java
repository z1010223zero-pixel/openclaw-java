package com.openclaw.channel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.openclaw.channel.entity.Channel;
import com.openclaw.channel.entity.ChannelAccount;
import com.openclaw.channel.entity.ChannelConfig;
import com.openclaw.channel.entity.MessageLog;
import com.openclaw.channel.mapper.ChannelAccountMapper;
import com.openclaw.channel.mapper.ChannelConfigMapper;
import com.openclaw.channel.mapper.ChannelMapper;
import com.openclaw.channel.mapper.MessageLogMapper;
import com.openclaw.common.enums.ChannelType;
import com.openclaw.common.enums.ResultCode;
import com.openclaw.common.exception.ChannelException;
import com.openclaw.common.model.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Channel Service Implementation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChannelServiceImpl implements ChannelService {

    private final ChannelMapper channelMapper;
    private final ChannelConfigMapper configMapper;
    private final ChannelAccountMapper accountMapper;
    private final MessageLogMapper messageLogMapper;

    // ==================== Channel CRUD ====================

    @Override
    @Transactional
    public Result<Channel> createChannel(Channel channel) {
        try {
            channel.setEnabled(true);
            channelMapper.insert(channel);
            log.info("Created channel: {} ({})", channel.getName(), channel.getType());
            return Result.success(channel);
        } catch (Exception e) {
            log.error("Failed to create channel", e);
            throw new ChannelException("Failed to create channel: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Channel> updateChannel(Channel channel) {
        try {
            Channel existing = channelMapper.selectById(channel.getId());
            if (existing == null) {
                return Result.fail(ResultCode.NOT_FOUND.getCode(), "Channel not found");
            }
            channelMapper.updateById(channel);
            log.info("Updated channel: {}", channel.getId());
            return Result.success(channel);
        } catch (Exception e) {
            log.error("Failed to update channel", e);
            throw new ChannelException("Failed to update channel: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Void> deleteChannel(String channelId) {
        try {
            // Delete related configs and accounts first
            configMapper.deleteByChannelId(channelId);
            
            LambdaQueryWrapper<ChannelAccount> accountWrapper = new LambdaQueryWrapper<>();
            accountWrapper.eq(ChannelAccount::getChannelId, channelId);
            accountMapper.delete(accountWrapper);

            channelMapper.deleteById(channelId);
            log.info("Deleted channel: {}", channelId);
            return Result.success();
        } catch (Exception e) {
            log.error("Failed to delete channel", e);
            throw new ChannelException("Failed to delete channel: " + e.getMessage());
        }
    }

    @Override
    public Result<Channel> getChannel(String channelId) {
        Channel channel = channelMapper.selectById(channelId);
        if (channel == null) {
            return Result.fail(ResultCode.NOT_FOUND.getCode(), "Channel not found");
        }
        return Result.success(channel);
    }

    @Override
    public Result<List<Channel>> listChannels() {
        List<Channel> channels = channelMapper.selectList(null);
        return Result.success(channels);
    }

    @Override
    public Result<List<Channel>> listEnabledChannels() {
        List<Channel> channels = channelMapper.findEnabledChannels();
        return Result.success(channels);
    }

    @Override
    public Result<List<Channel>> listChannelsByType(ChannelType type) {
        List<Channel> channels = channelMapper.findByType(type);
        return Result.success(channels);
    }

    @Override
    @Transactional
    public Result<Void> toggleChannel(String channelId, boolean enabled) {
        Channel channel = channelMapper.selectById(channelId);
        if (channel == null) {
            return Result.fail(ResultCode.NOT_FOUND.getCode(), "Channel not found");
        }
        channel.setEnabled(enabled);
        channelMapper.updateById(channel);
        log.info("Channel {} toggled to {}", channelId, enabled);
        return Result.success();
    }

    // ==================== Channel Config ====================

    @Override
    public Result<String> getChannelConfig(String channelId, String key) {
        Optional<ChannelConfig> config = configMapper.findByChannelIdAndKey(channelId, key);
        return config.map(c -> Result.<String>success(c.getConfigValue()))
                .orElse(Result.fail(ResultCode.NOT_FOUND.getCode(), "Config not found"));
    }

    @Override
    @Transactional
    public Result<Void> setChannelConfig(String channelId, String key, String value) {
        Optional<ChannelConfig> existing = configMapper.findByChannelIdAndKey(channelId, key);
        if (existing.isPresent()) {
            ChannelConfig config = existing.get();
            config.setConfigValue(value);
            config.setUpdatedAt(LocalDateTime.now());
            configMapper.updateById(config);
        } else {
            ChannelConfig config = new ChannelConfig();
            config.setChannelId(channelId);
            config.setConfigKey(key);
            config.setConfigValue(value);
            config.setValueType("STRING");
            config.setCreatedAt(LocalDateTime.now());
            config.setUpdatedAt(LocalDateTime.now());
            configMapper.insert(config);
        }
        return Result.success();
    }

    @Override
    public Result<List<ChannelConfig>> getChannelConfigs(String channelId) {
        List<ChannelConfig> configs = configMapper.findByChannelId(channelId);
        return Result.success(configs);
    }

    @Override
    @Transactional
    public Result<Void> deleteChannelConfig(String channelId, String key) {
        Optional<ChannelConfig> config = configMapper.findByChannelIdAndKey(channelId, key);
        config.ifPresent(c -> configMapper.deleteById(c.getId()));
        return Result.success();
    }

    // ==================== Channel Account ====================

    @Override
    @Transactional
    public Result<ChannelAccount> registerAccount(ChannelAccount account) {
        // Check if account already exists
        Optional<ChannelAccount> existing = accountMapper.findByChannelAndIdentifier(
                account.getChannelId(), account.getAccountIdentifier());
        
        if (existing.isPresent()) {
            return Result.fail(ResultCode.BAD_REQUEST.getCode(), "Account already registered");
        }

        account.setActive(true);
        account.setMessageCount(0L);
        account.setCreatedAt(LocalDateTime.now());
        account.setUpdatedAt(LocalDateTime.now());
        accountMapper.insert(account);
        
        log.info("Registered account: {} for channel: {}", account.getAccountIdentifier(), account.getChannelId());
        return Result.success(account);
    }

    @Override
    public Result<ChannelAccount> getAccount(String channelId, String identifier) {
        Optional<ChannelAccount> account = accountMapper.findByChannelAndIdentifier(channelId, identifier);
        return account.map(Result::success)
                .orElse(Result.fail(ResultCode.NOT_FOUND.getCode(), "Account not found"));
    }

    @Override
    public Result<ChannelAccount> getAccountById(String accountId) {
        Optional<ChannelAccount> account = accountMapper.findById(accountId);
        return account.map(Result::success)
                .orElse(Result.fail(ResultCode.NOT_FOUND.getCode(), "Account not found"));
    }

    @Override
    public Result<List<ChannelAccount>> listAccounts(String channelId) {
        List<ChannelAccount> accounts = accountMapper.findActiveByChannel(channelId);
        return Result.success(accounts);
    }

    @Override
    @Transactional
    public Result<ChannelAccount> updateAccount(ChannelAccount account) {
        if (accountMapper.selectById(account.getId()) == null) {
            return Result.fail(ResultCode.NOT_FOUND.getCode(), "Account not found");
        }
        account.setUpdatedAt(LocalDateTime.now());
        accountMapper.updateById(account);
        return Result.success(account);
    }

    @Override
    @Transactional
    public Result<Void> deactivateAccount(String accountId) {
        Optional<ChannelAccount> accountOpt = accountMapper.findById(accountId);
        if (accountOpt.isEmpty()) {
            return Result.fail(ResultCode.NOT_FOUND.getCode(), "Account not found");
        }
        ChannelAccount account = accountOpt.get();
        account.setActive(false);
        account.setUpdatedAt(LocalDateTime.now());
        accountMapper.updateById(account);
        return Result.success();
    }

    @Override
    public Result<List<ChannelAccount>> getAccountsByUserId(String userId) {
        List<ChannelAccount> accounts = accountMapper.findByUserId(userId);
        return Result.success(accounts);
    }

    // ==================== Message Logging ====================

    @Override
    @Transactional
    public Result<MessageLog> logInboundMessage(MessageLog messageLog) {
        messageLog.setDirection("INBOUND");
        messageLog.setCreatedAt(LocalDateTime.now());
        messageLog.setProcessed(false);
        messageLogMapper.insert(messageLog);
        
        // Update account stats
        if (messageLog.getAccountId() != null) {
            accountMapper.updateLastMessageTime(messageLog.getAccountId(), LocalDateTime.now());
        }
        
        return Result.success(messageLog);
    }

    @Override
    @Transactional
    public Result<MessageLog> logOutboundMessage(MessageLog messageLog) {
        messageLog.setDirection("OUTBOUND");
        messageLog.setCreatedAt(LocalDateTime.now());
        messageLog.setProcessed(true);
        messageLogMapper.insert(messageLog);
        return Result.success(messageLog);
    }

    @Override
    public Result<List<MessageLog>> getMessageHistory(String sessionId) {
        List<MessageLog> messages = messageLogMapper.findBySessionId(sessionId);
        return Result.success(messages);
    }

    @Override
    public Result<List<MessageLog>> getRecentMessages(String accountId, int limit) {
        List<MessageLog> messages = messageLogMapper.findRecentByAccount(accountId, limit);
        return Result.success(messages);
    }

    @Override
    @Transactional
    public Result<Void> markMessageProcessed(String messageId, boolean success, String errorMessage) {
        MessageLog message = messageLogMapper.selectById(messageId);
        if (message == null) {
            return Result.fail(ResultCode.NOT_FOUND.getCode(), "Message not found");
        }
        
        message.setProcessed(success);
        message.setErrorMessage(errorMessage);
        messageLogMapper.updateById(message);
        
        return Result.success();
    }
}
