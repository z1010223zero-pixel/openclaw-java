package com.openclaw.common.feign;

import com.openclaw.common.model.Result;
import com.openclaw.common.model.dto.AgentDTO;
import com.openclaw.common.model.AgentRequest;
import com.openclaw.common.model.AgentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * Agent 服务 Feign 客户端
 */
@FeignClient(name = "openclaw-agent", path = "/api/agent")
public interface AgentClient {
    
    @GetMapping("/{id}")
    Result<AgentDTO> getById(@PathVariable("id") String id);
    
    @PostMapping("/execute")
    Result<AgentResponse> execute(@RequestBody AgentRequest request);
    
    @PostMapping("/{id}/start")
    Result<Void> start(@PathVariable("id") String id);
    
    @PostMapping("/{id}/stop")
    Result<Void> stop(@PathVariable("id") String id);
}