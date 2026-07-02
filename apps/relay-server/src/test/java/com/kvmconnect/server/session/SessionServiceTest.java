package com.kvmconnect.server.session;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SessionServiceTest {
    @Test
    void createsAndDisconnectsSession() {
        SessionService service = new SessionService();
        SessionToken token = service.create("device-1");

        assertEquals("device-1", service.validate(token.token()).orElseThrow().deviceId());

        service.disconnect(token.token());

        assertTrue(service.validate(token.token()).isEmpty());
    }
}
