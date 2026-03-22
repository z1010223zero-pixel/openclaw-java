package com.openclaw.channel.controller;

import com.openclaw.channel.entity.Channel;
import com.openclaw.channel.entity.ChannelAccount;
import com.openclaw.channel.entity.ChannelConfig;
import com.openclaw.channel.entity.MessageLog;
import com.openclaw.channel.service.ChannelService;
import com.openclaw.common.enums.ChannelType;
import com.openclaw.common.model.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Channel Management REST Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/channels")
@RequiredArgsConstructor
public class ChannelController {

    private final ChannelService channelService;

    // ==================== Channel CRUD ====================

    @PostMapping
    public Result<Channel> createChannel(@RequestBody Channel channel) {
        return channelService.createChannel(channel);
    }

    @PutMapping("/{channelId}")
    public Result<Channel> updateChannel(@PathVariable String channelId, @RequestBody Channel channel) {
        channel.setId(channelId);
        return channelService.updateChannel(channel);
    }

    @DeleteMapping("/{channelId}")
    public Result<Void> deleteChannel(@PathVariable String channelId) {
        return channelService.deleteChannel(channelId);
    }

    @GetMapping("/{channelId}")
    public Result<Channel> getChannel(@PathVariable String channelId) {
        return channelService.getChannel(channelId);
    }

    @GetMapping
    public Result<List<Channel>> listChannels(@RequestParam(required = false) Boolean enabled,
                                               @RequestParam(required = false) ChannelType type) {
        if (enabled != null && enabled) {
            return channelService.listEnabledChannels();
        }
        if (type != null) {
            return channelService.listChannelsByType(type);
        }
        return channelService.listChannels();
    }

    @PatchMapping("/{channelId}/toggle")
    public Result<Void> toggleChannel(@PathVariable String channelId, @RequestParam boolean enabled) {
        return channelService.toggleChannel(channelId, enabled);
    }

    // ==================== Channel Config ====================

    @GetMapping("/{channelId}/configs")
    public Result<List<ChannelConfig>> getChannelConfigs(@PathVariable String channelId) {
        return channelService.getChannelConfigs(channelId);
    }

    @GetMapping("/{channelId}/configs/{key}")
    public Result<String> getChannelConfig(@PathVariable String channelId, @PathVariable String key) {
        return channelService.getChannelConfig(channelId, key);
    }

    @PutMapping("/{channelId}/configs/{key}")
    public Result<Void> setChannelConfig(@PathVariable String channelId, 
                                          @PathVariable String key, 
                                          @RequestBody ConfigValueRequest request) {
        return channelService.setChannelConfig(channelId, key, request.getValue());
    }

    @DeleteMapping("/{channelId}/configs/{key}")
    public Result<Void> deleteChannelConfig(@PathVariable String channelId, @PathVariable String key) {
        return channelService.deleteChannelConfig(channelId, key);
    }

    // ==================== Channel Account ====================

    @PostMapping("/{channelId}/accounts")
    public Result<ChannelAccount> registerAccount(@PathVariable String channelId, 
                                                   @RequestBody ChannelAccount account) {
        account.setChannelId(channelId);
        return channelService.registerAccount(account);
    }

    @GetMapping("/{channelId}/accounts")
    public Result<List<ChannelAccount>> listAccounts(@PathVariable String channelId) {
        return channelService.listAccounts(channelId);
    }

    @GetMapping("/accounts/{accountId}")
    public Result<ChannelAccount> getAccount(@PathVariable String accountId) {
        return channelService.getAccountById(accountId);
    }

    @GetMapping("/accounts/by-identifier/{channelId}/{identifier}")
    public Result<ChannelAccount> getAccountByIdentifier(@PathVariable String channelId, 
                                                          @PathVariable String identifier) {
        return channelService.getAccount(channelId, identifier);
    }

    @PutMapping("/accounts/{accountId}")
    public Result<ChannelAccount> updateAccount(@PathVariable String accountId, 
                                                 @RequestBody ChannelAccount account) {
        account.setId(accountId);
        return channelService.updateAccount(account);
    }

    @DeleteMapping("/accounts/{accountId}")
    public Result<Void> deactivateAccount(@PathVariable String accountId) {
        return channelService.deactivateAccount(accountId);
    }

    @GetMapping("/accounts/user/{userId}")
    public Result<List<ChannelAccount>> getAccountsByUser(@PathVariable String userId) {
        return channelService.getAccountsByUserId(userId);
    }

    // ==================== Message History ====================

    @GetMapping("/messages/session/{sessionId}")
    public Result<List<MessageLog>> getMessageHistory(@PathVariable String sessionId) {
        return channelService.getMessageHistory(sessionId);
    }

    @GetMapping("/messages/account/{accountId}")
    public Result<List<MessageLog>> getRecentMessages(@PathVariable String accountId,
                                                       @RequestParam(defaultValue = "50") int limit) {
        return channelService.getRecentMessages(accountId, limit);
    }

    // ==================== Request DTOs ====================

    @lombok.Data
    public static class ConfigValueRequest {
        private String value;
        private String type;
        private String description;
    }
}
