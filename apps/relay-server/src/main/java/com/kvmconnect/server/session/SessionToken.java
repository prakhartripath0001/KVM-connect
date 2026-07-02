package com.kvmconnect.server.session;

import com.kvmconnect.common.dto.PairingResponse;

import java.time.Instant;

public record SessionToken(String token, String deviceId, Instant expiresAt) {
    public PairingResponse toPairingResponse(String trustedDeviceId) {
        return new PairingResponse(trustedDeviceId, token, expiresAt.getEpochSecond());
    }
}
