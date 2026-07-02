package com.kvmconnect.server.auth;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrustedDeviceRepository extends JpaRepository<TrustedDevice, String> {
    Optional<TrustedDevice> findByDeviceId(String deviceId);
}
