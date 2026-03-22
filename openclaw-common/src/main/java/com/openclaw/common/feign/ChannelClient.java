package com.openclaw.common.feign;

import com.openclaw.common.model.Result;
import com.openclaw.common.model.InboundMessage;
import com.openclaw.common.model.OutboundMessage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * Channel 服务 Feign 客户端
 */
@FeignClient(name = "openclaw-channel", path = "/api/channel")
public interface ChannelClient {
    
    @PostMapping("/send")
    Result<Void> send(@RequestBody OutboundMessage message);
    
    @PostMapping("/receive")
    Result<InboundMessage> receive(@RequestBody InboundMessage message);
    
    @GetMapping("/{channelId}/status")
    Result<String> getStatus(@PathVariable("channelId") String channelId);
}