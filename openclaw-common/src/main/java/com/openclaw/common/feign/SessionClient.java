package com.openclaw.common.feign;

import com.openclaw.common.model.Result;
import com.openclaw.common.model.dto.SessionDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * Session 服务 Feign 客户端
 */
@FeignClient(name = "openclaw-session", path = "/api/session")
public interface SessionClient {
    
    @GetMapping("/{id}")
    Result<SessionDTO> getById(@PathVariable("id") String id);
    
    @PostMapping("/create")
    Result<SessionDTO> create(@RequestBody SessionDTO session);
    
    @PutMapping("/{id}")
    Result<SessionDTO> update(@PathVariable("id") String id, @RequestBody SessionDTO session);
    
    @DeleteMapping("/{id}")
    Result<Void> delete(@PathVariable("id") String id);
}