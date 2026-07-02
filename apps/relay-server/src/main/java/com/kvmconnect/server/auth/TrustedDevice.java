package com.kvmconnect.server.auth;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.Instant;
import java.util.UUID;

@Entity
public class TrustedDevice {
    @Id
    private String id = UUID.randomUUID().toString();
    private String deviceId;
    private String deviceName;
    private String passwordHash;
    private Instant pairedAt = Instant.now();

    protected TrustedDevice() {
    }

    public TrustedDevice(String deviceId, String deviceName, String passwordHash) {
        this.deviceId = deviceId;
        this.deviceName = deviceName;
        this.passwordHash = passwordHash;
    }

    public String getId() {
        return id;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Instant getPairedAt() {
        return pairedAt;
    }
}
