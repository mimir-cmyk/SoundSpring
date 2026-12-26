package com.soundspring.soundspring.security;

import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.stereotype.Component;

@Component
public class SecurityAuditListener {
    @EventListener
    public void authenticated(AuthenticationSuccessEvent event) {
        LoggerFactory.getLogger(getClass()).info("Security authentication succeeded");
    }

    @EventListener
    public void rejected(AbstractAuthenticationFailureEvent event) {
        LoggerFactory.getLogger(getClass()).warn("Security authentication failed");
    }
}
