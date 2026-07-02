package com.kvmconnect.common.dto;

import java.time.Instant;

public record SessionInfo(String id, String deviceId, Instant connectedAt, Instant expiresAt) {
}
