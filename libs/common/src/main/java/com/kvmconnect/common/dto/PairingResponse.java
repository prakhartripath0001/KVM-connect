package com.kvmconnect.common.dto;

public record PairingResponse(String trustedDeviceId, String sessionToken, long expiresAtEpochSecond) {
}
