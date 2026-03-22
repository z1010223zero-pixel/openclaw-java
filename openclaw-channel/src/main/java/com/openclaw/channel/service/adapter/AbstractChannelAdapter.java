package com.openclaw.channel.service.adapter;

import lombok.extern.slf4j.Slf4j;

/**
 * Abstract base class for channel adapters
 */
@Slf4j
public abstract class AbstractChannelAdapter implements ChannelAdapter {

    protected boolean enabled = true;

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public void initialize() {
        log.info("Initializing channel adapter: {}", getChannelType());
    }

    @Override
    public void shutdown() {
        log.info("Shutting down channel adapter: {}", getChannelType());
    }
}
