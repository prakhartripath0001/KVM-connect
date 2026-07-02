package com.kvmconnect.common.dto;

import java.time.Instant;

public record DeviceInfo(
        String id,
        String name,
        String host,
        int port,
        String os,
        Instant lastSeen
) {
}
