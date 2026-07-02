package com.kvmconnect.server.auth;

import com.kvmconnect.common.dto.PairingRequest;
import com.kvmconnect.common.dto.PairingResponse;
import com.kvmconnect.server.session.SessionService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PairingService {
    private final TrustedDeviceRepository trustedDevices;
    private final SessionService sessions;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public PairingService(TrustedDeviceRepository trustedDevices, SessionService sessions) {
        this.trustedDevices = trustedDevices;
        this.sessions = sessions;
    }

    public PairingResponse pair(PairingRequest request) {
        TrustedDevice trustedDevice = trustedDevices.findByDeviceId(request.deviceId())
                .orElseGet(() -> trustedDevices.save(new TrustedDevice(
                        request.deviceId(),
                        request.deviceName(),
                        passwordEncoder.encode(request.password())
                )));
        return sessions.create(trustedDevice.getDeviceId()).toPairingResponse(trustedDevice.getId());
    }

    public boolean authenticate(String deviceId, String password) {
        return trustedDevices.findByDeviceId(deviceId)
                .map(device -> passwordEncoder.matches(password, device.getPasswordHash()))
                .orElse(false);
    }
}
